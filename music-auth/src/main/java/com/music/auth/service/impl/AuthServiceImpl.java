package com.music.auth.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.music.auth.dto.LoginDTO;
import com.music.auth.dto.RegisterDTO;
import com.music.auth.dto.UpdatePasswordDTO;
import com.music.auth.entity.User;
import com.music.auth.mapper.UserMapper;
import com.music.auth.service.AuthService;
import com.music.auth.vo.LoginVO;
import com.music.auth.vo.UserInfoVO;
import com.music.common.constants.CommonConstants;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.common.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    /** 用户不存在与密码错误共用，避免把「这个用户名存不存在」暴露给攻击者 */
    private static final String BAD_CREDENTIALS = "用户名或密码错误";

    private static final int ROLE_USER = 1;
    private static final int STATUS_ENABLED = 1;
    private static final int STATUS_DISABLED = 0;
    private static final int GENDER_UNKNOWN = 0;
    private static final int NOT_DELETED = 0;

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public LoginVO login(LoginDTO dto) {
        String username = StrUtil.trim(dto.getUsername());

        // 登录只认用户名 + 密码，不再支持邮箱 / 手机号
        User user = userMapper.selectOne(Wrappers.<User>lambdaQuery()
                .eq(User::getUsername, username)
                .last("limit 1"));

        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(ResultCode.UNAUTHORIZED.getCode(), BAD_CREDENTIALS);
        }
        if (user.getStatus() == null || user.getStatus() == STATUS_DISABLED) {
            throw new BizException("账号已被禁用，请联系管理员");
        }

        return issueToken(user);
    }

    @Override
    public LoginVO register(RegisterDTO dto) {
        String username = StrUtil.trim(dto.getUsername());
        if (userMapper.selectCount(Wrappers.<User>lambdaQuery().eq(User::getUsername, username)) > 0) {
            throw new BizException("用户名已被占用");
        }
        String nickname = StrUtil.trimToNull(dto.getNickname());
        if (nickname == null) {
            // 选填项没填时自动生成，避免昵称留空被前端显示成用户名
            nickname = "用户" + String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
        }

        String email = StrUtil.trimToNull(dto.getEmail());
        if (email == null) {
            email = randomUniqueEmail();
        } else if (userMapper.selectCount(Wrappers.<User>lambdaQuery().eq(User::getEmail, email)) > 0) {
            throw new BizException("邮箱已被注册");
        }

        String phone = StrUtil.trimToNull(dto.getPhone());
        if (phone == null) {
            phone = randomUniquePhone();
        } else if (userMapper.selectCount(Wrappers.<User>lambdaQuery().eq(User::getPhone, phone)) > 0) {
            throw new BizException("手机号已被注册");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(nickname);
        user.setEmail(email);
        user.setPhone(phone);
        user.setGender(GENDER_UNKNOWN);
        user.setRole(ROLE_USER);
        user.setStatus(STATUS_ENABLED);
        user.setIsDeleted(NOT_DELETED);

        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            // 上面的查重挡不住并发注册，最终还是要靠唯一索引。
            // 兜住它，避免并发下的重复提交变成 500。
            log.warn("注册撞唯一索引: username={}", username);
            throw new BizException("用户名、邮箱或手机号已被占用");
        }

        return issueToken(user);
    }

    @Override
    public void logout(String token) {
        // 网关已验过一遍，但直连服务的请求不经过网关，这里仍需自己验
        if (!jwtUtils.verify(token)) {
            return;
        }
        String jti = jwtUtils.getJti(token);
        long remaining = jwtUtils.getRemainingSeconds(token);
        if (StrUtil.isBlank(jti) || remaining <= 0) {
            // 没有 jti 的是改造前签发的老 token；已过期的没必要占 Redis
            return;
        }
        // TTL 取剩余有效期：token 自然过期后这个 key 自动消失，黑名单不会无限膨胀
        stringRedisTemplate.opsForValue().set(
                CommonConstants.AUTH_BLACKLIST_PREFIX + jti, "1", remaining, TimeUnit.SECONDS);
    }

    @Override
    public UserInfoVO currentUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        return UserInfoVO.from(user);
    }

    @Override
    public void changePassword(Long userId, String token, UpdatePasswordDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        // 账号已经登录了，不存在账号枚举的问题，所以这里可以明说是哪一项不对
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "原密码不正确");
        }
        if (passwordEncoder.matches(dto.getNewPassword(), user.getPassword())) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "新密码不能与原密码相同");
        }

        // 只 set password 一列。这里不担心 NOT_NULL 跳过问题（密码不可能是 null），
        // 用 wrapper 是为了别把整个实体写回去覆盖掉并发改动。
        userMapper.update(null, Wrappers.<User>lambdaUpdate()
                .eq(User::getId, userId)
                .set(User::getPassword, passwordEncoder.encode(dto.getNewPassword())));

        // 放在 update 之后：改库失败时不该白白把用户踢下线。
        // 不能再用原来的 token，也不能签新的 —— 密码是怎么泄露出去的无法判断，
        // 让用户拿新密码重新登录一次，是这里唯一能给的确定性。
        logout(token);

        log.info("用户修改密码成功，当前 token 已置为失效: userId={}", userId);
    }

    /** 注册时邮箱选填。没填就生成一个不会被占用的占位邮箱，登录已不再依赖邮箱 */
    private String randomUniqueEmail() {
        for (int i = 0; i < 5; i++) {
            String email = "user_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12)
                    + "@music.local";
            if (userMapper.selectCount(Wrappers.<User>lambdaQuery().eq(User::getEmail, email)) == 0) {
                return email;
            }
        }
        throw new BizException("生成随机邮箱失败，请重试");
    }

    /** 注册时手机号选填。没填就生成一个合法格式的占位号码 */
    private String randomUniquePhone() {
        for (int i = 0; i < 5; i++) {
            StringBuilder phone = new StringBuilder("1");
            phone.append(3 + ThreadLocalRandom.current().nextInt(7));
            for (int j = 0; j < 9; j++) {
                phone.append(ThreadLocalRandom.current().nextInt(10));
            }
            String value = phone.toString();
            if (userMapper.selectCount(Wrappers.<User>lambdaQuery().eq(User::getPhone, value)) == 0) {
                return value;
            }
        }
        throw new BizException("生成随机手机号失败，请重试");
    }

    private LoginVO issueToken(User user) {
        // 把 role 写进 token，网关注入 X-User-Role，admin 服务据此做管理员校验
        String token = jwtUtils.createTokenWithRole(
                user.getId(), user.getUsername(), user.getRole());
        return LoginVO.of(token, jwtUtils.getExpireSeconds(), UserInfoVO.from(user));
    }
}
