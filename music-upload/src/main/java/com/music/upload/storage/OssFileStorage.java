package com.music.upload.storage;

import cn.hutool.core.util.StrUtil;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import com.music.upload.config.OssProperties;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.InputStream;

/**
 * 阿里云 OSS 存储。bucket 需开启公共读，否则这里返回的 URL 无法直接访问。
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "music.upload.storage-type", havingValue = "oss", matchIfMissing = true)
public class OssFileStorage implements FileStorage {

    private final OssProperties properties;
    private final OSS client;

    public OssFileStorage(OssProperties properties) {
        this.properties = properties;
        if (StrUtil.isBlank(properties.getAccessKeyId()) || StrUtil.isBlank(properties.getAccessKeySecret())) {
            throw new IllegalStateException(
                    "OSS 密钥未配置：请设置 OSS_ACCESS_KEY_ID / OSS_ACCESS_KEY_SECRET，"
                            + "或使用 UPLOAD_STORAGE=local 走本地存储");
        }
        if (StrUtil.isBlank(properties.getBucketName())) {
            throw new IllegalStateException("OSS bucket 未配置：请设置 OSS_BUCKET_NAME");
        }
        this.client = new OSSClientBuilder().build(
                properties.getEndpoint(),
                properties.getAccessKeyId(),
                properties.getAccessKeySecret());
        log.info("OSS 存储已启用: endpoint={}, bucket={}",
                properties.getEndpoint(), properties.getBucketName());
    }

    @Override
    public String upload(InputStream in, String objectKey, String contentType) {
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType(contentType);
        client.putObject(properties.getBucketName(), objectKey, in, metadata);
        return publicUrl(objectKey);
    }

    @Override
    public void delete(String objectKey) {
        if (StrUtil.isBlank(objectKey)) {
            return;
        }
        try {
            client.deleteObject(properties.getBucketName(), objectKey);
        } catch (Exception e) {
            // 删除失败不应阻塞业务：记录一条数据库记录已经删了，对象留给后续清理
            log.warn("删除 OSS 对象失败: objectKey={}, error={}", objectKey, e.getMessage());
        }
    }

    private String publicUrl(String objectKey) {
        if (StrUtil.isNotBlank(properties.getPublicBaseUrl())) {
            return StrUtil.removeSuffix(properties.getPublicBaseUrl(), "/") + "/" + objectKey;
        }
        String endpoint = properties.getEndpoint()
                .replaceFirst("^https?://", "")
                .replaceAll("/+$", "");
        return "https://" + properties.getBucketName() + "." + endpoint + "/" + objectKey;
    }

    @PreDestroy
    public void shutdown() {
        if (client != null) {
            client.shutdown();
        }
    }
}
