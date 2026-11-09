package com.music.common.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码加密器。spring-security-crypto 是 music-common 的非 optional 依赖，
 * 各业务模块无需在自己的 pom 里重复声明就能拿到这个 Bean。
 */
@AutoConfiguration
public class CommonSecurityAutoConfiguration {

    /** BCrypt 自带随机盐，同一明文每次加密结果都不同，因此只能用 matches() 校验，不能比字符串 */
    @Bean
    @ConditionalOnMissingBean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
