package com.wz.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wz.common.BusinessException;
import com.wz.dto.MaterialDTO;
import com.wz.entity.InboundRecord;
import com.wz.entity.Material;
import com.wz.entity.OutboundRecord;
import com.wz.mapper.InboundRecordMapper;
import com.wz.mapper.MaterialMapper;
import com.wz.mapper.OutboundRecordMapper;
import com.wz.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class MaterialServiceImpl implements MaterialService {

    private final MaterialMapper materialMapper;
    private final InboundRecordMapper inboundRecordMapper;
    private final OutboundRecordMapper outboundRecordMapper;

    @Override
    public Page<Material> listMaterials(int pageNum, int pageSize, String keyword, String category) {
        Page<Material> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Material> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(wrapper -> wrapper
                    .like(Material::getCode, keyword)
                    .or()
                    .like(Material::getName, keyword)
            );
        }
        if (StringUtils.hasText(category)) {
            qw.eq(Material::getCategory, category);
        }
        qw.orderByDesc(Material::getCreatedAt);
        return materialMapper.selectPage(page, qw);
    }

    @Override
    public Material getMaterialById(Long id) {
        Material material = materialMapper.selectById(id);
        if (material == null) {
            throw BusinessException.NOT_FOUND;
        }
        return material;
    }

    @Override
    public Material getMaterialByCode(String code) {
        LambdaQueryWrapper<Material> qw = new LambdaQueryWrapper<>();
        qw.eq(Material::getCode, code);
        return materialMapper.selectOne(qw);
    }

    @Override
    public Material createMaterial(MaterialDTO dto) {
        Material material = new Material();
        material.setCode(generateMaterialCode());
        material.setName(dto.getName());
        material.setSpecs(dto.getSpecs());
        material.setUnit(dto.getUnit());
        material.setCategory(dto.getCategory());
        material.setPhoto(dto.getPhoto());
        material.setMinStock(dto.getMinStock() != null ? dto.getMinStock() : 0);
        material.setDescription(dto.getDescription());
        material.setStock(dto.getStock() != null ? dto.getStock() : 0);

        materialMapper.insert(material);
        return material;
    }

    @Override
    public Material updateMaterial(Long id, MaterialDTO dto) {
        Material material = getMaterialById(id);

        if (StringUtils.hasText(dto.getName())) {
            material.setName(dto.getName());
        }
        if (StringUtils.hasText(dto.getSpecs())) {
            material.setSpecs(dto.getSpecs());
        }
        if (StringUtils.hasText(dto.getUnit())) {
            material.setUnit(dto.getUnit());
        }
        if (StringUtils.hasText(dto.getCategory())) {
            material.setCategory(dto.getCategory());
        }
        if (StringUtils.hasText(dto.getPhoto())) {
            material.setPhoto(dto.getPhoto());
        }
        if (dto.getMinStock() != null) {
            material.setMinStock(dto.getMinStock());
        }
        if (StringUtils.hasText(dto.getDescription())) {
            material.setDescription(dto.getDescription());
        }

        materialMapper.updateById(material);
        return material;
    }

    @Override
    public void deleteMaterial(Long id) {
        // Check that no related inbound records exist
        LambdaQueryWrapper<InboundRecord> inboundQw = new LambdaQueryWrapper<>();
        inboundQw.eq(InboundRecord::getMaterialId, id);
        Long inboundCount = inboundRecordMapper.selectCount(inboundQw);
        if (inboundCount > 0) {
            throw new BusinessException(400, "该物资存在关联的入库记录，无法删除");
        }

        // Check that no related outbound records exist
        LambdaQueryWrapper<OutboundRecord> outboundQw = new LambdaQueryWrapper<>();
        outboundQw.eq(OutboundRecord::getMaterialId, id);
        Long outboundCount = outboundRecordMapper.selectCount(outboundQw);
        if (outboundCount > 0) {
            throw new BusinessException(400, "该物资存在关联的出库记录，无法删除");
        }

        Material material = getMaterialById(id);
        materialMapper.deleteById(material.getId());
    }

    @Override
    public void updateStock(Long id, int delta) {
        Material material = getMaterialById(id);
        int newStock = material.getStock() + delta;
        if (newStock < 0) {
            throw new BusinessException(400, "库存不足，当前库存仅剩 " + material.getStock());
        }
        material.setStock(newStock);
        materialMapper.updateById(material);
    }

    @Override
    public List<Map<String, Object>> getCategoryStats() {
        QueryWrapper<Material> qw = new QueryWrapper<>();
        qw.select("category, COUNT(*) as count, SUM(stock) as stock");
        qw.groupBy("category");
        qw.orderByAsc("category");
        return materialMapper.selectMaps(qw);
    }

    @Override
    public List<Material> getLowStockMaterials() {
        LambdaQueryWrapper<Material> qw = new LambdaQueryWrapper<>();
        qw.apply("stock <= min_stock");
        qw.orderByAsc(Material::getCategory);
        return materialMapper.selectList(qw);
    }

    /**
     * Auto-generate a unique material code by finding the highest existing code number and incrementing it.
     * Code format: MAT-XXXXX (e.g., MAT-00001, MAT-00002, ...)
     */
    private String generateMaterialCode() {
        QueryWrapper<Material> qw = new QueryWrapper<>();
        qw.select("code");
        qw.orderByDesc("id");
        qw.last("LIMIT 1");
        Material last = materialMapper.selectOne(qw);

        if (last == null || last.getCode() == null) {
            return "MAT-00001";
        }

        Pattern pattern = Pattern.compile("(\\D+)(\\d+)");
        Matcher matcher = pattern.matcher(last.getCode());
        if (matcher.matches()) {
            String prefix = matcher.group(1);
            int num;
            try {
                num = Integer.parseInt(matcher.group(2)) + 1;
            } catch (NumberFormatException e) {
                return "MAT-00001";
            }
            return prefix + String.format("%05d", num);
        }

        return "MAT-00001";
    }
}
