package com.wz.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wz.common.PageResult;
import com.wz.common.Result;
import com.wz.dto.MaterialDTO;
import com.wz.entity.Material;
import com.wz.mapper.MaterialMapper;
import com.wz.service.MaterialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('admin', 'operator')")
public class MaterialController {

    private final MaterialMapper materialMapper;
    private final MaterialService materialService;

    @GetMapping
    public PageResult<Material> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        Page<Material> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Material::getName, keyword)
                    .or()
                    .like(Material::getCode, keyword));
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(Material::getCategory, category);
        }
        wrapper.orderByDesc(Material::getCreatedAt);
        materialMapper.selectPage(page, wrapper);
        return PageResult.success(page);
    }

    @GetMapping("/{id}")
    public Result<Material> getById(@PathVariable Long id) {
        Material material = materialMapper.selectById(id);
        if (material == null) {
            return Result.error(404, "物资不存在");
        }
        return Result.success(material);
    }

    @GetMapping("/code/{code}")
    public Result<Material> getByCode(@PathVariable String code) {
        Material material = materialMapper.selectOne(
                new LambdaQueryWrapper<Material>().eq(Material::getCode, code)
        );
        if (material == null) {
            return Result.error(404, "物资不存在");
        }
        return Result.success(material);
    }

    @PostMapping
    public Result<Material> create(@RequestBody @Valid MaterialDTO materialDTO) {
        // Auto-generate code if not provided
        String code = materialDTO.getCode();
        if (code == null || code.isBlank()) {
            code = generateMaterialCode();
        }

        // Check code uniqueness
        Long count = materialMapper.selectCount(
                new LambdaQueryWrapper<Material>().eq(Material::getCode, code)
        );
        if (count > 0) {
            return Result.error(400, "物资编码已存在");
        }

        Material material = new Material();
        BeanUtils.copyProperties(materialDTO, material, "id", "createdAt", "updatedAt");
        material.setCode(code);
        if (material.getStock() == null) {
            material.setStock(0);
        }
        materialMapper.insert(material);
        return Result.success(material);
    }

    /**
     * 自动生成物资编号，格式：WZ001, WZ002, ...
     */
    private String generateMaterialCode() {
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Material::getCode).last("LIMIT 1");
        Material lastMaterial = materialMapper.selectOne(wrapper);
        if (lastMaterial == null || lastMaterial.getCode() == null) {
            return "WZ001";
        }
        String lastCode = lastMaterial.getCode();
        try {
            // 提取数字部分
            String numPart = lastCode.replaceAll("[^0-9]", "");
            if (numPart.isEmpty()) return "WZ001";
            int nextNum = Integer.parseInt(numPart) + 1;
            return "WZ" + String.format("%03d", nextNum);
        } catch (NumberFormatException e) {
            return "WZ001";
        }
    }

    @PutMapping("/{id}")
    public Result<Material> update(@PathVariable Long id, @RequestBody @Valid MaterialDTO materialDTO) {
        Material existing = materialMapper.selectById(id);
        if (existing == null) {
            return Result.error(404, "物资不存在");
        }

        // Check code uniqueness if changed
        if (StringUtils.hasText(materialDTO.getCode()) && !materialDTO.getCode().equals(existing.getCode())) {
            Long count = materialMapper.selectCount(
                    new LambdaQueryWrapper<Material>()
                            .eq(Material::getCode, materialDTO.getCode())
                            .ne(Material::getId, id)
            );
            if (count > 0) {
                return Result.error(400, "物资编码已被占用");
            }
        }

        Material material = new Material();
        BeanUtils.copyProperties(materialDTO, material, "id", "createdAt", "updatedAt");
        material.setId(id);
        materialMapper.updateById(material);

        Material updated = materialMapper.selectById(id);
        return Result.success(updated);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        if (materialMapper.selectById(id) == null) {
            return Result.error(404, "物资不存在");
        }
        // 委托 Service 层删除，内部会检查关联的出入库记录
        materialService.deleteMaterial(id);
        return Result.success();
    }
}
