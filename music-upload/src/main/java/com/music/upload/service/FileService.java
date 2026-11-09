package com.music.upload.service;

import com.music.upload.vo.FileRecordVO;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    /** 校验并上传文件，成功后写入 t_file */
    FileRecordVO upload(Long uploaderId, MultipartFile file, int fileTypeCode);

    /** 删除自己的文件：先删存储对象，再删数据库记录 */
    void delete(Long uploaderId, Long id);
}
