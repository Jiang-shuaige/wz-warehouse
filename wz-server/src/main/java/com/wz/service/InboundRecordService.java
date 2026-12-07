package com.wz.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wz.dto.InboundFormDTO;
import com.wz.entity.InboundRecord;

import java.time.LocalDate;

public interface InboundRecordService {

    Page<InboundRecord> listRecords(int pageNum, int pageSize, Long materialId, LocalDate startDate, LocalDate endDate);

    InboundRecord getRecordById(Long id);

    InboundRecord createRecord(InboundFormDTO dto);
}
