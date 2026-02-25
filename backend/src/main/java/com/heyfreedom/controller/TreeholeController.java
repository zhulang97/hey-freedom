package com.heyfreedom.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.heyfreedom.dto.PostRequest;
import com.heyfreedom.entity.TreeholeComment;
import com.heyfreedom.entity.TreeholePost;
import com.heyfreedom.service.TreeholeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/treehole")
@RequiredArgsConstructor
public class TreeholeController {
    
    private final TreeholeService treeholeService;
    
    @GetMapping("/public")
    public Map<String, Object> getPublicPosts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        IPage<TreeholePost> posts = treeholeService.getPublicPosts(page, size);
        
        Map<String, Object> result = new HashMap<>();
        result.put("records", posts.getRecords());
        result.put("total", posts.getTotal());
        result.put("pages", posts.getPages());
        
        return result;
    }
    
    @GetMapping("/mine")
    public List<TreeholePost> getMyPosts(@RequestParam Long userId) {
        return treeholeService.getMyPosts(userId);
    }
    
    @PostMapping("/publish")
    public Map<String, Object> publish(@RequestParam Long userId, @RequestBody PostRequest request) {
        TreeholePost post = treeholeService.publish(userId, request);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", post.getId());
        result.put("auditStatus", post.getAuditStatus());
        
        return result;
    }
    
    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id, @RequestParam Long userId) {
        boolean success = treeholeService.deletePost(id, userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        
        return result;
    }
    
    @PostMapping("/{id}/like")
    public Map<String, Object> like(@PathVariable Long id, @RequestParam Long userId) {
        boolean success = treeholeService.like(id, userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        
        return result;
    }
    
    @PostMapping("/{id}/comment")
    public Map<String, Object> comment(
            @PathVariable Long id,
            @RequestParam Long userId,
            @RequestBody Map<String, String> request) {
        TreeholeComment comment = treeholeService.comment(id, userId, request.get("content"));
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", comment.getId());
        result.put("nickname", comment.getNickname());
        result.put("content", comment.getContent());
        
        return result;
    }
    
    @GetMapping("/{id}/comments")
    public List<TreeholeComment> getComments(@PathVariable Long id) {
        return treeholeService.getComments(id);
    }
}
