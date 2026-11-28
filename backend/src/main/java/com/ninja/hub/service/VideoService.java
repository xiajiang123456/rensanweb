package com.ninja.hub.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ninja.hub.dto.PageResult;
import com.ninja.hub.entity.Video;
import com.ninja.hub.mapper.VideoMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class VideoService {

    private final VideoMapper videoMapper;
    private final CacheService cacheService;

    public VideoService(VideoMapper videoMapper, CacheService cacheService) {
        this.videoMapper = videoMapper;
        this.cacheService = cacheService;
    }

    /** 前台检索：关键词 + 分类 + 难度 + 关卡/Boss，分页 */
    public PageResult<Video> page(String keyword, Long categoryId, String difficulty,
                                  String bossName, int pageNum, int pageSize) {
        Page<Video> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Video> qw = Wrappers.lambdaQuery();
        qw.eq(Video::getStatus, 1);
        if (keyword != null && !keyword.isBlank()) {
            String kw = keyword.trim();
            qw.and(w -> w.like(Video::getTitle, kw)
                    .or().like(Video::getDescription, kw)
                    .or().like(Video::getBossName, kw)
                    .or().like(Video::getTags, kw));
        }
        qw.eq(categoryId != null, Video::getCategoryId, categoryId);
        qw.eq(difficulty != null && !difficulty.isBlank(), Video::getDifficulty, difficulty);
        qw.like(bossName != null && !bossName.isBlank(), Video::getBossName, bossName);
        qw.orderByDesc(Video::getViewCount).orderByDesc(Video::getId);
        IPage<Video> result = videoMapper.selectPage(page, qw);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    /** 后台列表：包含下架视频，同样支持筛选 */
    public PageResult<Video> adminPage(String keyword, Long categoryId, int pageNum, int pageSize) {
        Page<Video> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Video> qw = Wrappers.lambdaQuery();
        if (keyword != null && !keyword.isBlank()) {
            String kw = keyword.trim();
            qw.and(w -> w.like(Video::getTitle, kw).or().like(Video::getBossName, kw));
        }
        qw.eq(categoryId != null, Video::getCategoryId, categoryId);
        qw.orderByDesc(Video::getId);
        IPage<Video> result = videoMapper.selectPage(page, qw);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    public Video getById(Long id) {
        return videoMapper.selectById(id);
    }

    /** 热门视频走 Redis 缓存 */
    public List<Video> hot() {
        return cacheService.getHotVideos(() -> {
            LambdaQueryWrapper<Video> qw = Wrappers.lambdaQuery();
            qw.eq(Video::getStatus, 1).orderByDesc(Video::getViewCount).last("LIMIT 6");
            return videoMapper.selectList(qw);
        });
    }

    public void increaseView(Long id) {
        videoMapper.update(null, new UpdateWrapper<Video>()
                .eq("id", id)
                .setSql("view_count = view_count + 1"));
        cacheService.clearVideoCache();
    }

    public void increaseLike(Long id) {
        videoMapper.update(null, new UpdateWrapper<Video>()
                .eq("id", id)
                .setSql("like_count = like_count + 1"));
        cacheService.clearVideoCache();
    }

    public Video save(Video video) {
        video.setId(null);
        if (video.getViewCount() == null) video.setViewCount(0L);
        if (video.getLikeCount() == null) video.setLikeCount(0L);
        if (video.getStatus() == null) video.setStatus(1);
        if (video.getDifficulty() == null || video.getDifficulty().isBlank()) video.setDifficulty("入门");
        video.setCreateTime(LocalDateTime.now());
        video.setUpdateTime(LocalDateTime.now());
        videoMapper.insert(video);
        cacheService.clearVideoCache();
        return video;
    }

    public void update(Video video) {
        video.setUpdateTime(LocalDateTime.now());
        videoMapper.updateById(video);
        cacheService.clearVideoCache();
    }

    public void delete(Long id) {
        videoMapper.deleteById(id);
        cacheService.clearVideoCache();
    }

    public long countAll() {
        return videoMapper.selectCount(null);
    }
}
