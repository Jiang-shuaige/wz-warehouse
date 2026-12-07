package com.wz.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wz.common.PageResult;
import com.wz.common.Result;
import com.wz.dto.InboundRecordDTO;
import com.wz.entity.InboundRecord;
import com.wz.entity.Material;
import com.wz.entity.SysUser;
import com.wz.mapper.InboundRecordMapper;
import com.wz.mapper.MaterialMapper;
import com.wz.mapper.SysUserMapper;
import com.wz.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

@RestController
@RequestMapping("/api/inbound-records")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('admin', 'operator')")
public class InboundRecordController {

    private final InboundRecordMapper inboundRecordMapper;
    private final MaterialMapper materialMapper;
    private final SysUserMapper sysUserMapper;

    @GetMapping
    public PageResult<InboundRecord> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long materialId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Page<InboundRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<InboundRecord> wrapper = new LambdaQueryWrapper<>();
        if (materialId != null) {
            wrapper.eq(InboundRecord::getMaterialId, materialId);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(InboundRecord::getCreatedAt, LocalDate.parse(startDate).atStartOfDay());
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(InboundRecord::getCreatedAt, LocalDate.parse(endDate).atTime(LocalTime.MAX));
        }
        wrapper.orderByDesc(InboundRecord::getCreatedAt);
        inboundRecordMapper.selectPage(page, wrapper);
        return PageResult.success(page);
    }

    @GetMapping("/{id}")
    public Result<InboundRecord> getById(@PathVariable Long id) {
        InboundRecord record = inboundRecordMapper.selectById(id);
        if (record == null) {
            return Result.error(404, "入库记录不存在");
        }
        return Result.success(record);
    }

    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    public Result<InboundRecord> create(@RequestBody @Valid InboundRecordDTO dto) {
        Material material = materialMapper.selectById(dto.getMaterialId());
        if (material == null) {
            return Result.error(404, "物资不存在");
        }
        if (dto.getQuantity() == null || dto.getQuantity() <= 0) {
            return Result.error(400, "入库数量必须大于0");
        }

        InboundRecord record = new InboundRecord();
        BeanUtils.copyProperties(dto, record, "id", "createdAt");
        record.setMaterialCode(material.getCode());
        record.setMaterialName(material.getName());

        // Auto-set operator from current user
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId != null) {
            SysUser user = sysUserMapper.selectById(userId);
            record.setOperator(user != null ? user.getRealName() : String.valueOf(userId));
        }

        // 原子累加库存，避免“读-改-写”在并发下丢失更新
        int updated = materialMapper.update(null,
                new LambdaUpdateWrapper<Material>()
                        .setSql("stock = stock + " + dto.getQuantity())
                        .eq(Material::getId, material.getId()));
        if (updated == 0) {
            return Result.error(500, "库存更新失败，请稍后重试");
        }

        inboundRecordMapper.insert(record);
        return Result.success(record);
    }
}
