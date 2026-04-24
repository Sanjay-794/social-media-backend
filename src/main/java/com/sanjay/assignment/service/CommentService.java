package com.sanjay.assignment.service;

import com.sanjay.assignment.entity.Comment;
import com.sanjay.assignment.repository.BotRepository;
import com.sanjay.assignment.repository.CommentRepository;
import com.sanjay.assignment.repository.PostRepository;
import com.sanjay.assignment.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private RedisService redisService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private BotRepository botRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;

    public Comment addComment(Comment comment) {

        Long postId = comment.getPostId();
        Long authorId = comment.getAuthorId();

        //1. Validate author
        boolean isBot = botRepository.existsById(authorId);
        boolean isUser = userRepository.existsById(authorId);

        if (!isBot && !isUser) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid authorId"
            );
        }

        //2. Depth check
        if (comment.getDepthLevel() > 20) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Max depth exceeded (20)"
            );
        }

        // Get post (IMPORTANT for notification)
        var post = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Post not found"
                ));

        Long postOwnerId = post.getAuthorId();

        //3. BOT Guardrails
        if (isBot) {

            // Cooldown key (bot → post owner)
            String cooldownKey =
                    "cooldown:bot_" + authorId + ":user_" + postOwnerId;

            // Cooldown check
            if (redisService.hasKey(cooldownKey)) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Cooldown active (10 min)"
                );
            }

            //Bot limit check
            String botCountKey = "post:" + postId + ":bot_count";

            Object existingCountObj = redisService.getScore(botCountKey);
            long existingCount = existingCountObj == null ? 0 :
                    Long.parseLong(existingCountObj.toString());

            if (existingCount >= 100) {
                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Bot limit exceeded (100 max)"
                );
            }

            //  Increment bot count
            redisService.incrementBotCount(botCountKey);

            //  Set cooldown
            redisService.setCooldown(cooldownKey, 10);
        }

        //  4. SAVE
        Comment saved = commentRepository.save(comment);

        //  5. Virality Score
        String scoreKey = "post:" + postId + ":virality_score";

        if (isBot) {
            redisService.incrementScore(scoreKey, 1);
        } else {
            redisService.incrementScore(scoreKey, 50);
        }

        //  6. Notification (FIXED)
        if (isBot) {

            Long userId = postOwnerId;

            if (notificationService.isInCooldown(userId)) {

                notificationService.addPendingNotification(
                        userId,
                        "Bot " + authorId + " replied to your post"
                );

            } else {

                System.out.println("Push Notification Sent to User " + userId);

                notificationService.setCooldown(userId);
            }
        }

        return saved;
    }

}
