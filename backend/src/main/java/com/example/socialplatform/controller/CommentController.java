package com.example.socialplatform.controller;

import com.example.socialplatform.dto.comment.CommentResponse;
import com.example.socialplatform.dto.comment.CreateCommentRequest;
import com.example.socialplatform.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable long postId,
            @Valid @RequestBody CreateCommentRequest request
    ) {
        return commentService.create(Long.parseLong(jwt.getSubject()), postId, request);
    }
}
