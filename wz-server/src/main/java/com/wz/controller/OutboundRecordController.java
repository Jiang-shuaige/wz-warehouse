package com.wz.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wz.common.BusinessException;
import com.wz.common.PageResult;
import com.wz.common.Result;
import com.wz.dto.OutboundRecordDTO;
import com.wz.entity.Material;
import com.wz.entity.OutboundRecord;
import com.wz.entity.SysUser;
import com.wz.mapper.MaterialMapper;
import com.wz.mapper.OutboundRecordMapper;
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
import java.time.LocalDateTime;
import java.time.LocalTime;

@RestController
@RequestMapping("/api/outbound-records")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('admin', 'operator')")
public class OutboundRecordController {

    private final OutboundRecordMapper outboundRecordMapper;
    private final MaterialMapper materialMapper;
    private final SysUserMapper sysUserMapper;

    @GetMapping
    public PageResult<OutboundRecord> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long materialId,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Page<OutboundRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OutboundRecord> wrapper = new LambdaQueryWrapper<>();
        if (materialId != null) {
            wrapper.eq(OutboundRecord::getMaterialId, materialId);
        }
        if (StringUtils.hasText(department)) {
            wrapper.like(OutboundRecord::getDepartment, department);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(OutboundRecord::getCreatedAt, LocalDate.parse(startDate).atStartOfDay());
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(OutboundRecord::getCreatedAt, LocalDate.parse(endDate).atTime(LocalTime.MAX));
        }
        wrapper.orderByDesc(OutboundRecord::getCreatedAt);
        outboundRecordMapper.selectPage(page, wrapper);
        return PageResult.success(page);
    }

    @GetMapping("/{id}")
    public Result<OutboundRecord> getById(@PathVariable Long id) {
        OutboundRecord record = outboundRecordMapper.selectById(id);
        if (record == null) {
            return Result.error(404, "出库记录不存在");
        }
        return Result.success(record);
    }

    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    public Result<OutboundRecord> create(@RequestBody @Valid OutboundRecordDTO dto) {
        try {
            if (dto.getQuantity() == null || dto.getQuantity() <= 0) {
                return Result.error(400, "出库数量必须大于0");
            }

            Material material = materialMapper.selectById(dto.getMaterialId());
            if (material == null) {
                throw BusinessException.NOT_FOUND;
            }
            if (material.getStock() < dto.getQuantity()) {
                throw BusinessException.STOCK_INSUFFICIENT;
            }

            OutboundRecord record = new OutboundRecord();
            BeanUtils.copyProperties(dto, record, "id", "createdAt");
            record.setMaterialCode(material.getCode());
            record.setMaterialName(material.getName());

            // Auto-set operator from current user
            Long userId = SecurityUtils.getCurrentUserId();
            if (userId != null) {
                SysUser user = sysUserMapper.selectById(userId);
                record.setOperator(user != null ? user.getRealName() : String.valueOf(userId));
            }

            // 原子扣减库存：WHERE stock >= quantity，杜绝并发超卖
            int updated = materialMapper.update(null,
                    new LambdaUpdateWrapper<Material>()
                            .setSql("stock = stock - " + dto.getQuantity())
                            .eq(Material::getId, material.getId())
                            .ge(Material::getStock, dto.getQuantity()));
            if (updated == 0) {
                throw BusinessException.STOCK_INSUFFICIENT;
            }

            outboundRecordMapper.insert(record);
            return Result.success(record);
        } catch (BusinessException e) {
            return Result.error(e.getCode(), e.getMessage());
        }
    }
}
