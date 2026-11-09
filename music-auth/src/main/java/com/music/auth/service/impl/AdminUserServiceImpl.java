package com.music.auth.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.auth.entity.User;
import com.music.auth.mapper.UserMapper;
import com.music.auth.service.AdminUserService;
import com.music.auth.vo.AdminUserVO;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private static final int ROLE_USER = 1;
    private static final int ROLE_ADMIN = 3;

    private final UserMapper userMapper;

    @Override
    public PageResult<AdminUserVO> page(PageQuery query) {
        String kw = StrUtil.trimToNull(query.getKeyword());
        LambdaQueryWrapper<User> wrapper = Wrappers.<User>lambdaQuery()
                .and(kw != null, w -> w
                        .like(User::getUsername, kw)
                        .or().like(User::getNickname, kw)
                        .or().like(User::getEmail, kw)
                        .or().like(User::getPhone, kw))
                .orderByDesc(User::getCreateTime)
                .orderByDesc(User::getId);
        Page<User> page = userMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        return PageResult.of(page, AdminUserVO::from);
    }

    @Override
    public long count() {
        return userMapper.selectCount(null);
    }

    @Override
    public Map<String, Object> stats(int days) {
        int range = Math.min(Math.max(days, 1), 90);

        long userCount = userMapper.selectCount(null);
        long disabledUserCount = userMapper.selectCount(Wrappers.<User>lambdaQuery()
                .eq(User::getStatus, 0));
        long adminCount = userMapper.selectCount(Wrappers.<User>lambdaQuery()
                .eq(User::getRole, ROLE_ADMIN));

        List<Map<String, Object>> registerTrend = userMapper.countRegisterTrend(range - 1).stream()
                .map(row -> {
                    Map<String, Object> point = new LinkedHashMap<>();
                    point.put("date", String.valueOf(row.get("d")));
                    point.put("count", ((Number) row.get("cnt")).longValue());
                    return point;
                })
                .toList();

        List<Map<String, Object>> recentUsers = userMapper.selectList(Wrappers.<User>lambdaQuery()
                        .select(User::getId, User::getUsername, User::getNickname, User::getCreateTime)
                        .orderByDesc(User::getCreateTime)
                        .orderByDesc(User::getId)
                        .last("LIMIT 8"))
                .stream()
                .map(user -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", user.getId());
                    item.put("username", user.getUsername());
                    item.put("nickname", user.getNickname());
                    item.put("createTime", user.getCreateTime() == null ? null
                            : user.getCreateTime()
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                    return item;
                })
                .toList();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("userCount", userCount);
        stats.put("disabledUserCount", disabledUserCount);
        stats.put("adminCount", adminCount);
        stats.put("registerTrend", registerTrend);
        stats.put("recentUsers", recentUsers);
        return stats;
    }

    @Override
    public java.util.List<Long> allIds() {
        return userMapper.selectObjs(Wrappers.<User>lambdaQuery()
                        .select(User::getId)
                        .orderByAsc(User::getId))
                .stream()
                .filter(java.util.Objects::nonNull)
                .map(id -> ((Number) id).longValue())
                .toList();
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "状态只能是 0 或 1");
        }
        requireUser(id);
        userMapper.update(null, Wrappers.<User>lambdaUpdate()
                .eq(User::getId, id)
                .set(User::getStatus, status));
    }

    @Override
    public void updateRole(Long id, Integer role) {
        if (role == null || role < ROLE_USER || role > ROLE_ADMIN) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "角色取值不正确");
        }
        User user = requireUser(id);
        if (user.getRole() != null && user.getRole() == ROLE_ADMIN && role != ROLE_ADMIN) {
            // 防止把最后一个管理员降级，导致后台无人可管
            long admins = userMapper.selectCount(Wrappers.<User>lambdaQuery()
                    .eq(User::getRole, ROLE_ADMIN));
            if (admins <= 1) {
                throw new BizException("至少需要保留一个管理员");
            }
        }
        userMapper.update(null, Wrappers.<User>lambdaUpdate()
                .eq(User::getId, id)
                .set(User::getRole, role));
    }

    private User requireUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "用户不存在");
        }
        return user;
    }
}
