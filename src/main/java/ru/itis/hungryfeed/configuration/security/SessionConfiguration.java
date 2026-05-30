package ru.itis.hungryfeed.configuration.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.session.config.SessionRepositoryCustomizer;
import org.springframework.session.data.redis.RedisSessionRepository;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

import java.time.Duration;

@Configuration
@EnableRedisHttpSession(redisNamespace = "${spring.session.redis.namespace}")
public class SessionConfiguration {

    @Bean
    public SessionRepositoryCustomizer<RedisSessionRepository> redisSessionCustomizer(
            @Value("${spring.session.timeout}") Duration timeout) {

        return repository -> repository.setDefaultMaxInactiveInterval(timeout);
    }
}
