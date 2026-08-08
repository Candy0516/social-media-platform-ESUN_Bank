package com.example.socialplatform.repository;

import com.example.socialplatform.model.CommentRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import java.sql.Types;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class CommentRepository {
    private static final RowMapper<CommentRecord> COMMENT_MAPPER = (rs, rowNum) -> new CommentRecord(
            rs.getLong("comment_id"),
            rs.getLong("user_id"),
            rs.getLong("post_id"),
            rs.getString("user_name"),
            rs.getString("content"),
            rs.getTimestamp("created_at").toLocalDateTime()
    );

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcCall createCommentCall;
    private final SimpleJdbcCall deleteByPostForOwnerCall;

    public CommentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.createCommentCall = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_comment_create")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("p_user_id", Types.BIGINT),
                        new SqlParameter("p_post_id", Types.BIGINT),
                        new SqlParameter("p_content", Types.LONGVARCHAR),
                        new SqlOutParameter("o_comment_id", Types.BIGINT)
                );
        this.deleteByPostForOwnerCall = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_comment_delete_by_post_for_owner")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("p_post_id", Types.BIGINT),
                        new SqlParameter("p_owner_user_id", Types.BIGINT),
                        new SqlOutParameter("o_affected", Types.INTEGER)
                );
    }

    public long create(long userId, long postId, String content) {
        Map<String, Object> result = createCommentCall.execute(new MapSqlParameterSource()
                .addValue("p_user_id", userId)
                .addValue("p_post_id", postId)
                .addValue("p_content", content));
        return ((Number) result.get("o_comment_id")).longValue();
    }

    public Optional<CommentRecord> findById(long commentId) {
        return jdbcTemplate.query(
                "{CALL sp_comment_find_by_id(?)}",
                COMMENT_MAPPER,
                commentId
        ).stream().findFirst();
    }

    public List<CommentRecord> findByPostId(long postId) {
        return jdbcTemplate.query(
                "{CALL sp_comment_list_by_post(?)}",
                COMMENT_MAPPER,
                postId
        );
    }

    public int deleteByPostForOwner(long postId, long ownerUserId) {
        Map<String, Object> result = deleteByPostForOwnerCall.execute(new MapSqlParameterSource()
                .addValue("p_post_id", postId)
                .addValue("p_owner_user_id", ownerUserId));
        return ((Number) result.get("o_affected")).intValue();
    }
}
