package com.wz.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wz.common.BusinessException;
import com.wz.dto.InboundFormDTO;
import com.wz.entity.InboundRecord;
import com.wz.entity.Material;
import com.wz.mapper.InboundRecordMapper;
import com.wz.security.SecurityUtils;
import com.wz.service.InboundRecordService;
import com.wz.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class InboundRecordServiceImpl implements InboundRecordService {

    private final InboundRecordMapper inboundRecordMapper;
    private final MaterialService materialService;

    @Override
    public Page<InboundRecord> listRecords(int pageNum, int pageSize, Long materialId, LocalDate startDate, LocalDate endDate) {
        Page<InboundRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<InboundRecord> qw = new LambdaQueryWrapper<>();

        if (materialId != null) {
            qw.eq(InboundRecord::getMaterialId, materialId);
        }
        if (startDate != null) {
            qw.ge(InboundRecord::getCreatedAt, startDate.atStartOfDay());
        }
        if (endDate != null) {
            qw.le(InboundRecord::getCreatedAt, endDate.plusDays(1).atStartOfDay());
        }

        qw.orderByDesc(InboundRecord::getCreatedAt);
        return inboundRecordMapper.selectPage(page, qw);
    }

    @Override
    public InboundRecord getRecordById(Long id) {
        InboundRecord record = inboundRecordMapper.selectById(id);
        if (record == null) {
            throw BusinessException.NOT_FOUND;
        }
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InboundRecord createRecord(InboundFormDTO dto) {
        // Look up Material by materialId
        Material material = materialService.getMaterialById(dto.getMaterialId());
        if (material == null) {
            throw BusinessException.NOT_FOUND;
        }

        // Create InboundRecord entity
        InboundRecord record = new InboundRecord();
        record.setMaterialId(material.getId());
        record.setMaterialCode(material.getCode());
        record.setMaterialName(material.getName());
        record.setQuantity(dto.getQuantity());
        record.setSupplier(dto.getSupplier());
        record.setOperator(SecurityUtils.getCurrentUsername());
        record.setRemark(dto.getRemark());

        // Update stock before saving the record
        materialService.updateStock(material.getId(), dto.getQuantity());

        // Save record
        inboundRecordMapper.insert(record);
        return record;
    }
}
