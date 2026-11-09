package com.music.admin.client;

import com.music.admin.config.InternalClientConfig;
import com.music.common.config.MusicInternalProperties;
import com.music.common.constants.CommonConstants;
import com.music.common.core.R;
import com.music.common.core.ResultCode;
import com.music.common.exception.BizException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Map;

/**
 * 服务间调用封装：自动带内部密钥、按服务名负载均衡、统一解包 R。
 *
 * <p>调用路径都以 /internal 开头，由各服务的 InternalApiFilter 校验共享密钥。
 */
@Component
public class InternalClient {

    private final RestClient restClient;
    private final MusicInternalProperties internalProperties;

    public InternalClient(
            @Qualifier(InternalClientConfig.INTERNAL_REST_CLIENT) RestClient.Builder builder,
            MusicInternalProperties internalProperties) {
        this.restClient = builder.build();
        this.internalProperties = internalProperties;
    }

    public <T> T get(String service, String path, Map<String, ?> query,
                     ParameterizedTypeReference<R<T>> type) {
        return exchange(HttpMethod.GET, service, path, query, null, type);
    }

    public <T> T put(String service, String path, Map<String, ?> query, Object body,
                     ParameterizedTypeReference<R<T>> type) {
        return exchange(HttpMethod.PUT, service, path, query, body, type);
    }

    public <T> T post(String service, String path, Map<String, ?> query, Object body,
                      ParameterizedTypeReference<R<T>> type) {
        return exchange(HttpMethod.POST, service, path, query, body, type);
    }

    public <T> T exchangeDelete(String service, String path,
                                ParameterizedTypeReference<R<T>> type) {
        return exchange(HttpMethod.DELETE, service, path, Map.of(), null, type);
    }

    private <T> T exchange(HttpMethod method, String service, String path,
                           Map<String, ?> query, Object body,
                           ParameterizedTypeReference<R<T>> type) {
        URI uri = buildUri(service, path, query);
        try {
            RestClient.RequestBodySpec spec = restClient.method(method)
                    .uri(uri)
                    .header(CommonConstants.INTERNAL_TOKEN_HEADER, internalProperties.getToken());
            if (body != null) {
                spec = spec.contentType(MediaType.APPLICATION_JSON).body(body);
            }
            R<T> response = spec.retrieve().body(type);
            return unwrap(response);
        } catch (RestClientException e) {
            throw new BizException(ResultCode.FAIL.getCode(),
                    "下游服务不可用：" + service + "（" + e.getMessage() + "）");
        }
    }

    private URI buildUri(String service, String path, Map<String, ?> query) {
        UriComponentsBuilder builder = UriComponentsBuilder.newInstance()
                .scheme("http")
                .host(service)
                .path(path);
        if (query != null) {
            query.forEach((key, value) -> {
                if (value != null && !String.valueOf(value).isBlank()) {
                    builder.queryParam(key, value);
                }
            });
        }
        return builder.encode().build().toUri();
    }

    private <T> T unwrap(R<T> response) {
        if (response == null) {
            throw new BizException(ResultCode.FAIL.getCode(), "下游服务无响应");
        }
        if (response.getCode() != ResultCode.SUCCESS.getCode()) {
            throw new BizException(response.getCode(), response.getMsg());
        }
        return response.getData();
    }
}
