package org.example.todoapp.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.cache.CacheManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.cache.RedisCacheConfiguration
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer
import org.springframework.data.redis.serializer.RedisSerializationContext
import org.springframework.data.redis.serializer.StringRedisSerializer
import java.time.Duration

@Configuration
@ConditionalOnProperty(name = ["spring.cache.type"], havingValue = "redis", matchIfMissing = false)
class RedisConfig(
    private val objectMapper: ObjectMapper  // Inject our custom ObjectMapper from JacksonConfig
) {

    @Bean
    fun cacheManager(connectionFactory: RedisConnectionFactory): CacheManager {

        // Create a type validator that allows all classes for serialization
        val typeValidator = BasicPolymorphicTypeValidator.builder()
            .allowIfBaseType(Any::class.java)
            .build()

        // Create ObjectMapper copy with type validation for Redis
        val redisObjectMapper = objectMapper.copy()
            .activateDefaultTyping(typeValidator, ObjectMapper.DefaultTyping.NON_FINAL)

        // Use GenericJackson2JsonRedisSerializer with type information
        val jsonSerializer = GenericJackson2JsonRedisSerializer(redisObjectMapper)

        // Default cache configuration (10 minutes TTL)
        val defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofMinutes(10))
            .serializeKeysWith(
                RedisSerializationContext.SerializationPair.fromSerializer(StringRedisSerializer())
            )
            .serializeValuesWith(
                RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer)
            )
            .disableCachingNullValues()


        // Single cache region for all user todos
        val userTodosConfig = defaultConfig.entryTtl(Duration.ofMinutes(5))

        return RedisCacheManager.builder(connectionFactory)
            .cacheDefaults(defaultConfig)
            .withCacheConfiguration("userTodos", userTodosConfig)
            .build()
    }
}
