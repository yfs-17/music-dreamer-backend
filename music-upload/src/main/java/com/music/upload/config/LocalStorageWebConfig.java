package com.music.upload.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * local 存储模式下，把上传目录映射成静态资源。
 * 网关 StripPrefix=1 后路径是 /upload/files/**，前端拿到的 URL 是 /api/upload/files/**。
 */
@Configuration
@ConditionalOnProperty(name = "music.upload.storage-type", havingValue = "local")
public class LocalStorageWebConfig implements WebMvcConfigurer {

    private final UploadProperties properties;

    public LocalStorageWebConfig(UploadProperties properties) {
        this.properties = properties;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path root = Paths.get(properties.getLocalDir()).toAbsolutePath().normalize();
        String location = root.toUri().toString();
        if (!location.endsWith("/")) {
            location += "/";
        }
        registry.addResourceHandler("/upload/files/**").addResourceLocations(location);
    }
}
