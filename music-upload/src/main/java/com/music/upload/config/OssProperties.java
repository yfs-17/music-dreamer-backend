package com.music.upload.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "aliyun.oss")
public class OssProperties {

    /** 例：oss-cn-hangzhou.aliyuncs.com，可带或不带 http(s):// 前缀 */
    private String endpoint;

    private String accessKeyId;

    private String accessKeySecret;

    private String bucketName;

    /** 可选：CDN 或自定义域名，配置后优先用它拼接访问 URL */
    private String publicBaseUrl;
}
