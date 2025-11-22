package com.hackerrank.sample.config;

import com.github.benmanes.caffeine.cache.Caffeine;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

 //Configuración de caché con Spring Boot
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        SimpleCacheManager cacheManager = new SimpleCacheManager();

        List<CaffeineCache> caches = Arrays.asList(
                // Caché para items individuales
                buildCache("items", 10000, 5),

                // Caché para listas de items
                buildCache("itemsList", 1000, 2),

                // Caché para Users
                buildCache("Users", 500, 30),

                // Caché para Reviews
                buildCache("Reviews", 500, 30)

        );
        cacheManager.setCaches(caches);
        return cacheManager;
    }

    private CaffeineCache buildCache(String name, int maxSize, int expireMinutes) {
        return new CaffeineCache(name, Caffeine.newBuilder()
                .maximumSize(maxSize)
                .expireAfterWrite(expireMinutes, TimeUnit.MINUTES)
                .recordStats()
                .build());
    }

//    //  Para caches asíncronos (CompletableFuture)
//    private CaffeineCache buildAsyncCache(String name, int maxSize, int expireMinutes) {
//        return new CaffeineCache(name, Caffeine.newBuilder()
//                .maximumSize(maxSize)
//                .expireAfterWrite(expireMinutes, TimeUnit.MINUTES)
//                .recordStats()
//                .buildAsync());  // ← buildAsync() en lugar de build()
//    }
}

//@Configuration
//@EnableCaching
//public class CacheConfig {
//
//    @Bean
//    public CacheManager cacheManager() {
//        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
//
//        // ✅ IMPORTANTE: Habilitar modo asíncrono para CompletableFuture
//        cacheManager.setAsyncCacheMode(true);
//
//        // Registrar los nombres de los caches
//        cacheManager.setCacheNames(Arrays.asList("items", "itemsList", "Users", "Reviews"));
//
//        // Configuración por defecto para todos los caches //Se debería armar una para cada tipo de cache. Se modifico para soportar TimeOut
//        cacheManager.setCaffeine(Caffeine.newBuilder()
//                .maximumSize(10000)
//                .expireAfterWrite(5, TimeUnit.MINUTES)
//                .recordStats());
//
//        return cacheManager;
//    }
//}
