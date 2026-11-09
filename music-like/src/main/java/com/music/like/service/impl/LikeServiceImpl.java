package com.music.like.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.like.dto.LikeToggleDTO;
import com.music.like.entity.UserLike;
import com.music.like.mapper.UserLikeMapper;
import com.music.like.service.LikeService;
import com.music.like.vo.LikeRecordVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final UserLikeMapper userLikeMapper;

    @Override
    public boolean toggle(Long userId, LikeToggleDTO dto) {
        UserLike existing = userLikeMapper.selectOne(Wrappers.<UserLike>lambdaQuery()
                .eq(UserLike::getUserId, userId)
                .eq(UserLike::getTargetId, dto.getTargetId())
                .eq(UserLike::getTargetType, dto.getTargetType())
                .last("limit 1"));

        if (existing != null) {
            userLikeMapper.deleteById(existing.getId());
            return false;
        }

        UserLike like = new UserLike();
        like.setUserId(userId);
        like.setTargetId(dto.getTargetId());
        like.setTargetType(dto.getTargetType());
        like.setTargetName(dto.getTargetName());
        like.setTargetCover(dto.getTargetCover());
        try {
            userLikeMapper.insert(like);
        } catch (DuplicateKeyException e) {
            // 并发双击：唯一索引 uk_user_target 挡住了第二次插入，目标状态仍是“已收藏”
            log.warn("并发收藏撞唯一索引: userId={}, targetId={}, targetType={}",
                    userId, dto.getTargetId(), dto.getTargetType());
        }
        return true;
    }

    @Override
    public PageResult<LikeRecordVO> page(Long userId, Integer targetType, PageQuery query) {
        Page<UserLike> page = userLikeMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()),
                Wrappers.<UserLike>lambdaQuery()
                        .eq(UserLike::getUserId, userId)
                        .eq(targetType != null, UserLike::getTargetType, targetType)
                        .orderByDesc(UserLike::getCreateTime)
                        .orderByDesc(UserLike::getId));
        return PageResult.of(page, LikeRecordVO::from);
    }

    @Override
    public boolean status(Long userId, Long targetId, Integer targetType) {
        return userLikeMapper.selectCount(Wrappers.<UserLike>lambdaQuery()
                .eq(UserLike::getUserId, userId)
                .eq(UserLike::getTargetId, targetId)
                .eq(UserLike::getTargetType, targetType)) > 0;
    }

    @Override
    public Map<Long, Boolean> statusBatch(Long userId, List<Long> targetIds, Integer targetType) {
        if (targetIds == null || targetIds.isEmpty()) {
            return Map.of();
        }
        // 上限防止有人一次传几万个 ID 打爆 SQL
        List<Long> ids = targetIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .limit(100)
                .toList();
        if (ids.isEmpty()) {
            return Map.of();
        }

        Set<Long> liked = userLikeMapper.selectList(Wrappers.<UserLike>lambdaQuery()
                        .eq(UserLike::getUserId, userId)
                        .eq(UserLike::getTargetType, targetType)
                        .in(UserLike::getTargetId, ids))
                .stream()
                .map(UserLike::getTargetId)
                .collect(Collectors.toSet());

        Map<Long, Boolean> result = new LinkedHashMap<>();
        ids.forEach(id -> result.put(id, liked.contains(id)));
        return result;
    }
}
