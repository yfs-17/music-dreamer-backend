package com.music.auth.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.music.auth.dto.LoginDTO;
import com.music.auth.entity.User;
import com.music.auth.mapper.UserMapper;
import com.music.auth.vo.LoginVO;
import com.music.common.exception.BizException;
import com.music.common.utils.JwtUtils;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtils jwtUtils;
    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @InjectMocks
    private AuthServiceImpl authService;

    /** 纯单元测试没有 MyBatis 启动流程，lambda 条件构造需要手动注册表信息 */
    @BeforeAll
    static void initTableInfo() {
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""), User.class);
    }

    private LoginDTO loginDTO() {
        LoginDTO dto = new LoginDTO();
        dto.setAccount("alice");
        dto.setPassword("secret123");
        return dto;
    }

    private User user(Integer status, Integer role) {
        User user = new User();
        user.setId(1L);
        user.setUsername("alice");
        user.setNickname("Alice");
        user.setPassword("bcrypt-hash");
        user.setRole(role);
        user.setStatus(status);
        return user;
    }

    @Test
    void login_whenAccountMissing_shouldUseGenericMessage() {
        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(null);

        BizException ex = assertThrows(BizException.class, () -> authService.login(loginDTO()));

        // 不能暴露“账号是否存在”
        assertEquals("账号或密码错误", ex.getMessage());
    }

    @Test
    void login_whenPasswordWrong_shouldUseGenericMessage() {
        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(user(1, 1));
        when(passwordEncoder.matches("secret123", "bcrypt-hash")).thenReturn(false);

        BizException ex = assertThrows(BizException.class, () -> authService.login(loginDTO()));

        assertEquals("账号或密码错误", ex.getMessage());
    }

    @Test
    void login_whenDisabled_shouldReject() {
        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(user(0, 1));
        when(passwordEncoder.matches("secret123", "bcrypt-hash")).thenReturn(true);

        BizException ex = assertThrows(BizException.class, () -> authService.login(loginDTO()));

        assertEquals("账号已被禁用，请联系管理员", ex.getMessage());
    }

    @Test
    void login_whenOk_shouldIssueTokenWithRole() {
        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(user(1, 3));
        when(passwordEncoder.matches("secret123", "bcrypt-hash")).thenReturn(true);
        when(jwtUtils.createTokenWithRole(1L, "alice", 3)).thenReturn("token-value");
        when(jwtUtils.getExpireSeconds()).thenReturn(3600L);

        LoginVO result = authService.login(loginDTO());

        assertEquals("token-value", result.getToken());
        assertEquals("Bearer", result.getTokenType());
        assertEquals(3600L, result.getExpiresIn());
        assertEquals(3, result.getUserInfo().getRole());
        assertEquals("alice", result.getUserInfo().getUsername());
    }
}
