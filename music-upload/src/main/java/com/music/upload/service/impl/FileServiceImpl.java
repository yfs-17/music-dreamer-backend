package com.music.upload.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import com.music.upload.config.UploadProperties;
import com.music.upload.entity.FileRecord;
import com.music.upload.enums.FileType;
import com.music.upload.mapper.FileRecordMapper;
import com.music.upload.service.FileService;
import com.music.upload.storage.FileStorage;
import com.music.upload.vo.FileRecordVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private static final DateTimeFormatter DATE_PATH = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    private final FileRecordMapper fileRecordMapper;
    private final FileStorage fileStorage;
    private final UploadProperties uploadProperties;

    @Override
    public FileRecordVO upload(Long uploaderId, MultipartFile file, int fileTypeCode) {
        if (file == null || file.isEmpty()) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "请选择要上传的文件");
        }

        FileType type = FileType.of(fileTypeCode);
        String originalName = sanitizeFileName(file.getOriginalFilename());
        String extension = extensionOf(originalName);
        if (!type.getExtensions().contains(extension)) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(),
                    "不支持的文件格式：" + extension);
        }
        if (file.getSize() > type.getMaxSize()) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(),
                    "文件大小不能超过 " + type.maxSizeText());
        }

        String objectKey = buildObjectKey(type, extension);
        String url;
        try (InputStream in = file.getInputStream()) {
            url = fileStorage.upload(in, objectKey, type.contentType(extension));
        } catch (IOException e) {
            log.error("读取上传文件失败: {}", originalName, e);
            throw new BizException("读取上传文件失败，请重试");
        }

        FileRecord record = new FileRecord();
        record.setFileName(originalName);
        record.setFileUrl(url);
        record.setObjectKey(objectKey);
        record.setFileType(type.getCode());
        record.setFileSize(file.getSize());
        record.setUploaderId(uploaderId);
        fileRecordMapper.insert(record);

        // create_time 由数据库默认值填充，重新查一次再返回
        return FileRecordVO.from(fileRecordMapper.selectById(record.getId()));
    }

    @Override
    public void delete(Long uploaderId, Long id) {
        FileRecord record = fileRecordMapper.selectById(id);
        if (record == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "文件不存在");
        }
        if (!uploaderId.equals(record.getUploaderId())) {
            throw new BizException(ResultCode.FORBIDDEN.getCode(), "只能删除自己上传的文件");
        }

        fileStorage.delete(record.getObjectKey());
        fileRecordMapper.deleteById(id);
    }

    /**
     * objectKey 全部由服务端生成，客户端文件名只用于展示，
     * 因此不会出现路径穿越；这里仍剥掉目录部分并限长。
     */
    private String sanitizeFileName(String original) {
        String name = StrUtil.nullToEmpty(original).replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        name = name.trim();
        if (name.isEmpty()) {
            name = "file";
        }
        return name.length() > 255 ? name.substring(name.length() - 255) : name;
    }

    private String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            throw new BizException(ResultCode.PARAM_ERROR.getCode(), "文件缺少扩展名");
        }
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private String buildObjectKey(FileType type, String extension) {
        String prefix = StrUtil.removePrefix(StrUtil.nullToEmpty(uploadProperties.getObjectPrefix()), "/");
        if (!prefix.isEmpty() && !prefix.endsWith("/")) {
            prefix += "/";
        }
        return prefix + type.getDir() + "/" + LocalDate.now().format(DATE_PATH)
                + "/" + IdUtil.fastSimpleUUID() + "." + extension;
    }
}
