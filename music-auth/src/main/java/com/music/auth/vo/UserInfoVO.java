package com.music.auth.vo;

import com.music.auth.entity.User;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 对外返回的用户信息。刻意不含 password、isDeleted 等内部字段，
 * 避免以后有人图省事直接把 User 实体丢给前端。
 */
@Data
public class UserInfoVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String nickname;
    private String avatarUrl;
    private String email;
    private String phone;
    private Integer gender;
    /** 生日，序列化为 yyyy-MM-dd；没设置时为 null */
    private LocalDate birthday;
    private Integer role;
    private String signature;

    public static UserInfoVO from(User user) {
        if (user == null) {
            return null;
        }
        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setGender(user.getGender());
        vo.setBirthday(user.getBirthday());
        vo.setRole(user.getRole());
        vo.setSignature(user.getSignature());
        return vo;
    }
}
