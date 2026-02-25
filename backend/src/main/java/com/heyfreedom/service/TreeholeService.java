package com.heyfreedom.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.heyfreedom.dto.PostRequest;
import com.heyfreedom.entity.TreeholeComment;
import com.heyfreedom.entity.TreeholeLike;
import com.heyfreedom.entity.TreeholePost;
import com.heyfreedom.entity.User;
import com.heyfreedom.mapper.TreeholeCommentMapper;
import com.heyfreedom.mapper.TreeholeLikeMapper;
import com.heyfreedom.mapper.TreeholePostMapper;
import com.heyfreedom.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TreeholeService {
    
    private final TreeholePostMapper postMapper;
    private final TreeholeLikeMapper likeMapper;
    private final TreeholeCommentMapper commentMapper;
    private final UserMapper userMapper;
    private final ContentAuditService auditService;
    
    public IPage<TreeholePost> getPublicPosts(int page, int size) {
        Page<TreeholePost> p = new Page<>(page, size);
        LambdaQueryWrapper<TreeholePost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TreeholePost::getIsPublic, 1)
               .eq(TreeholePost::getAuditStatus, 1)
               .orderByDesc(TreeholePost::getCreatedAt);
        
        IPage<TreeholePost> result = postMapper.selectPage(p, wrapper);
        
        result.getRecords().forEach(post -> {
            User user = userMapper.selectById(post.getUserId());
            if (user != null) {
                post.setNickname(user.getNickname());
                post.setAvatarUrl(user.getAvatarUrl());
            }
        });
        
        return result;
    }
    
    public List<TreeholePost> getMyPosts(Long userId) {
        LambdaQueryWrapper<TreeholePost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TreeholePost::getUserId, userId)
               .orderByDesc(TreeholePost::getCreatedAt);
        
        List<TreeholePost> posts = postMapper.selectList(wrapper);
        
        posts.forEach(post -> {
            User user = userMapper.selectById(post.getUserId());
            if (user != null) {
                post.setNickname(user.getNickname());
                post.setAvatarUrl(user.getAvatarUrl());
            }
        });
        
        return posts;
    }
    
    @Transactional
    public TreeholePost publish(Long userId, PostRequest request) {
        var auditResult = auditService.checkText(request.getContent());
        
        TreeholePost post = new TreeholePost();
        post.setUserId(userId);
        post.setContent(request.getContent());
        post.setImages(request.getImages());
        post.setMood(request.getMood());
        post.setIsPublic(request.getIsPublic());
        post.setDaysToRetirement(request.getDaysToRetirement());
        post.setLikesCount(0);
        post.setCommentsCount(0);
        
        if (auditResult.isSuccess()) {
            post.setAuditStatus(1);
        } else {
            post.setAuditStatus(0);
            post.setIsPublic(0);
        }
        
        postMapper.insert(post);
        return post;
    }
    
    public boolean deletePost(Long postId, Long userId) {
        TreeholePost post = postMapper.selectById(postId);
        if (post == null || !post.getUserId().equals(userId)) {
            return false;
        }
        
        postMapper.deleteById(postId);
        return true;
    }
    
    @Transactional
    public boolean like(Long postId, Long userId) {
        LambdaQueryWrapper<TreeholeLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TreeholeLike::getPostId, postId)
               .eq(TreeholeLike::getUserId, userId);
        
        TreeholeLike existing = likeMapper.selectOne(wrapper);
        if (existing != null) {
            return false;
        }
        
        TreeholeLike like = new TreeholeLike();
        like.setPostId(postId);
        like.setUserId(userId);
        likeMapper.insert(like);
        
        TreeholePost post = postMapper.selectById(postId);
        if (post != null) {
            post.setLikesCount((post.getLikesCount() || 0) + 1);
            postMapper.updateById(post);
        }
        
        return true;
    }
    
    public TreeholeComment comment(Long postId, Long userId, String content) {
        TreeholeComment comment = new TreeholeComment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setContent(content);
        commentMapper.insert(comment);
        
        TreeholePost post = postMapper.selectById(postId);
        if (post != null) {
            post.setCommentsCount((post.getCommentsCount() || 0) + 1);
            postMapper.updateById(post);
        }
        
        User user = userMapper.selectById(userId);
        if (user != null) {
            comment.setNickname(user.getNickname());
        }
        
        return comment;
    }
    
    public List<TreeholeComment> getComments(Long postId) {
        LambdaQueryWrapper<TreeholeComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TreeholeComment::getPostId, postId)
               .orderByAsc(TreeholeComment::getCreatedAt);
        
        List<TreeholeComment> comments = commentMapper.selectList(wrapper);
        
        comments.forEach(comment -> {
            User user = userMapper.selectById(comment.getUserId());
            if (user != null) {
                comment.setNickname(user.getNickname());
            }
        });
        
        return comments;
    }
}
