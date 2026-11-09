package com.music.like.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.music.like.dto.LikeToggleDTO;
import com.music.like.entity.UserLike;
import com.music.like.mapper.UserLikeMapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LikeServiceImplTest {

    @Mock
    private UserLikeMapper userLikeMapper;

    @InjectMocks
    private LikeServiceImpl likeService;

    /** 纯单元测试没有 MyBatis 启动流程，lambda 条件构造需要手动注册表信息 */
    @BeforeAll
    static void initTableInfo() {
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""), UserLike.class);
    }

    private LikeToggleDTO dto(Long targetId, Integer targetType) {
        LikeToggleDTO dto = new LikeToggleDTO();
        dto.setTargetId(targetId);
        dto.setTargetType(targetType);
        dto.setTargetName("target");
        return dto;
    }

    @Test
    void toggle_whenNotLiked_shouldInsertAndReturnTrue() {
        when(userLikeMapper.selectOne(any(Wrapper.class))).thenReturn(null);

        boolean liked = likeService.toggle(1L, dto(10L, 1));

        assertTrue(liked);
        verify(userLikeMapper).insert(any(UserLike.class));
    }

    @Test
    void toggle_whenLiked_shouldDeleteAndReturnFalse() {
        UserLike existing = new UserLike();
        existing.setId(99L);
        when(userLikeMapper.selectOne(any(Wrapper.class))).thenReturn(existing);

        boolean liked = likeService.toggle(1L, dto(10L, 1));

        assertFalse(liked);
        verify(userLikeMapper).deleteById(99L);
    }

    @Test
    void statusBatch_withEmptyIds_shouldReturnEmptyMap() {
        assertTrue(likeService.statusBatch(1L, List.of(), 1).isEmpty());
        assertTrue(likeService.statusBatch(1L, null, 1).isEmpty());
    }

    @Test
    void statusBatch_shouldMarkOnlyLikedTargets() {
        UserLike liked = new UserLike();
        liked.setTargetId(1L);
        when(userLikeMapper.selectList(any(Wrapper.class))).thenReturn(List.of(liked));

        Map<Long, Boolean> result = likeService.statusBatch(1L, List.of(1L, 2L), 1);

        assertEquals(Boolean.TRUE, result.get(1L));
        assertEquals(Boolean.FALSE, result.get(2L));
    }
}
