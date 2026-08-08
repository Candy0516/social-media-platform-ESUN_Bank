package com.example.socialplatform.service;

import com.example.socialplatform.common.exception.ApiException;
import com.example.socialplatform.common.util.InputSanitizer;
import com.example.socialplatform.dto.comment.CommentResponse;
import com.example.socialplatform.dto.comment.CreateCommentRequest;
import com.example.socialplatform.model.CommentRecord;
import com.example.socialplatform.repository.CommentRepository;
import com.example.socialplatform.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final InputSanitizer sanitizer;

    public CommentService(
            CommentRepository commentRepository,
            PostRepository postRepository,
            InputSanitizer sanitizer
    ) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.sanitizer = sanitizer;
    }

    @Transactional
    public CommentResponse create(long userId, long postId, CreateCommentRequest request) {
        if (postRepository.findById(postId).isEmpty()) {
            throw ApiException.notFound("找不到指定文章");
        }

        String content = sanitizer.requiredPlainText(request.content(), "留言內容");
        long commentId = commentRepository.create(userId, postId, content);
        CommentRecord comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalStateException("建立留言後無法讀取資料"));

        return new CommentResponse(
                comment.commentId(),
                comment.userId(),
                comment.postId(),
                comment.userName(),
                comment.content(),
                comment.createdAt()
        );
    }
}
