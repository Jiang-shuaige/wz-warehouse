package com.wz.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wz.common.PageResult;
import com.wz.common.Result;
import com.wz.dto.UserDTO;
import com.wz.entity.SysUser;
import com.wz.mapper.SysUserMapper;
import com.wz.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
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

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('admin')")
public class SysUserController {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public PageResult<SysUser> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysUser::getUsername, keyword)
                    .or()
                    .like(SysUser::getRealName, keyword);
        }
        wrapper.orderByDesc(SysUser::getCreatedAt);
        sysUserMapper.selectPage(page, wrapper);
        // Clear passwords before returning
        page.getRecords().forEach(u -> u.setPassword(null));
        return PageResult.success(page);
    }

    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        user.setPassword(null);
        return Result.success(user);
    }

    @PostMapping
    public Result<SysUser> create(@RequestBody @Valid UserDTO userDTO) {
        // Check username uniqueness
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, userDTO.getUsername())
        );
        if (count > 0) {
            return Result.error(400, "用户名已存在");
        }

        SysUser user = new SysUser();
        BeanUtils.copyProperties(userDTO, user, "id", "createdAt", "updatedAt");
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        sysUserMapper.insert(user);

        user.setPassword(null);
        return Result.success(user);
    }

    @PutMapping("/{id}")
    public Result<SysUser> update(@PathVariable Long id, @RequestBody @Valid UserDTO userDTO) {
        SysUser existing = sysUserMapper.selectById(id);
        if (existing == null) {
            return Result.error(404, "用户不存在");
        }

        // Check username uniqueness (exclude current user)
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, userDTO.getUsername())
                        .ne(SysUser::getId, id)
        );
        if (count > 0) {
            return Result.error(400, "用户名已存在");
        }

        SysUser user = new SysUser();
        BeanUtils.copyProperties(userDTO, user, "id", "createdAt", "updatedAt");
        user.setId(id);

        // Only encode and update password when a new one is provided
        if (StringUtils.hasText(userDTO.getPassword())) {
            user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        }

        sysUserMapper.updateById(user);

        SysUser updated = sysUserMapper.selectById(id);
        updated.setPassword(null);
        return Result.success(updated);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        if (sysUserMapper.selectById(id) == null) {
            return Result.error(404, "用户不存在");
        }
        sysUserMapper.deleteById(id);
        return Result.success();
    }

    @PutMapping("/{id}/password")
    @PreAuthorize("isAuthenticated()")
    public Result<Void> changePassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        // Verify the user is changing their own password or is admin
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!currentUserId.equals(id) && !SecurityUtils.isAdmin()) {
            return Result.error(403, "无权修改他人密码");
        }

        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");
        if (!StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            return Result.error(400, "原密码和新密码不能为空");
        }

        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return Result.error(400, "原密码错误");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        sysUserMapper.updateById(user);

        return Result.success();
    }
}
