package com.music.admin.controller;

import com.music.admin.dto.NoticeSaveDTO;
import com.music.admin.security.AdminGuard;
import com.music.admin.service.NoticeService;
import com.music.admin.vo.NoticeVO;
import com.music.common.constants.CommonConstants;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 公告。公开读只有 /list 与 /detail/{id}，其余需要管理员。
 *
 * <p>公告表在 music_admin_db，所以接口挂在 music-admin，而不是 music-msg。
 * 网关白名单也按这两个精确路径配置，避免 /manage/list 被一起放行。
 */
@RestController
@RequestMapping("/admin/notice")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    /* ------------------------------ 公开 ------------------------------ */

    @GetMapping("/list")
    public R<PageResult<NoticeVO>> list(PageQuery query) {
        return R.ok(noticeService.pagePublished(query));
    }

    @GetMapping("/detail/{id}")
    public R<NoticeVO> detail(@PathVariable Long id) {
        return R.ok(noticeService.detailPublished(id));
    }

    /* ------------------------------ 管理端 ------------------------------ */

    @GetMapping("/manage/list")
    public R<PageResult<NoticeVO>> manageList(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            PageQuery query) {
        AdminGuard.require(role);
        return R.ok(noticeService.pageAll(query));
    }

    @PostMapping
    public R<NoticeVO> create(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long adminId,
            @RequestHeader(value = CommonConstants.USERNAME_HEADER, required = false) String adminName,
            @Valid @RequestBody NoticeSaveDTO dto) {
        AdminGuard.require(role);
        return R.ok("发布成功", noticeService.create(adminId, adminName, dto));
    }

    @PutMapping("/{id}")
    public R<NoticeVO> update(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @PathVariable Long id,
            @Valid @RequestBody NoticeSaveDTO dto) {
        AdminGuard.require(role);
        return R.ok("保存成功", noticeService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @PathVariable Long id) {
        AdminGuard.require(role);
        noticeService.delete(id);
        return R.ok("已删除", null);
    }
}
