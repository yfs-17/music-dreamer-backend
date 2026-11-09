package com.music.singer.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.singer.dto.SingerSaveDTO;
import com.music.singer.entity.Singer;
import com.music.singer.mapper.SingerMapper;
import com.music.singer.service.AdminSingerService;
import com.music.singer.vo.SingerVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminSingerServiceImpl implements AdminSingerService {

    private static final int STATUS_ENABLED = 1;

    private final SingerMapper singerMapper;

    @Override
    public PageResult<SingerVO> page(PageQuery query) {
        String kw = StrUtil.trimToNull(query.getKeyword());
        Page<Singer> page = singerMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()),
                Wrappers.<Singer>lambdaQuery()
                        .and(kw != null, w -> w
                                .like(Singer::getSingerName, kw)
                                .or().like(Singer::getRegion, kw))
                        .orderByDesc(Singer::getId));
        return PageResult.of(page, SingerVO::from);
    }

    @Override
    public SingerVO create(SingerSaveDTO dto) {
        Singer singer = new Singer();
        singer.setSingerName(StrUtil.trim(dto.getSingerName()));
        singer.setUserId(dto.getUserId());
        singer.setAvatarUrl(StrUtil.trimToNull(dto.getAvatarUrl()));
        singer.setIntro(StrUtil.trimToNull(dto.getIntro()));
        singer.setRegion(StrUtil.trimToNull(dto.getRegion()));
        singer.setFollowCount(0);
        singer.setSongCount(0);
        singer.setStatus(dto.getStatus() == null ? STATUS_ENABLED : dto.getStatus());
        singerMapper.insert(singer);
        return SingerVO.from(singerMapper.selectById(singer.getId()));
    }

    @Override
    public SingerVO update(Long id, SingerSaveDTO dto) {
        requireSinger(id);
        singerMapper.update(null, Wrappers.<Singer>lambdaUpdate()
                .eq(Singer::getId, id)
                .set(Singer::getSingerName, StrUtil.trim(dto.getSingerName()))
                .set(Singer::getUserId, dto.getUserId())
                .set(Singer::getAvatarUrl, StrUtil.trimToNull(dto.getAvatarUrl()))
                .set(Singer::getIntro, StrUtil.trimToNull(dto.getIntro()))
                .set(Singer::getRegion, StrUtil.trimToNull(dto.getRegion()))
                .set(dto.getStatus() != null, Singer::getStatus,
                        dto.getStatus() == null ? STATUS_ENABLED : dto.getStatus()));
        return SingerVO.from(singerMapper.selectById(id));
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "状态只能是 0 或 1");
        }
        requireSinger(id);
        singerMapper.update(null, Wrappers.<Singer>lambdaUpdate()
                .eq(Singer::getId, id)
                .set(Singer::getStatus, status));
    }

    @Override
    public void updateSongCount(Long id, Integer count) {
        if (count == null || count < 0) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "作品数不能为负数");
        }
        requireSinger(id);
        singerMapper.update(null, Wrappers.<Singer>lambdaUpdate()
                .eq(Singer::getId, id)
                .set(Singer::getSongCount, count));
    }

    @Override
    public void delete(Long id) {
        requireSinger(id);
        singerMapper.deleteById(id);
    }

    private Singer requireSinger(Long id) {
        Singer singer = singerMapper.selectById(id);
        if (singer == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "歌手不存在");
        }
        return singer;
    }
}
