package com.wz.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("material")
public class Material {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String code;

    private String name;

    private String specs;

    private String unit;

    private String category;

    private String photo;

    private Integer stock = 0;

    @TableField("min_stock")
    private Integer minStock;

    private String description;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
