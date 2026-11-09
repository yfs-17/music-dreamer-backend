package com.music.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class NoticeSaveDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "公告标题不能为空")
    @Size(max = 150, message = "标题最长 150 个字符")
    private String title;

    @NotBlank(message = "公告内容不能为空")
    @Size(max = 10000, message = "内容最长 10000 个字符")
    private String content;

    /** 1 发布 0 草稿，不传默认发布 */
    @Min(value = 0, message = "状态取值不正确")
    @Max(value = 1, message = "状态取值不正确")
    private Integer status;
}
