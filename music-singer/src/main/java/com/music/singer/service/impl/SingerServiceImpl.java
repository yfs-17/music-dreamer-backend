package com.music.singer.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.singer.entity.Singer;
import com.music.singer.mapper.SingerMapper;
import com.music.singer.service.SingerService;
import com.music.singer.vo.SingerVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SingerServiceImpl implements SingerService {

    private static final int STATUS_ENABLED = 1;
    private static final int MAX_LIMIT = 50;

    private final SingerMapper singerMapper;

    @Override
    public PageResult<SingerVO> page(PageQuery query) {
        String kw = StrUtil.trimToNull(query.getKeyword());
        LambdaQueryWrapper<Singer> wrapper = Wrappers.<Singer>lambdaQuery()
                .eq(Singer::getStatus, STATUS_ENABLED)
                .and(kw != null, w -> w
                        .like(Singer::getSingerName, kw)
                        .or().like(Singer::getRegion, kw))
                // 关注数更高的排前面，同一水平再按作品数
                .orderByDesc(Singer::getFollowCount)
                .orderByDesc(Singer::getSongCount)
                .orderByDesc(Singer::getId);
        Page<Singer> page = singerMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        return PageResult.of(page, SingerVO::from);
    }

    @Override
    public List<SingerVO> hot(int limit) {
        return singerMapper.selectList(Wrappers.<Singer>lambdaQuery()
                        .eq(Singer::getStatus, STATUS_ENABLED)
                        .orderByDesc(Singer::getFollowCount)
                        .orderByDesc(Singer::getSongCount)
                        .last("limit " + normalizeLimit(limit)))
                .stream()
                .map(SingerVO::from)
                .toList();
    }

    @Override
    public SingerVO detail(Long id) {
        Singer singer = singerMapper.selectById(id);
        if (singer == null || !Integer.valueOf(STATUS_ENABLED).equals(singer.getStatus())) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "歌手不存在或已下架");
        }
        return SingerVO.from(singer);
    }

    private int normalizeLimit(int limit) {
        return Math.min(Math.max(limit, 1), MAX_LIMIT);
    }
}
