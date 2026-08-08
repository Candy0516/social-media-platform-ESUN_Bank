package com.example.socialplatform.controller;

import com.example.socialplatform.dto.post.CreatePostRequest;
import com.example.socialplatform.dto.post.PostResponse;
import com.example.socialplatform.dto.post.UpdatePostRequest;
import com.example.socialplatform.service.PostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public List<PostResponse> list() {
        return postService.listAll();
    }

    @GetMapping("/{postId}")
    public PostResponse get(@PathVariable long postId) {
        return postService.get(postId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreatePostRequest request
    ) {
        return postService.create(currentUserId(jwt), request);
    }

    @PutMapping("/{postId}")
    public PostResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable long postId,
            @Valid @RequestBody UpdatePostRequest request
    ) {
        return postService.update(currentUserId(jwt), postId, request);
    }

    @DeleteMapping("/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable long postId
    ) {
        postService.delete(currentUserId(jwt), postId);
    }

    private long currentUserId(Jwt jwt) {
        return Long.parseLong(jwt.getSubject());
    }
}
