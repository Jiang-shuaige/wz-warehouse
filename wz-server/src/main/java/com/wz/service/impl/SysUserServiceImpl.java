package com.wz.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wz.common.BusinessException;
import com.wz.dto.ChangePasswordDTO;
import com.wz.dto.UserDTO;
import com.wz.entity.SysUser;
import com.wz.mapper.SysUserMapper;
import com.wz.security.SecurityUtils;
import com.wz.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class SysUserServiceImpl implements SysUserService {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Page<SysUser> listUsers(int pageNum, int pageSize, String keyword) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(wrapper -> wrapper
                    .like(SysUser::getUsername, keyword)
                    .or()
                    .like(SysUser::getRealName, keyword)
            );
        }
        qw.orderByDesc(SysUser::getCreatedAt);
        return sysUserMapper.selectPage(page, qw);
    }

    @Override
    public SysUser getUserById(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw BusinessException.NOT_FOUND;
        }
        return user;
    }

    @Override
    public SysUser createUser(UserDTO dto) {
        // Check username uniqueness
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        qw.eq(SysUser::getUsername, dto.getUsername());
        if (sysUserMapper.selectCount(qw) > 0) {
            throw new BusinessException(400, "用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setRole(dto.getRole() != null ? dto.getRole() : "operator");
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);

        sysUserMapper.insert(user);
        return user;
    }

    @Override
    public SysUser updateUser(Long id, UserDTO dto) {
        SysUser user = getUserById(id);

        if (StringUtils.hasText(dto.getUsername())) {
            // Check username uniqueness (exclude self)
            LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
            qw.eq(SysUser::getUsername, dto.getUsername());
            qw.ne(SysUser::getId, id);
            if (sysUserMapper.selectCount(qw) > 0) {
                throw new BusinessException(400, "用户名已存在");
            }
            user.setUsername(dto.getUsername());
        }
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        if (StringUtils.hasText(dto.getRealName())) {
            user.setRealName(dto.getRealName());
        }
        if (StringUtils.hasText(dto.getRole())) {
            user.setRole(dto.getRole());
        }
        if (StringUtils.hasText(dto.getPhone())) {
            user.setPhone(dto.getPhone());
        }
        if (StringUtils.hasText(dto.getEmail())) {
            user.setEmail(dto.getEmail());
        }
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }

        sysUserMapper.updateById(user);
        return user;
    }

    @Override
    public void deleteUser(Long id) {
        // Prevent self-deletion
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId != null && currentUserId.equals(id)) {
            throw new BusinessException(400, "不能删除当前用户");
        }

        SysUser user = getUserById(id);
        sysUserMapper.deleteById(user.getId());
    }

    @Override
    public void changePassword(Long id, ChangePasswordDTO dto) {
        SysUser user = getUserById(id);

        // Verify old password
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException(400, "原密码错误");
        }

        // Set new password
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        sysUserMapper.updateById(user);
    }

    @Override
    public SysUser getByUsername(String username) {
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        qw.eq(SysUser::getUsername, username);
        return sysUserMapper.selectOne(qw);
    }
}
