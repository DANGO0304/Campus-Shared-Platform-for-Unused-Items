package com.campus.share.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.common.exception.BusinessException;
import com.campus.share.common.exception.ErrorCode;
import com.campus.share.common.util.FileStorageService;
import com.campus.share.security.JwtTokenProvider;
import com.campus.share.dto.admin.request.AdminUserQueryRequest;
import com.campus.share.dto.admin.request.AdminUserStatusRequest;
import com.campus.share.dto.request.LoginRequest;
import com.campus.share.dto.request.RegisterRequest;
import com.campus.share.dto.request.UpdateProfileRequest;
import com.campus.share.dto.response.AuthResponse;
import com.campus.share.dto.response.UserDetailResponse;
import com.campus.share.dto.response.UserSimpleResponse;
import com.campus.share.entity.User;
import com.campus.share.entity.UserAccount;
import com.campus.share.entity.UserCredit;
import com.campus.share.mapper.UserAccountMapper;
import com.campus.share.mapper.UserCreditMapper;
import com.campus.share.mapper.UserMapper;
import com.campus.share.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserMapper userMapper;
    private final UserCreditMapper userCreditMapper;
    private final UserAccountMapper userAccountMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AuthResponse register(RegisterRequest request) {
        try {
            log.info("用户注册，用户名: {}", request.getUsername());
            
            // 校验参数
            if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
                log.warn("用户名为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                log.warn("密码为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getStudentId() == null || request.getStudentId().trim().isEmpty()) {
                log.warn("学号为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getNickname() == null || request.getNickname().trim().isEmpty()) {
                log.warn("昵称为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            // 检查用户名和学号是否已存在
            if (userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, request.getUsername())) > 0) {
                log.warn("用户名已存在: {}", request.getUsername());
                throw new BusinessException(ErrorCode.USERNAME_EXISTS);
            }
            if (userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getStudentId, request.getStudentId())) > 0) {
                log.warn("学号已存在: {}", request.getStudentId());
                throw new BusinessException(ErrorCode.STUDENT_ID_EXISTS);
            }

            // 创建用户
            User user = new User();
            user.setUsername(request.getUsername());
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
            user.setStudentId(request.getStudentId());
            user.setNickname(request.getNickname());
            user.setPhone(request.getPhone());
            user.setEmail(request.getEmail());
            user.setCollege(request.getCollege());
            user.setMajor(request.getMajor());
            user.setRole(1); // 普通用户
            user.setStatus(1); // 正常
            user.setIsRealNameVerified(false);
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            userMapper.insert(user);
            log.info("用户创建成功，用户ID: {}", user.getId());

            // 初始化信用分
            UserCredit credit = new UserCredit();
            credit.setUserId(user.getId());
            credit.setCurrentScore(100);
            credit.setCreditLevel("良好");
            credit.setTotalCompletedOrders(0);
            credit.setPositiveReviews(0);
            credit.setNeutralReviews(0);
            credit.setNegativeReviews(0);
            credit.setComplaintsReceived(0);
            credit.setLateReturns(0);
            credit.setLastCalculationTime(LocalDateTime.now());
            credit.setUpdateTime(LocalDateTime.now());
            userCreditMapper.insert(credit);
            log.info("信用分初始化成功，用户ID: {}", user.getId());

            // 初始化账户
            UserAccount account = new UserAccount();
            account.setUserId(user.getId());
            account.setAvailableBalance(BigDecimal.ZERO);
            account.setFrozenBalance(BigDecimal.ZERO);
            account.setTotalRecharge(BigDecimal.ZERO);
            account.setTotalWithdraw(BigDecimal.ZERO);
            account.setVersion(0);
            account.setCreateTime(LocalDateTime.now());
            account.setUpdateTime(LocalDateTime.now());
            userAccountMapper.insert(account);
            log.info("账户初始化成功，用户ID: {}", user.getId());

            // 直接生成 JWT，而不是通过认证
            List<org.springframework.security.core.GrantedAuthority> authorities = Collections.singletonList(
                    new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER"));
            log.info("开始生成 JWT token，用户: {}", user.getUsername());
            // 创建一个 Authentication 对象用于生成 token
            org.springframework.security.core.userdetails.UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                    .username(user.getUsername())
                    .password("")
                    .authorities(authorities)
                    .build();
            Authentication authentication = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                    userDetails, null, authorities);
            String token = jwtTokenProvider.generateToken(authentication);
            log.info("JWT token 生成成功，长度: {}", token.length());

            AuthResponse authResponse = AuthResponse.builder()
                    .userId(user.getId())
                    .username(user.getUsername())
                    .nickname(user.getNickname())
                    .token(token)
                    .tokenType("Bearer")
                    .expiresIn(86400L)
                    .roles(Collections.singletonList("ROLE_USER"))
                    .build();
            log.info("注册响应构建完成，用户 ID: {}", user.getId());
            return authResponse;
        } catch (BusinessException e) {
            log.error("注册失败", e);
            throw e;
        } catch (Exception e) {
            log.error("注册时发生系统错误", e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "注册失败，请稍后重试: " + e.getMessage());
        }
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        try {
            // 校验参数
            if (request == null) {
                log.warn("登录请求参数为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
                log.warn("用户名为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                log.warn("密码为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            log.info("用户登录，用户名: {}", request.getUsername());
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
            log.info("用户认证成功，用户名: {}", request.getUsername());
            String token = jwtTokenProvider.generateToken(authentication);
            log.info("JWT token 生成成功，长度: {}", token.length());

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, userDetails.getUsername())
                    .or()
                    .eq(User::getStudentId, request.getUsername()));
            
            if (user == null) {
                log.warn("用户不存在，用户名: {}", request.getUsername());
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }

            // 更新最后登录时间
            user.setLastLoginTime(LocalDateTime.now());
            userMapper.updateById(user);
            log.info("用户登录时间更新成功，用户 ID: {}", user.getId());

            AuthResponse authResponse = AuthResponse.builder()
                    .userId(user.getId())
                    .username(user.getUsername())
                    .nickname(user.getNickname())
                    .token(token)
                    .tokenType("Bearer")
                    .expiresIn(86400L)
                    .roles(userDetails.getAuthorities().stream()
                            .map(auth -> auth.getAuthority())
                            .toList())
                    .build();
            log.info("登录响应构建完成，用户 ID: {}", user.getId());
            return authResponse;
        } catch (BadCredentialsException e) {
            log.warn("登录失败，用户名或密码错误: {}", request.getUsername());
            throw new BusinessException(ErrorCode.LOGIN_FAILED, "用户名或密码错误");
        } catch (DisabledException e) {
            log.warn("登录失败，账户已被禁用: {}", request.getUsername());
            throw new BusinessException(ErrorCode.LOGIN_FAILED, "账户已被禁用");
        } catch (LockedException e) {
            log.warn("登录失败，账户已被冻结: {}", request.getUsername());
            throw new BusinessException(ErrorCode.LOGIN_FAILED, "账户已被冻结");
        } catch (BusinessException e) {
            log.error("登录失败", e);
            throw e;
        } catch (Exception e) {
            log.error("登录时发生系统错误", e);
            throw new BusinessException(ErrorCode.LOGIN_FAILED, "登录失败，请稍后重试");
        }
    }

    @Override
    public UserDetailResponse getUserDetail(Long userId) {
        try {
            log.info("获取用户详情，用户ID: {}", userId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            User user = userMapper.selectById(userId);
            if (user == null) {
                log.warn("用户不存在，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }

            UserCredit credit = userCreditMapper.selectById(userId);
            UserAccount account = userAccountMapper.selectOne(new LambdaQueryWrapper<UserAccount>()
                    .eq(UserAccount::getUserId, userId));

            String statusStr = getStatusString(user.getStatus());

            UserDetailResponse response = UserDetailResponse.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .studentId(user.getStudentId())
                    .nickname(user.getNickname())
                    .realName(user.getRealName())
                    .avatarUrl(user.getAvatarUrl())
                    .phone(user.getPhone())
                    .email(user.getEmail())
                    .college(user.getCollege())
                    .major(user.getMajor())
                    .grade(user.getGrade())
                    .creditScore(credit)
                    .accountBalance(account != null ? account.getAvailableBalance() : BigDecimal.ZERO)
                    .isRealNameVerified(user.getIsRealNameVerified())
                    .status(statusStr)
                    .createTime(user.getCreateTime())
                    .build();
            log.info("获取用户详情成功，用户ID: {}", userId);
            return response;
        } catch (BusinessException e) {
            log.error("获取用户详情失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("获取用户详情时发生系统错误，用户ID: {}", userId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "获取用户详情失败");
        }
    }

    @Override
    public User getCurrentUser() {
        try {
            log.info("获取当前用户");
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                log.warn("用户未认证");
                throw new BusinessException(ErrorCode.UNAUTHORIZED);
            }
            String username = authentication.getName();
            User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, username));
            if (user == null) {
                log.warn("用户不存在，用户名: {}", username);
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            log.info("获取当前用户成功，用户ID: {}", user.getId());
            return user;
        } catch (BusinessException e) {
            log.error("获取当前用户失败", e);
            throw e;
        } catch (Exception e) {
            log.error("获取当前用户时发生系统错误", e);
            throw new RuntimeException("获取当前用户失败", e);
        }
    }

    @Override
    public User getUserByStudentId(String studentId) {
        try {
            User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                    .eq(User::getStudentId, studentId));
            return user;
        } catch (Exception e) {
            log.error("获取用户错误", e);
            throw new RuntimeException("获取用户失败", e);
        }
    }

    @Override
    public void updateUser(User user) {
        try {
            // 重置密码为随机密码或直接设置
            String newPassword = "123456";
            user.setPasswordHash(passwordEncoder.encode(newPassword));
            userMapper.updateById(user);
        }catch (Exception e) {
            log.error("更新用户信息失败", e);
            throw new RuntimeException("更新用户信息失败", e);
        }
    }

    @Override
    public Page<UserDetailResponse> adminGetUsers(AdminUserQueryRequest request) {
        try {
            log.info("管理员查询用户列表，参数: {}", request);
            
            // 校验参数
            if (request == null) {
                log.warn("查询参数为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getPage() == null || request.getPage() < 1) {
                request.setPage(1);
            }
            if (request.getSize() == null || request.getSize() < 1 || request.getSize() > 100) {
                request.setSize(20);
            }
            
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            if (StringUtils.hasText(request.getKeyword())) {
                wrapper.and(w -> w.like(User::getUsername, request.getKeyword())
                        .or().like(User::getNickname, request.getKeyword())
                        .or().like(User::getStudentId, request.getKeyword()));
            }
            if (request.getStatus() != null) {
                wrapper.eq(User::getStatus, request.getStatus());
            }
            if (request.getIsVerified() != null) {
                wrapper.eq(User::getIsRealNameVerified, request.getIsVerified());
            }
            wrapper.orderByDesc(User::getCreateTime);

            Page<User> userPage = userMapper.selectPage(new Page<>(request.getPage(), request.getSize()), wrapper);
            log.info("查询到 {} 个用户", userPage.getTotal());
            
            // 批量获取用户ID
            List<Long> userIds = userPage.getRecords().stream()
                    .map(User::getId)
                    .collect(Collectors.toList());
            
            // 批量查询信用分和账户信息，减少数据库查询次数
            Map<Long, UserCredit> creditMap = new HashMap<>();
            Map<Long, UserAccount> accountMap = new HashMap<>();
            
            if (!userIds.isEmpty()) {
                List<UserCredit> credits = userCreditMapper.selectBatchIds(userIds);
                for (UserCredit credit : credits) {
                    creditMap.put(credit.getUserId(), credit);
                }
                
                List<UserAccount> accounts = userAccountMapper.selectList(
                        new LambdaQueryWrapper<UserAccount>().in(UserAccount::getUserId, userIds)
                );
                for (UserAccount account : accounts) {
                    accountMap.put(account.getUserId(), account);
                }
            }
            
            List<UserDetailResponse> records = userPage.getRecords().stream()
                    .map(user -> {
                        UserCredit credit = creditMap.get(user.getId());
                        UserAccount account = accountMap.get(user.getId());
                        return UserDetailResponse.builder()
                                .id(user.getId())
                                .username(user.getUsername())
                                .studentId(user.getStudentId())
                                .nickname(user.getNickname())
                                .realName(user.getRealName())
                                .avatarUrl(user.getAvatarUrl())
                                .phone(user.getPhone())
                                .email(user.getEmail())
                                .college(user.getCollege())
                                .major(user.getMajor())
                                .grade(user.getGrade())
                                .creditScore(credit)
                                .accountBalance(account != null ? account.getAvailableBalance() : BigDecimal.ZERO)
                                .isRealNameVerified(user.getIsRealNameVerified())
                                .status(getStatusString(user.getStatus()))
                                .createTime(user.getCreateTime())
                                .build();
                    })
                    .collect(Collectors.toList());

            Page<UserDetailResponse> result = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
            result.setRecords(records);
            log.info("用户列表构建完成，返回 {} 条记录", records.size());
            return result;
        } catch (BusinessException e) {
            log.error("管理员查询用户列表失败", e);
            throw e;
        } catch (Exception e) {
            log.error("管理员查询用户列表时发生系统错误", e);
            throw new RuntimeException("查询用户列表失败", e);
        }
    }

    private String getStatusString(Integer status) {
        switch (status) {
            case 1: return "ACTIVE";
            case 2: return "FROZEN";
            case 3: return "DELETED";
            default: return "UNKNOWN";
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminUpdateUserStatus(Long adminId, AdminUserStatusRequest request) {
        try {
            log.info("管理员更新用户状态，管理员ID: {}, 用户ID: {}, 新状态: {}", adminId, request.getUserId(), request.getStatus());
            
            // 校验参数
            if (adminId == null || request == null) {
                log.warn("管理员ID或请求参数为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getUserId() == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getStatus() == null) {
                log.warn("状态为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            User user = userMapper.selectById(request.getUserId());
            if (user == null) {
                log.warn("用户不存在，用户ID: {}", request.getUserId());
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            // 不能冻结自己
            if (user.getId().equals(adminId)) {
                log.warn("管理员不能操作自己的账户");
                throw new BusinessException(ErrorCode.CANNOT_OPERATE_SELF);
            }
            user.setStatus(request.getStatus());
            userMapper.updateById(user);
            log.info("用户状态更新成功，用户ID: {}, 新状态: {}", request.getUserId(), request.getStatus());
            // 记录操作日志（可选）
        } catch (BusinessException e) {
            log.error("管理员更新用户状态失败，管理员ID: {}, 用户ID: {}", adminId, request.getUserId(), e);
            throw e;
        } catch (Exception e) {
            log.error("管理员更新用户状态时发生系统错误，管理员ID: {}, 用户ID: {}", adminId, request.getUserId(), e);
            throw new RuntimeException("更新用户状态失败", e);
        }
    }

    @Override
    public void adminResetPassword(Long userId, String newPassword) {
        try {
            log.info("管理员重置密码，用户ID: {}", userId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (newPassword == null || newPassword.trim().isEmpty()) {
                log.warn("新密码为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            User user = userMapper.selectById(userId);
            if (user == null) {
                log.warn("用户不存在，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            user.setPasswordHash(passwordEncoder.encode(newPassword));
            userMapper.updateById(user);
            log.info("密码重置成功，用户ID: {}", userId);
        } catch (BusinessException e) {
            log.error("管理员重置密码失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("管理员重置密码时发生系统错误，用户ID: {}", userId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "密码重置失败");
        }
    }

    @Override
    public UserSimpleResponse getUserSimple(Long userId) {
        try {
            log.info("获取用户简要信息，用户ID: {}", userId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            UserDetailResponse detail = getUserDetail(userId);
            UserSimpleResponse response = UserSimpleResponse.builder()
                    .id(detail.getId())
                    .nickname(detail.getNickname())
                    .avatarUrl(detail.getAvatarUrl())
                    .creditLevel(detail.getCreditScore() != null ? detail.getCreditScore().getCreditLevel() : null)
                    .build();
            log.info("获取用户简要信息成功，用户ID: {}", userId);
            return response;
        } catch (BusinessException e) {
            log.error("获取用户简要信息失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("获取用户简要信息时发生系统错误，用户ID: {}", userId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "获取用户信息失败");
        }
    }

    @Override
    public boolean isAdmin(Long userId) {
        try {
            log.info("检查用户是否为管理员，用户ID: {}", userId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            User user = userMapper.selectById(userId);
            boolean isAdmin = user != null && user.getRole() == 2;
            log.info("检查用户是否为管理员完成，用户ID: {}, 结果: {}", userId, isAdmin);
            return isAdmin;
        } catch (BusinessException e) {
            log.error("检查用户是否为管理员失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("检查用户是否为管理员时发生系统错误，用户ID: {}", userId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "检查管理员权限失败");
        }
    }

    // 服务实现
    @Override
    public UserDetailResponse updateProfile(Long userId, UpdateProfileRequest request) {
        try {
            log.info("更新用户资料，用户ID: {}", userId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request == null) {
                log.warn("请求参数为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            User user = userMapper.selectById(userId);
            if (user == null) {
                log.warn("用户不存在，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            
            if (request.getNickname() != null) {
                user.setNickname(request.getNickname());
            }
            if (request.getPhone() != null) {
                user.setPhone(request.getPhone());
            }
            if (request.getEmail() != null) {
                user.setEmail(request.getEmail());
            }
            // 处理头像上传
            if (request.getAvatar() != null && !request.getAvatar().isEmpty()) {
                // 存储头像文件
                String avatarUrl = fileStorageService.storeFile(request.getAvatar());
                user.setAvatarUrl(avatarUrl);
            }
            user.setUpdateTime(LocalDateTime.now());
            userMapper.updateById(user);
            log.info("用户资料更新成功，用户ID: {}", userId);
            return getUserDetail(userId);
        } catch (BusinessException e) {
            log.error("更新用户资料失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("更新用户资料时发生系统错误，用户ID: {}", userId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "更新用户资料失败");
        }
    }

    // 服务实现
    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        try {
            log.info("修改密码，用户ID: {}", userId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (oldPassword == null || oldPassword.trim().isEmpty()) {
                log.warn("旧密码为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (newPassword == null || newPassword.trim().isEmpty()) {
                log.warn("新密码为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            User user = userMapper.selectById(userId);
            if (user == null) {
                log.warn("用户不存在，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            
            if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
                log.warn("旧密码错误，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.OLD_PASSWORD_ERROR);
            }
            
            user.setPasswordHash(passwordEncoder.encode(newPassword));
            user.setUpdateTime(LocalDateTime.now());
            userMapper.updateById(user);
            log.info("密码修改成功，用户ID: {}", userId);
        } catch (BusinessException e) {
            log.error("修改密码失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("修改密码时发生系统错误，用户ID: {}", userId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "修改密码失败");
        }
    }

    public void resetPasswordByStudentId(String studentId) {
        try {
            log.info("通过学号重置密码，学号: {}", studentId);
            
            // 校验参数
            if (studentId == null || studentId.trim().isEmpty()) {
                log.warn("学号为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getStudentId, studentId));
            if (user == null) {
                log.warn("用户不存在，学号: {}", studentId);
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            
            String defaultPassword = "123456"; // 或生成随机密码
            user.setPasswordHash(passwordEncoder.encode(defaultPassword));
            user.setUpdateTime(LocalDateTime.now());
            userMapper.updateById(user);
            log.info("通过学号重置密码成功，用户ID: {}, 学号: {}", user.getId(), studentId);
            // 可选：通过短信/邮件发送新密码，此处简化
        } catch (BusinessException e) {
            log.error("通过学号重置密码失败，学号: {}", studentId, e);
            throw e;
        } catch (Exception e) {
            log.error("通过学号重置密码时发生系统错误，学号: {}", studentId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "重置密码失败");
        }
    }
}