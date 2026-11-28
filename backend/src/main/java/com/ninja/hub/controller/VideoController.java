package com.ninja.hub.controller;

import com.ninja.hub.dto.ApiResponse;
import com.ninja.hub.dto.PageResult;
import com.ninja.hub.entity.Video;
import com.ninja.hub.service.VideoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    private final VideoService videoService;

    public VideoController(VideoService videoService) {
        this.videoService = videoService;
    }

    @GetMapping
    public ApiResponse<PageResult<Video>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String bossName,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "12") int pageSize) {
        return ApiResponse.ok(videoService.page(keyword, categoryId, difficulty, bossName, pageNum, pageSize));
    }

    @GetMapping("/hot")
    public ApiResponse<List<Video>> hot() {
        return ApiResponse.ok(videoService.hot());
    }

    @GetMapping("/{id}")
    public ApiResponse<Video> detail(@PathVariable Long id) {
        Video video = videoService.getById(id);
        if (video == null || !Integer.valueOf(1).equals(video.getStatus())) {
            return ApiResponse.fail("视频不存在或已下架");
        }
        videoService.increaseView(id);
        return ApiResponse.ok(video);
    }

    @PostMapping("/{id}/like")
    public ApiResponse<Void> like(@PathVariable Long id) {
        if (videoService.getById(id) == null) {
            return ApiResponse.fail("视频不存在");
        }
        videoService.increaseLike(id);
        return ApiResponse.ok();
    }
}
