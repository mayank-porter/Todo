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
                val sb = StringBuilder()
                sb.append(target.javaClass.simpleName)
                    .append("_")
                    .append(method.name)

                params.forEach { param ->
                    sb.append("_").append(param)
                }

                return sb.toString()
            }
        }
    }
}
