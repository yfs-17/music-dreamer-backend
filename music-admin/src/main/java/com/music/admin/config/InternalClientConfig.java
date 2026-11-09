package com.music.admin.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * 服务间调用用的 RestClient。
 * @LoadBalanced 让 RestClient 把 http://music-auth/... 解析成 Nacos 中的实例地址。
 */
@Configuration
public class InternalClientConfig {

    public static final String INTERNAL_REST_CLIENT = "internalRestClientBuilder";

    @Bean(INTERNAL_REST_CLIENT)
    @LoadBalanced
    public RestClient.Builder internalRestClientBuilder() {
        return RestClient.builder();
    }
}
