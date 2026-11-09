package com.music.common.config;

import com.music.common.constants.CommonConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 保护 /internal/** 接口。
 *
 * <p>网关只路由 /api/**，所以 /internal/** 本来就不会被外部经网关访问；
 * 这层校验防的是直接访问服务端口。密钥由 admin 服务在服务间调用时携带。
 */
public class InternalApiFilter extends OncePerRequestFilter {

    private static final String INTERNAL_PREFIX = "/internal/";

    private final String expectedToken;

    public InternalApiFilter(String expectedToken) {
        this.expectedToken = expectedToken;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.startsWith(INTERNAL_PREFIX)
                && !expectedToken.equals(request.getHeader(CommonConstants.INTERNAL_TOKEN_HEADER))) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(
                    "{\"code\":403,\"msg\":\"内部接口禁止直接访问\",\"data\":null}");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
