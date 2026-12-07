package com.wz.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OutboundFormDTO {

    @NotNull(message = "物资ID不能为空")
    private Long materialId;

    @NotNull(message = "出库数量不能为空")
    @Min(value = 1, message = "出库数量必须大于0")
    private Integer quantity;

    private String department;

    private String recipient;

    private String remark;
}
