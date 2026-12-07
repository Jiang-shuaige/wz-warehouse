package com.wz.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wz.common.BusinessException;
import com.wz.dto.OutboundFormDTO;
import com.wz.entity.Material;
import com.wz.entity.OutboundRecord;
import com.wz.mapper.OutboundRecordMapper;
import com.wz.security.SecurityUtils;
import com.wz.service.MaterialService;
import com.wz.service.OutboundRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class OutboundRecordServiceImpl implements OutboundRecordService {

    private final OutboundRecordMapper outboundRecordMapper;
    private final MaterialService materialService;

    @Override
    public Page<OutboundRecord> listRecords(int pageNum, int pageSize, Long materialId, LocalDate startDate, LocalDate endDate) {
        Page<OutboundRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OutboundRecord> qw = new LambdaQueryWrapper<>();

        if (materialId != null) {
            qw.eq(OutboundRecord::getMaterialId, materialId);
        }
        if (startDate != null) {
            qw.ge(OutboundRecord::getCreatedAt, startDate.atStartOfDay());
        }
        if (endDate != null) {
            qw.le(OutboundRecord::getCreatedAt, endDate.plusDays(1).atStartOfDay());
        }

        qw.orderByDesc(OutboundRecord::getCreatedAt);
        return outboundRecordMapper.selectPage(page, qw);
    }

    @Override
    public OutboundRecord getRecordById(Long id) {
        OutboundRecord record = outboundRecordMapper.selectById(id);
        if (record == null) {
            throw BusinessException.NOT_FOUND;
        }
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OutboundRecord createRecord(OutboundFormDTO dto) {
        // Look up Material by materialId
        Material material = materialService.getMaterialById(dto.getMaterialId());
        if (material == null) {
            throw BusinessException.NOT_FOUND;
        }

        // Check stock sufficiency
        if (material.getStock() < dto.getQuantity()) {
            throw new BusinessException(
                    BusinessException.STOCK_INSUFFICIENT.getCode(),
                    "库存不足，当前库存仅剩 " + material.getStock()
            );
        }

        // Create OutboundRecord entity
        OutboundRecord record = new OutboundRecord();
        record.setMaterialId(material.getId());
        record.setMaterialCode(material.getCode());
        record.setMaterialName(material.getName());
        record.setQuantity(dto.getQuantity());
        record.setDepartment(dto.getDepartment());
        record.setRecipient(dto.getRecipient());
        record.setOperator(SecurityUtils.getCurrentUsername());
        record.setRemark(dto.getRemark());

        // Update stock before saving the record
        materialService.updateStock(material.getId(), -dto.getQuantity());

        // Save record
        outboundRecordMapper.insert(record);
        return record;
    }
}
