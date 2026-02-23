package org.example.todoapp.config

import org.springframework.cache.annotation.EnableCaching
import org.springframework.cache.interceptor.KeyGenerator
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.lang.reflect.Method

@Configuration
@EnableCaching
class CacheConfig {

    @Bean("customKeyGenerator")
    fun customKeyGenerator(): KeyGenerator {
        return object : KeyGenerator {
            override fun generate(
                target: Any,
                method: Method,
                vararg params: Any?
            ): Any {
                val paramsString = params.joinToString("_", prefix = "_") { it.toString() }
                return "${target.javaClass.simpleName}_${method.name}$paramsString"
            }
        }
    }
}
