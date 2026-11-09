package com.music.music.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.music.music.entity.Banner;
import com.music.music.mapper.BannerMapper;
import com.music.music.service.BannerService;
import com.music.music.vo.BannerVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {

    private static final int STATUS_ENABLED = 1;

    private final BannerMapper bannerMapper;

    @Override
    public List<BannerVO> list() {
        return bannerMapper.selectList(Wrappers.<Banner>lambdaQuery()
                        .eq(Banner::getStatus, STATUS_ENABLED)
                        .orderByAsc(Banner::getSort)
                        .orderByAsc(Banner::getId))
                .stream()
                .map(BannerVO::from)
                .toList();
    }
}
