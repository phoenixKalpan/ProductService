package org.phoenix13.productservice25.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.phoenix13.productservice25.dto.ProductResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.LoggingCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;

@Configuration
@EnableCaching
public class CacheConfig implements CachingConfigurer {

    public static final String PRODUCTS = "products";

    // Products are stored as JSON with a TTL, so stale entries expire even if an eviction is missed.
    @Bean
    public RedisCacheManagerBuilderCustomizer productCacheCustomizer(ObjectMapper objectMapper,
                                                                     @Value("${product.cache.ttl-minutes:10}") long ttlMinutes) {
        Jackson2JsonRedisSerializer<ProductResponseDTO> serializer =
                new Jackson2JsonRedisSerializer<>(objectMapper, ProductResponseDTO.class);
        RedisCacheConfiguration productsConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(ttlMinutes))
                .disableCachingNullValues()
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer));
        return builder -> builder.withCacheConfiguration(PRODUCTS, productsConfig);
    }

    // If Redis is unavailable, log and fall through to the database instead of failing the request.
    @Override
    public CacheErrorHandler errorHandler() {
        return new LoggingCacheErrorHandler();
    }
}
