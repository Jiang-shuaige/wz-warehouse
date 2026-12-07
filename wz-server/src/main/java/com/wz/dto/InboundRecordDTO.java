package com.wz.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InboundRecordDTO {

    private Long id;
    private Long materialId;
    private String materialCode;
    private String materialName;
    private Integer quantity;
    private String supplier;
    private String operator;
    private String remark;
    private LocalDateTime createdAt;
}
