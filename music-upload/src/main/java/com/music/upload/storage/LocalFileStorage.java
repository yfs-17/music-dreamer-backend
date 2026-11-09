package com.music.upload.storage;

import cn.hutool.core.util.StrUtil;
import com.music.common.exception.BizException;
import com.music.upload.config.UploadProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * 本地目录存储，用于没有外网或未配置 OSS 密钥时开发调试。
 * 文件通过 LocalStorageWebConfig 映射到 /upload/files/** 对外提供。
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "music.upload.storage-type", havingValue = "local")
public class LocalFileStorage implements FileStorage {

    private final UploadProperties properties;
    private final Path root;

    public LocalFileStorage(UploadProperties properties) throws IOException {
        this.properties = properties;
        this.root = Paths.get(properties.getLocalDir()).toAbsolutePath().normalize();
        Files.createDirectories(root);
        log.info("本地存储已启用: dir={}", root);
    }

    @Override
    public String upload(InputStream in, String objectKey, String contentType) {
        Path target = resolve(objectKey);
        try {
            Files.createDirectories(target.getParent());
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("写入本地文件失败: {}", target, e);
            throw new BizException("文件保存失败，请稍后重试");
        }
        return StrUtil.removeSuffix(properties.getPublicBaseUrl(), "/") + "/" + objectKey;
    }

    @Override
    public void delete(String objectKey) {
        if (StrUtil.isBlank(objectKey)) {
            return;
        }
        try {
            Files.deleteIfExists(resolve(objectKey));
        } catch (IOException e) {
            log.warn("删除本地文件失败: objectKey={}, error={}", objectKey, e.getMessage());
        }
    }

    /** objectKey 由服务端生成，这里仍做一次越界检查，防止将来有人从外部传入 */
    private Path resolve(String objectKey) {
        Path target = root.resolve(objectKey).normalize();
        if (!target.startsWith(root)) {
            throw new BizException("非法的文件路径");
        }
        return target;
    }
}
