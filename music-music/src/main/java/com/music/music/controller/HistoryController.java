package com.music.music.controller;

import com.music.common.constants.CommonConstants;
import com.music.common.core.PageQuery;
import com.music.common.core.PageResult;
import com.music.common.core.R;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.music.dto.PlayRecordDTO;
import com.music.music.service.HistoryService;
import com.music.music.vo.HistoryVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 收听历史。两个接口都要求登录，userId 只认网关校验 token 后写入的 X-User-Id。
 */
@RestController
@RequestMapping("/music/history")
@RequiredArgsConstructor
public class HistoryController {

    private final HistoryService historyService;

    @GetMapping("/list")
    public R<PageResult<HistoryVO>> list(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            PageQuery query) {
        return R.ok(historyService.page(requireUserId(userId), query));
    }

    @PostMapping("/record")
    public R<Void> record(
            @RequestHeader(value = CommonConstants.USER_ID_HEADER, required = false) Long userId,
            @Valid @RequestBody PlayRecordDTO dto) {
        historyService.record(requireUserId(userId), dto);
        return R.ok();
    }

    /** 绕过网关直连本服务时没有 X-User-Id，按未登录处理 */
    private Long requireUserId(Long userId) {
        if (userId == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }
}
