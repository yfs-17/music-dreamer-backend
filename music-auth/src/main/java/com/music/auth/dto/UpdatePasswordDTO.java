package com.music.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 修改密码。确认密码只在表单层校验，不发给后端 —— 与 RegisterDTO 保持一致。
 */
@Data
public class UpdatePasswordDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "请输入原密码")
    private String oldPassword;

    /** 长度规则与注册保持一致，否则会出现「注册时能设、改的时候设不了」的怪事 */
    @NotBlank(message = "请输入新密码")
    @Size(min = 6, max = 32, message = "密码长度为 6-32 位")
    private String newPassword;
}
