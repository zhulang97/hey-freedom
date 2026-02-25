package com.heyfreedom.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.heyfreedom.entity.WishList;
import com.heyfreedom.mapper.WishListMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WishListService {
    
    private final WishListMapper wishListMapper;
    
    public List<WishList> getWishList(Long userId) {
        LambdaQueryWrapper<WishList> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WishList::getUserId, userId)
               .orderByAsc(WishList::getIsCompleted)
               .orderByDesc(WishList::getCreatedAt);
        
        return wishListMapper.selectList(wrapper);
    }
    
    @Transactional
    public WishList addWish(Long userId, String content) {
        WishList wish = new WishList();
        wish.setUserId(userId);
        wish.setContent(content);
        wish.setIsCompleted(0);
        
        wishListMapper.insert(wish);
        return wish;
    }
    
    @Transactional
    public boolean toggleComplete(Long wishId, Long userId) {
        WishList wish = wishListMapper.selectById(wishId);
        if (wish == null || !wish.getUserId().equals(userId)) {
            return false;
        }
        
        wish.setIsCompleted(wish.getIsCompleted() == 1 ? 0 : 1);
        wishListMapper.updateById(wish);
        return true;
    }
    
    @Transactional
    public boolean deleteWish(Long wishId, Long userId) {
        WishList wish = wishListMapper.selectById(wishId);
        if (wish == null || !wish.getUserId().equals(userId)) {
            return false;
        }
        
        wishListMapper.deleteById(wishId);
        return true;
    }
}
