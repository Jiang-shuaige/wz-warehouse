package com.wz.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wz.dto.ChangePasswordDTO;
import com.wz.dto.UserDTO;
import com.wz.entity.SysUser;

public interface SysUserService {

    Page<SysUser> listUsers(int pageNum, int pageSize, String keyword);

    SysUser getUserById(Long id);

    SysUser createUser(UserDTO dto);

    SysUser updateUser(Long id, UserDTO dto);

    void deleteUser(Long id);

    void changePassword(Long id, ChangePasswordDTO dto);

    SysUser getByUsername(String username);
}
