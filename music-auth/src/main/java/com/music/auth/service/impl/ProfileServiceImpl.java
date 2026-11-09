package com.music.auth.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.music.auth.dto.UpdateProfileDTO;
import com.music.auth.entity.User;
import com.music.auth.mapper.UserMapper;
import com.music.auth.service.ProfileService;
import com.music.auth.vo.UserInfoVO;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserMapper userMapper;

    @Override
    public UserInfoVO updateProfile(Long userId, UpdateProfileDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            // 逻辑删除的用户 selectById 会返回 null，这里一并挡掉
            throw new BizException("用户不存在");
        }

        // 用 UpdateWrapper 而不是 updateById：清空字段要真的写 NULL，
        // 而 updateById 的 NOT_NULL 策略会把 null 值整个跳过，压根清不掉。
        LambdaUpdateWrapper<User> update = Wrappers.<User>lambdaUpdate().eq(User::getId, userId);
        boolean changed = false;

        // 下面每个分支都必须先判 null。null 表示「本次不改」，空串表示「清空」，
        // 两者语义相反，所以别图省事把它们合并成一次 isNotBlank 判断。
        if (dto.getNickname() != null) {
            String nickname = StrUtil.trim(dto.getNickname());
            if (StrUtil.isEmpty(nickname)) {
                // 昵称是展示名，清空后前端与消息列表没东西可显示，这里不放行
                throw new BizException(ResultCode.PARAM_ERROR.getCode(), "昵称不能为空");
            }
            update.set(User::getNickname, nickname);
            changed = true;
        }
        if (dto.getAvatarUrl() != null) {
            // 空串统一落成 NULL，避免库里 NULL 与空串两种「没有头像」并存
            update.set(User::getAvatarUrl, StrUtil.trimToNull(dto.getAvatarUrl()));
            changed = true;
        }
        if (dto.getEmail() != null) {
            String email = StrUtil.trimToNull(dto.getEmail());
            requireEmailAvailable(email, userId);
            update.set(User::getEmail, email);
            changed = true;
        }
        if (dto.getPhone() != null) {
            String phone = StrUtil.trimToNull(dto.getPhone());
            requirePhoneAvailable(phone, userId);
            update.set(User::getPhone, phone);
            changed = true;
        }
        if (dto.getGender() != null) {
            // 取值范围由 DTO 上的 @Min/@Max 把关，这里不再重复
            update.set(User::getGender, dto.getGender());
            changed = true;
        }
        if (dto.getBirthday() != null) {
            update.set(User::getBirthday, parseBirthday(dto.getBirthday()));
            changed = true;
        }
        if (dto.getSignature() != null) {
            update.set(User::getSignature, StrUtil.trimToNull(dto.getSignature()));
            changed = true;
        }

        // 一个字段都没传时 update 的 SET 子句是空的，直接执行会拼出非法 SQL
        if (!changed) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "没有需要修改的内容");
        }

        // 不能传实体做 update：那会按 NOT_NULL 策略再拼一遍 set，把上面的清空语义盖掉。
        // 逻辑删除条件由 MyBatis-Plus 自动追加，不必手写 is_deleted = 0。
        try {
            userMapper.update(null, update);
        } catch (DuplicateKeyException e) {
            // 并发修改时上面的可用性检查可能同时通过，由唯一索引兜底
            throw new BizException(ResultCode.PARAM_ERROR.getCode(),
                    "邮箱或手机号已被其他账号使用");
        }

        // 重新查一次而不是用内存里的 user 拼返回值：这样拿到的才是库里真实的值
        return UserInfoVO.from(userMapper.selectById(userId));
    }

    /** 邮箱为空表示清空，不做唯一性检查；非空时不能与其他账号重复 */
    private void requireEmailAvailable(String email, Long userId) {
        if (email == null) {
            return;
        }
        long used = userMapper.selectCount(Wrappers.<User>lambdaQuery()
                .eq(User::getEmail, email)
                .ne(User::getId, userId));
        if (used > 0) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "该邮箱已被其他账号使用");
        }
    }

    /** 手机号为空表示清空，不做唯一性检查；非空时不能与其他账号重复 */
    private void requirePhoneAvailable(String phone, Long userId) {
        if (phone == null) {
            return;
        }
        long used = userMapper.selectCount(Wrappers.<User>lambdaQuery()
                .eq(User::getPhone, phone)
                .ne(User::getId, userId));
        if (used > 0) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "该手机号已被其他账号使用");
        }
    }

    /**
     * 空串表示清空生日。
     * 格式已由 DTO 的 @Pattern 挡住，这里只兜「格式对但日期不存在」的情况，如 2025-02-30。
     */
    private LocalDate parseBirthday(String birthday) {
        String value = StrUtil.trim(birthday);
        if (StrUtil.isEmpty(value)) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "生日不是一个有效的日期");
        }
    }
}
