package com.wz.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MaterialDTO {

    private Long id;
    private String code;
    private String name;
    private String specs;
    private String unit;
    private String category;
    private String photo;
    private Integer stock;
    private Integer minStock;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
