package com.campus.share.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.share.entity.User;
import com.campus.share.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * 自定义用户详情服务，用于Spring Security认证
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 支持用户名或学号登录
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .or()
                .eq(User::getStudentId, username));

        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }

        // 根据用户状态判断账户是否可用
        boolean enabled = user.getStatus() == 1; // 1-正常
        boolean accountNonLocked = user.getStatus() != 2; // 2-冻结
        boolean accountNonExpired = true; // 账户未过期（可根据业务扩展）
        boolean credentialsNonExpired = true; // 密码未过期

        // 构建角色：普通用户为 ROLE_USER，管理员为 ROLE_ADMIN
        String role = user.getRole() == 2 ? "ROLE_ADMIN" : "ROLE_USER";

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPasswordHash())
                .authorities(Collections.singletonList(new SimpleGrantedAuthority(role)))
                .disabled(!enabled)
                .accountLocked(!accountNonLocked)
                .accountExpired(!accountNonExpired)
                .credentialsExpired(!credentialsNonExpired)
                .build();
    }
}