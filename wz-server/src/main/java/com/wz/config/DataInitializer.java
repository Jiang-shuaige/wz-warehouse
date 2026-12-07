package com.wz.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wz.entity.Material;
import com.wz.entity.SysUser;
import com.wz.mapper.MaterialMapper;
import com.wz.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 数据库初始化器 - 在首次启动时插入种子数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SysUserMapper sysUserMapper;
    private final MaterialMapper materialMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // 检查是否已有用户数据
        Long userCount = sysUserMapper.selectCount(new LambdaQueryWrapper<>());
        if (userCount > 0) {
            log.info("数据库已存在用户数据，跳过种子初始化");
            return;
        }

        log.info("===== 开始初始化种子数据 =====");

        // 初始化用户
        initUsers();

        // 初始化物资
        initMaterials();

        log.info("===== 种子数据初始化完成 =====");
    }

    private void initUsers() {
        List<SysUser> users = Arrays.asList(
                createUser("admin", "admin123", "系统管理员", "admin"),
                createUser("operator", "oper123", "仓库管理员", "operator")
        );
        for (SysUser user : users) {
            sysUserMapper.insert(user);
        }
        log.info("已初始化 {} 个用户", users.size());
    }

    private SysUser createUser(String username, String rawPassword, String realName, String role) {
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRealName(realName);
        user.setRole(role);
        user.setStatus(1);
        return user;
    }

    private void initMaterials() {
        List<Material> materials = Arrays.asList(
                createMaterial("WZ001", "螺丝钉", "M6*16 不锈钢", "袋", "五金件", 100, 20, "标准不锈钢螺丝，每袋100颗"),
                createMaterial("WZ002", "绝缘胶带", "宽20mm*长10m", "卷", "电气材料", 50, 10, "3M品牌黑色绝缘胶带"),
                createMaterial("WZ003", "安全帽", "ABS材质 红色", "顶", "劳保用品", 30, 5, "符合国标的安全帽"),
                createMaterial("WZ004", "A4打印纸", "70g 500张/包", "包", "办公用品", 200, 50, "得力品牌A4复印纸"),
                createMaterial("WZ005", "电缆线", "BV 2.5mm² 红色", "卷", "电气材料", 15, 5, "国标纯铜电线，每卷100米")
        );
        for (Material material : materials) {
            materialMapper.insert(material);
        }
        log.info("已初始化 {} 种物资", materials.size());
    }

    private Material createMaterial(String code, String name, String specs, String unit,
                                    String category, int stock, int minStock, String description) {
        Material m = new Material();
        m.setCode(code);
        m.setName(name);
        m.setSpecs(specs);
        m.setUnit(unit);
        m.setCategory(category);
        m.setStock(stock);
        m.setMinStock(minStock);
        m.setDescription(description);
        return m;
    }
}
