package com.digitalsociety.society.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
public class CacheConfig {
    // Caching enabled via @EnableCaching; managed by RedisCacheManager bean in RedisConfig
}