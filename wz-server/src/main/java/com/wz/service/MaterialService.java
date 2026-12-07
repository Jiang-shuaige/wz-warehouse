package com.wz.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wz.dto.MaterialDTO;
import com.wz.entity.Material;

import java.util.List;
import java.util.Map;

public interface MaterialService {

    Page<Material> listMaterials(int pageNum, int pageSize, String keyword, String category);

    Material getMaterialById(Long id);

    Material getMaterialByCode(String code);

    Material createMaterial(MaterialDTO dto);

    Material updateMaterial(Long id, MaterialDTO dto);

    void deleteMaterial(Long id);

    void updateStock(Long id, int delta);

    List<Map<String, Object>> getCategoryStats();

    List<Material> getLowStockMaterials();
}
