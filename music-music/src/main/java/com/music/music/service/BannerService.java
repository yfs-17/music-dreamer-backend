package com.music.music.service;

import com.music.music.vo.BannerVO;

import java.util.List;

public interface BannerService {

    /** 当前展示中的推荐位，按 sort 升序 */
    List<BannerVO> list();
}
