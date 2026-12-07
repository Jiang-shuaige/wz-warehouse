package com.wz.security;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.wz.entity.SysUser;
import com.wz.mapper.SysUserMapper;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper sysUserMapper;

    public UserDetailsServiceImpl(SysUserMapper sysUserMapper) {
        this.sysUserMapper = sysUserMapper;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser sysUser = sysUserMapper.selectOne(
                new QueryWrapper<SysUser>().eq("username", username)
        );
        if (sysUser == null) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }

        // Check if account is enabled (status == 1)
        if (sysUser.getStatus() == null || sysUser.getStatus() != 1) {
            throw new DisabledException("User account is disabled: " + username);
        }

        // Map role to Spring Security authority format: ROLE_admin or ROLE_operator
        String roleName = "ROLE_" + sysUser.getRole();
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(roleName);

        return new User(
                sysUser.getUsername(),
                sysUser.getPassword(),
                Collections.singletonList(authority)
        );
    }
}
