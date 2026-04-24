package com.sanjay.assignment.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {

        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);

        // Key as plain string
        template.setKeySerializer(new org.springframework.data.redis.serializer.StringRedisSerializer());

        // Value as plain string
        template.setValueSerializer(new org.springframework.data.redis.serializer.StringRedisSerializer());

        // Hash key/value
        template.setHashKeySerializer(new org.springframework.data.redis.serializer.StringRedisSerializer());
        template.setHashValueSerializer(new org.springframework.data.redis.serializer.StringRedisSerializer());

        template.afterPropertiesSet();

        return template;
    }
}
