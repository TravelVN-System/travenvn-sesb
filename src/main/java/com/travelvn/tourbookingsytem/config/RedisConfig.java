package com.travelvn.tourbookingsytem.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;

/**
 * RedisConfig
 *
 * Purpose: Configures Redis caching for the authentication service.
 * Sets the default cache serialization strategy and time-to-live (TTL) for cached entries.
 *
 * Features:
 * - Enables Spring Cache abstraction with Redis as the caching provider.
 * - Configures value serialization using JSON format.
 * - Sets a default expiration time of 10 minutes for all cache entries.
 *
 * Author: - Kieu Duc Thinh
 * Created Date: 2025-08-09
 * Last Modified Date: 2025-08-09
 * Modification:
 */
@Configuration
@EnableCaching
public class RedisConfig {

    /**
     * Configures the Redis cache settings.
     *
     * @author Kieu Duc Thinh
     * @return {RedisCacheConfiguration} a RedisCacheConfiguration instance with:
     *         - GenericJackson2JsonRedisSerializer for serializing/deserializing cache values as JSON
     *         - A default time-to-live (TTL) of 10 minutes for all cached entries
     */
    @Bean
    public RedisCacheConfiguration redisCacheConfiguration() {
        return RedisCacheConfiguration.defaultCacheConfig()
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer())
                )
                .entryTtl(Duration.ofMinutes(10));
    }
}
