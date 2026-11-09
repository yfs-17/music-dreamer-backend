package com.music.music.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.music.entity.Song;
import com.music.music.mapper.SongMapper;
import com.music.music.vo.SongVO;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SongServiceImplTest {

    @Mock
    private SongMapper songMapper;

    @InjectMocks
    private SongServiceImpl songService;

    /** 纯单元测试没有 MyBatis 启动流程，lambda 条件构造需要手动注册表信息 */
    @BeforeAll
    static void initTableInfo() {
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""), Song.class);
    }

    private Song song(Long id, Integer status) {
        Song song = new Song();
        song.setId(id);
        song.setSongName("Song-" + id);
        song.setSingerId(1L);
        song.setSingerName("Singer");
        song.setAudioUrl("https://example.com/a.mp3");
        song.setStatus(status);
        return song;
    }

    @Test
    void detail_whenMissing_shouldThrowNotFound() {
        when(songMapper.selectById(1L)).thenReturn(null);

        BizException ex = assertThrows(BizException.class, () -> songService.detail(1L));

        assertEquals(ResultCode.NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    void detail_whenOffline_shouldThrowNotFound() {
        when(songMapper.selectById(2L)).thenReturn(song(2L, 0));

        BizException ex = assertThrows(BizException.class, () -> songService.detail(2L));

        assertEquals(ResultCode.NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    void detail_whenOnline_shouldMapFields() {
        when(songMapper.selectById(3L)).thenReturn(song(3L, 1));

        SongVO vo = songService.detail(3L);

        assertEquals(3L, vo.getId());
        assertEquals("Song-3", vo.getSongName());
        assertEquals("Singer", vo.getSingerName());
    }

    @Test
    void search_withBlankKeyword_shouldNotQueryDatabase() {
        PageQuery query = new PageQuery();
        query.setKeyword("   ");

        PageResult<SongVO> result = songService.search(query);

        assertEquals(0, result.getTotal());
        assertTrue(result.getRecords().isEmpty());
        verifyNoInteractions(songMapper);
    }

    @Test
    void rank_unknownType_shouldFallbackToHotList() {
        when(songMapper.selectList(any(Wrapper.class))).thenReturn(List.of(song(1L, 1)));

        List<SongVO> result = songService.rank("unknown", 10);

        assertEquals(1, result.size());
        assertEquals("Song-1", result.get(0).getSongName());
    }
}
