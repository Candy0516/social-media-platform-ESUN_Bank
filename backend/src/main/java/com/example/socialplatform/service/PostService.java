package com.example.socialplatform.service;

import com.example.socialplatform.common.exception.ApiException;
import com.example.socialplatform.common.util.InputSanitizer;
import com.example.socialplatform.dto.comment.CommentResponse;
import com.example.socialplatform.dto.post.CreatePostRequest;
import com.example.socialplatform.dto.post.PostResponse;
import com.example.socialplatform.dto.post.UpdatePostRequest;
import com.example.socialplatform.model.CommentRecord;
import com.example.socialplatform.model.PostRecord;
import com.example.socialplatform.repository.CommentRepository;
import com.example.socialplatform.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PostService {
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final InputSanitizer sanitizer;

    public PostService(
            PostRepository postRepository,
            CommentRepository commentRepository,
            InputSanitizer sanitizer
    ) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.sanitizer = sanitizer;
    }

    @Transactional(readOnly = true)
    public List<PostResponse> listAll() {
        return postRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PostResponse get(long postId) {
        return toResponse(requirePost(postId));
    }

    @Transactional
    public PostResponse create(long userId, CreatePostRequest request) {
        String content = sanitizer.requiredPlainText(request.content(), "發文內容");
        String image = sanitizer.optionalHttpUrl(request.image(), "文章圖片");
        long postId = postRepository.create(userId, content, image);
        return get(postId);
    }

    @Transactional
    public PostResponse update(long userId, long postId, UpdatePostRequest request) {
        PostRecord existing = requirePost(postId);
        requireOwner(existing, userId);

        String content = sanitizer.requiredPlainText(request.content(), "發文內容");
        String image = sanitizer.optionalHttpUrl(request.image(), "文章圖片");
        int affected = postRepository.update(postId, userId, content, image);
        if (affected != 1) {
            throw ApiException.conflict("文章更新失敗，請重新整理後再試");
        }
        return get(postId);
    }

    /**
     * 同時刪除 comments 與 posts 兩個資料表，因此以同一個 Spring Transaction 包住。
     * 任一步驟失敗時，兩個 Stored Procedure 的異動會一起 rollback。
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(long userId, long postId) {
        PostRecord existing = requirePost(postId);
        requireOwner(existing, userId);

        commentRepository.deleteByPostForOwner(postId, userId);
        int affected = postRepository.delete(postId, userId);
        if (affected != 1) {
            throw ApiException.conflict("文章刪除失敗，交易已回復");
        }
    }

    private PostRecord requirePost(long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> ApiException.notFound("找不到指定文章"));
    }

    private void requireOwner(PostRecord post, long userId) {
        if (post.userId() != userId) {
            throw ApiException.forbidden("只能編輯或刪除自己的文章");
        }
    }

    private PostResponse toResponse(PostRecord post) {
        List<CommentResponse> comments = commentRepository.findByPostId(post.postId()).stream()
                .map(this::toCommentResponse)
                .toList();
        return new PostResponse(
                post.postId(),
                post.userId(),
                post.userName(),
                post.content(),
                post.image(),
                post.createdAt(),
                post.updatedAt(),
                comments
        );
    }

    private CommentResponse toCommentResponse(CommentRecord comment) {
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
