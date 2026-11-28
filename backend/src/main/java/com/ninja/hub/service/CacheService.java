package com.ninja.hub.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ninja.hub.entity.Category;
import com.ninja.hub.entity.Video;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

/**
 * Redis 缓存封装。Redis 不可用时自动降级为直接查库，保证 Demo 仍能运行。
 */
@Service
public class CacheService {

    private static final Logger log = LoggerFactory.getLogger(CacheService.class);
    private static final String CATEGORY_KEY = "hub:categories";
    private static final String HOT_VIDEO_KEY = "hub:videos:hot";
    private static final String BLACKLIST_PREFIX = "hub:blacklist:";

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;

    public CacheService(StringRedisTemplate redis, ObjectMapper mapper) {
        this.redis = redis;
        this.mapper = mapper;
    }

    public List<Category> getCategories(Supplier<List<Category>> loader) {
        try {
            String json = redis.opsForValue().get(CATEGORY_KEY);
            if (json != null) {
                return mapper.readValue(json, new TypeReference<List<Category>>() {});
            }
        } catch (Exception e) {
            log.warn("读取分类缓存失败，降级查库: {}", e.getMessage());
        }
        List<Category> list = loader.get();
        try {
            redis.opsForValue().set(CATEGORY_KEY, mapper.writeValueAsString(list), Duration.ofMinutes(30));
        } catch (Exception e) {
            log.warn("写入分类缓存失败: {}", e.getMessage());
        }
        return list;
    }

    public List<Video> getHotVideos(Supplier<List<Video>> loader) {
        try {
            String json = redis.opsForValue().get(HOT_VIDEO_KEY);
            if (json != null) {
                return mapper.readValue(json, new TypeReference<List<Video>>() {});
            }
        } catch (Exception e) {
            log.warn("读取热门视频缓存失败，降级查库: {}", e.getMessage());
        }
        List<Video> list = loader.get();
        try {
            redis.opsForValue().set(HOT_VIDEO_KEY, mapper.writeValueAsString(list), Duration.ofMinutes(10));
        } catch (Exception e) {
            log.warn("写入热门视频缓存失败: {}", e.getMessage());
        }
        return list;
    }

    public void clearVideoCache() {
        try {
            redis.delete(HOT_VIDEO_KEY);
        } catch (Exception e) {
            log.warn("清理热门视频缓存失败: {}", e.getMessage());
        }
    }

    public void clearCategoryCache() {
        try {
            redis.delete(CATEGORY_KEY);
        } catch (Exception e) {
            log.warn("清理分类缓存失败: {}", e.getMessage());
        }
    }

    public void blacklistToken(String token, long seconds) {
        if (token == null || seconds <= 0) {
            return;
        }
        try {
            redis.opsForValue().set(BLACKLIST_PREFIX + token, "1", Duration.ofSeconds(seconds));
        } catch (Exception e) {
            log.warn("写入退出登录黑名单失败: {}", e.getMessage());
        }
    }

    public boolean isTokenBlacklisted(String token) {
        try {
            return Boolean.TRUE.equals(redis.hasKey(BLACKLIST_PREFIX + token));
        } catch (Exception e) {
            return false;
        }
    }
}
