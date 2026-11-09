package com.music.admin.controller;

import com.music.admin.client.InternalClient;
import com.music.admin.dto.BatchPushRequest;
import com.music.admin.dto.MessagePushDTO;
import com.music.admin.security.AdminGuard;
import com.music.common.constants.CommonConstants;
import com.music.common.core.R;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 消息推送：数据在 msg 库，转发到 music-msg 的内部接口。
 * 广播时先从 auth 取全部用户 ID（拆库后 msg 服务看不到用户表）。
 */
@Slf4j
@RestController
@RequestMapping("/admin/message")
@RequiredArgsConstructor
public class AdminMessageController {

    /** 单次最多选择的接收用户数，避免误操作把全量用户当多选发送 */
    private static final int MAX_RECIPIENTS = 500;

    private final InternalClient internalClient;

    @PostMapping("/push")
    public R<Integer> push(
            @RequestHeader(value = CommonConstants.USER_ROLE_HEADER, required = false) Integer role,
            @Valid @RequestBody MessagePushDTO dto) {
        AdminGuard.require(role);

        if (Boolean.TRUE.equals(dto.getBroadcast())) {
            List<Long> userIds = internalClient.get("music-auth", "/internal/user/ids", Map.of(),
                    new ParameterizedTypeReference<R<List<Long>>>() {
                    });
            if (userIds.isEmpty()) {
                return R.ok("暂无用户可推送", 0);
            }
            Integer sent = internalClient.post("music-msg", "/internal/message/push-batch", Map.of(),
                    new BatchPushRequest(userIds, dto.getTitle(), dto.getContent(), dto.getType()),
                    new ParameterizedTypeReference<R<Integer>>() {
                    });
            log.info("广播消息已发送: title={}, users={}", dto.getTitle(), sent);
            return R.ok("广播成功", sent);
        }

        // 指定用户：优先 userIds（多选），同时兼容旧的单用户 userId
        List<Long> userIds = dto.getUserIds();
        if (userIds == null || userIds.isEmpty()) {
            if (dto.getUserId() == null) {
                throw new BizException(ResultCode.PARAM_ERROR.getCode(), "请选择接收用户");
            }
            userIds = List.of(dto.getUserId());
        }
        userIds = userIds.stream()
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        if (userIds.isEmpty()) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "请选择接收用户");
        }
        if (userIds.size() > MAX_RECIPIENTS) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(),
                    "单次最多选择 " + MAX_RECIPIENTS + " 位用户");
        }

        Integer sent = internalClient.post("music-msg", "/internal/message/push-batch", Map.of(),
                new BatchPushRequest(userIds, dto.getTitle(), dto.getContent(), dto.getType()),
                new ParameterizedTypeReference<R<Integer>>() {
                });
        log.info("指定用户消息已发送: title={}, users={}", dto.getTitle(), sent);
        return R.ok("推送成功", sent);
    }
}
