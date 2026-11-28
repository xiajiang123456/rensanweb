package com.ninja.hub.controller;

import com.ninja.hub.dto.ApiResponse;
import com.ninja.hub.dto.PageResult;
import com.ninja.hub.entity.Category;
import com.ninja.hub.entity.User;
import com.ninja.hub.entity.Video;
import com.ninja.hub.service.CategoryService;
import com.ninja.hub.service.UserService;
import com.ninja.hub.service.VideoService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final VideoService videoService;
    private final CategoryService categoryService;
    private final UserService userService;

    public AdminController(VideoService videoService, CategoryService categoryService, UserService userService) {
        this.videoService = videoService;
        this.categoryService = categoryService;
        this.userService = userService;
    }

    // ---------- 视频管理 ----------
    @GetMapping("/videos")
    public ApiResponse<PageResult<Video>> videos(@RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) Long categoryId,
                                                 @RequestParam(defaultValue = "1") int pageNum,
                                                 @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.ok(videoService.adminPage(keyword, categoryId, pageNum, pageSize));
    }

    @PostMapping("/videos")
    public ApiResponse<Video> addVideo(@RequestBody Video video) {
        return ApiResponse.ok(videoService.save(video));
    }

    @PutMapping("/videos/{id}")
    public ApiResponse<Void> updateVideo(@PathVariable Long id, @RequestBody Video video) {
        video.setId(id);
        videoService.update(video);
        return ApiResponse.ok();
    }

    @DeleteMapping("/videos/{id}")
    public ApiResponse<Void> deleteVideo(@PathVariable Long id) {
        videoService.delete(id);
        return ApiResponse.ok();
    }

    // ---------- 分类管理 ----------
    @GetMapping("/categories")
    public ApiResponse<List<Category>> categories() {
        return ApiResponse.ok(categoryService.list());
    }

    @PostMapping("/categories")
    public ApiResponse<Category> addCategory(@RequestBody Category category) {
        return ApiResponse.ok(categoryService.save(category));
    }

    @PutMapping("/categories/{id}")
    public ApiResponse<Void> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryService.update(category);
        return ApiResponse.ok();
    }

    @DeleteMapping("/categories/{id}")
    public ApiResponse<Void> deleteCategory(@PathVariable Long id) {
        categoryService.delete(id);
        return ApiResponse.ok();
    }

    // ---------- 用户管理 ----------
    @GetMapping("/users")
    public ApiResponse<List<User>> users() {
        return ApiResponse.ok(userService.list());
    }

    @DeleteMapping("/users/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return ApiResponse.ok();
    }

    // ---------- 概览统计 ----------
    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats() {
        Map<String, Object> data = new HashMap<>();
        data.put("videoCount", videoService.countAll());
        data.put("categoryCount", categoryService.list().size());
        data.put("userCount", userService.list().size());
        return ApiResponse.ok(data);
    }
}
