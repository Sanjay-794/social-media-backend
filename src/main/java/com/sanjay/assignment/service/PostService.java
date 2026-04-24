package com.sanjay.assignment.service;

import com.sanjay.assignment.entity.Post;
import com.sanjay.assignment.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PostService {

    @Autowired
    private RedisService redisService;

    public void likePost(Long postId) {

        String key = "post:" + postId + ":virality_score";

        System.out.println("KEY USED: " + key);

        // +20 for human like
        redisService.incrementScore(key, 20);

        System.out.println("LIKE API HIT");

        System.out.println("Virality Score Updated for Post: " + postId);
    }
    @Autowired
    private PostRepository postRepository;

    public Post createPost(Post post) {
        return postRepository.save(post);
    }
}
