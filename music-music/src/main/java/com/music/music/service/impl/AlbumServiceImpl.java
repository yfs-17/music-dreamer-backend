package com.music.music.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.music.entity.Album;
import com.music.music.mapper.AlbumMapper;
import com.music.music.service.AlbumService;
import com.music.music.vo.AlbumVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AlbumServiceImpl implements AlbumService {

    private final AlbumMapper albumMapper;

    @Override
    public PageResult<AlbumVO> page(PageQuery query, Long singerId) {
        String kw = StrUtil.trimToNull(query.getKeyword());
        LambdaQueryWrapper<Album> wrapper = Wrappers.<Album>lambdaQuery()
                .eq(singerId != null, Album::getSingerId, singerId)
                .and(kw != null, w -> w
                        .like(Album::getAlbumName, kw)
                        .or().like(Album::getSingerName, kw))
                .orderByDesc(Album::getCreateTime)
                .orderByDesc(Album::getId);
        Page<Album> page = albumMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        return PageResult.of(page, AlbumVO::from);
    }

    @Override
    public AlbumVO detail(Long id) {
        Album album = albumMapper.selectById(id);
        if (album == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "专辑不存在");
        }
        return AlbumVO.from(album);
    }
}
