package com.music.upload.controller;

import com.music.common.constants.CommonConstants;
import com.music.common.core.R;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.upload.enums.FileType;
import com.music.upload.service.FileService;
import com.music.upload.vo.FileRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传，全部要求登录。
 * 网关 StripPrefix=1 后到达本服务是 /upload/**。
 */
@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
public class UploadController {

    private final FileService fileService;

    @PostMapping("/audio")
    public R<FileRecordVO> audio(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @RequestParam("file") MultipartFile file) {
        return R.ok("上传成功",
                fileService.upload(requireUserId(userId), file, FileType.AUDIO.getCode()));
    }

    @PostMapping("/cover")
    public R<FileRecordVO> cover(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @RequestParam("file") MultipartFile file) {
        return R.ok("上传成功",
                fileService.upload(requireUserId(userId), file, FileType.COVER.getCode()));
    }

    @PostMapping("/lyric")
    public R<FileRecordVO> lyric(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @RequestParam("file") MultipartFile file) {
        return R.ok("上传成功",
                fileService.upload(requireUserId(userId), file, FileType.LYRIC.getCode()));
    }

    @PostMapping("/avatar")
    public R<FileRecordVO> avatar(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @RequestParam("file") MultipartFile file) {
        return R.ok("上传成功",
                fileService.upload(requireUserId(userId), file, FileType.AVATAR.getCode()));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @PathVariable Long id) {
        fileService.delete(requireUserId(userId), id);
        return R.ok("已删除", null);
    }

    private Long requireUserId(Long userId) {
        if (userId == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }
}
