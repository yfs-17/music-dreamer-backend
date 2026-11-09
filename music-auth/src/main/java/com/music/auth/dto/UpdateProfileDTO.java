package com.music.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 个人资料局部更新。
 * 三个字段状态必须区分清楚：null = 本次不改这个字段，空串 = 把字段清空，非空值 = 改成它。
 * 所以校验注解一律不能用 @NotBlank —— 那会把「不改」也一并拒掉。
 */
@Data
public class UpdateProfileDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 昵称不允许清空，空串留到 service 里报错（@NotBlank 在这里不适用，见类注释） */
    @Size(max = 50, message = "昵称最长 50 个字符")
    private String nickname;

    /** 传空串表示清空头像 */
    @Size(max = 255, message = "头像地址最长 255 个字符")
    private String avatarUrl;

    /** 邮箱，传空串表示清空；不允许与其他账号重复 */
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱最长 100 个字符")
    private String email;

    /** 手机号，传空串表示清空；不允许与其他账号重复 */
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 性别：0未知 1男 2女。0 是合法值，判「未传」只能用 null，不能拿 0 当哨兵 */
    @Min(value = 0, message = "性别取值不正确")
    @Max(value = 2, message = "性别取值不正确")
    private Integer gender;

    /** 格式 yyyy-MM-dd，传空串表示清空生日 */
    @Pattern(regexp = "^$|^\\d{4}-\\d{2}-\\d{2}$", message = "生日格式为 yyyy-MM-dd")
    private String birthday;

    /** 传空串表示清空签名 */
    @Size(max = 255, message = "个性签名最长 255 个字符")
    private String signature;
}
