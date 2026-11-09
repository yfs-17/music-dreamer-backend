package com.music.upload.vo;

import com.music.upload.entity.FileRecord;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 对外返回的文件记录，字段与前端 types/upload.ts 的 FileRecord 对齐。
 * 不返回 objectKey —— 那是存储层内部细节。
 */
@Data
public class FileRecordVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String fileName;
    private String fileUrl;
    private Integer fileType;
    private Long fileSize;
    private Long uploaderId;
    private LocalDateTime createTime;

    public static FileRecordVO from(FileRecord record) {
        if (record == null) {
            return null;
        }
        FileRecordVO vo = new FileRecordVO();
        vo.setId(record.getId());
        vo.setFileName(record.getFileName());
        vo.setFileUrl(record.getFileUrl());
        vo.setFileType(record.getFileType());
        vo.setFileSize(record.getFileSize());
        vo.setUploaderId(record.getUploaderId());
        vo.setCreateTime(record.getCreateTime());
        return vo;
    }
}
