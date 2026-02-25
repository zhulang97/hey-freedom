package com.heyfreedom.controller;

import com.heyfreedom.entity.WishList;
import com.heyfreedom.service.WishListService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wish")
@RequiredArgsConstructor
public class WishListController {
    
    private final WishListService wishListService;
    
    @GetMapping("/list")
    public List<WishList> getList(@RequestParam Long userId) {
        return wishListService.getWishList(userId);
    }
    
    @PostMapping("/add")
    public Map<String, Object> add(@RequestParam Long userId, @RequestBody Map<String, String> request) {
        String content = request.get("content");
        WishList wish = wishListService.addWish(userId, content);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", wish.getId());
        result.put("content", wish.getContent());
        result.put("isCompleted", wish.getIsCompleted());
        
        return result;
    }
    
    @PutMapping("/toggle")
    public Map<String, Object> toggle(@RequestParam Long wishId, @RequestParam Long userId) {
        boolean success = wishListService.toggleComplete(wishId, userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        
        return result;
    }
    
    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id, @RequestParam Long userId) {
        boolean success = wishListService.deleteWish(id, userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        
        return result;
    }
}
