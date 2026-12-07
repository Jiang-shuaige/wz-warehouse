package com.wz.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wz.dto.OutboundFormDTO;
import com.wz.entity.OutboundRecord;

import java.time.LocalDate;

public interface OutboundRecordService {

    Page<OutboundRecord> listRecords(int pageNum, int pageSize, Long materialId, LocalDate startDate, LocalDate endDate);

    OutboundRecord getRecordById(Long id);

    OutboundRecord createRecord(OutboundFormDTO dto);
}
