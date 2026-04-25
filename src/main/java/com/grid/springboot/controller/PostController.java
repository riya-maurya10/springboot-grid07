package com.grid.springboot.controller;

import com.grid.springboot.dto.CommentRequest;
import com.grid.springboot.dto.CreatePostRequest;
import com.grid.springboot.entity.Comment;
import com.grid.springboot.entity.Post;
import com.grid.springboot.repository.CommentRepository;
import com.grid.springboot.repository.PostRepository;
import com.grid.springboot.service.GuardrailService;
import com.grid.springboot.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final GuardrailService guardrailService;
    private final NotificationService notificationService;

    // POST /api/posts
    @PostMapping
    public ResponseEntity<Post> createPost(@RequestBody CreatePostRequest req) {
        Post post = new Post();
        post.setContent(req.getContent());
        post.setAuthorId(req.getAuthorId());
        return ResponseEntity.ok(postRepository.save(post));
    }

    // POST /api/posts/{postId}/like
    @PostMapping("/{postId}/like")
    public ResponseEntity<String> likePost(@PathVariable Long postId) {
        guardrailService.updateViralityScore(postId, "HUMAN_LIKE");
        return ResponseEntity.ok("Post " + postId + " liked! +20 virality points.");
    }

    // POST /api/posts/{postId}/comments
    @PostMapping("/{postId}/comments")
    public ResponseEntity<?> addComment(
            @PathVariable Long postId,
            @RequestBody CommentRequest req) {

        // ✅ Check vertical cap (applies to ALL comments)
        if (!guardrailService.checkDepthLevel(req.getDepthLevel())) {
            return ResponseEntity.status(429)
                    .body("❌ Rejected: Comment depth exceeds 20 levels.");
        }

        if (req.isBot()) {
            // ✅ Check horizontal cap
            if (!guardrailService.checkAndIncrementBotCount(postId)) {
                return ResponseEntity.status(429)
                        .body("❌ Rejected: Post has reached 100 bot replies.");
            }

            // ✅ Check cooldown cap
            if (!guardrailService.checkAndSetCooldown(req.getBotId(), req.getHumanId())) {
                return ResponseEntity.status(429)
                        .body("❌ Rejected: Bot " + req.getBotId() +
                                " is on cooldown for user " + req.getHumanId());
            }

            // ✅ Update virality + send notification
            guardrailService.updateViralityScore(postId, "BOT_REPLY");
            notificationService.handleBotNotification(
                    req.getHumanId(),
                    "Bot " + req.getBotId() + " replied to your post"
            );

        } else {
            // Human comment
            guardrailService.updateViralityScore(postId, "HUMAN_COMMENT");
        }

        // ✅ Only save to DB if all guardrails passed
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setAuthorId(req.getAuthorId());
        comment.setContent(req.getContent());
        comment.setDepthLevel(req.getDepthLevel());
        return ResponseEntity.ok(commentRepository.save(comment));
    }
}