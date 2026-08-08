package com.example.socialplatform.repository;

import com.example.socialplatform.model.PostRecord;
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
public class PostRepository {
    private static final RowMapper<PostRecord> POST_MAPPER = (rs, rowNum) -> new PostRecord(
            rs.getLong("post_id"),
            rs.getLong("user_id"),
            rs.getString("user_name"),
            rs.getString("content"),
            rs.getString("image"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getTimestamp("updated_at").toLocalDateTime()
    );

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcCall createPostCall;
    private final SimpleJdbcCall updatePostCall;
    private final SimpleJdbcCall deletePostCall;

    public PostRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.createPostCall = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_post_create")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("p_user_id", Types.BIGINT),
                        new SqlParameter("p_content", Types.LONGVARCHAR),
                        new SqlParameter("p_image", Types.VARCHAR),
                        new SqlOutParameter("o_post_id", Types.BIGINT)
                );
        this.updatePostCall = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_post_update")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("p_post_id", Types.BIGINT),
                        new SqlParameter("p_user_id", Types.BIGINT),
                        new SqlParameter("p_content", Types.LONGVARCHAR),
                        new SqlParameter("p_image", Types.VARCHAR),
                        new SqlOutParameter("o_affected", Types.INTEGER)
                );
        this.deletePostCall = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_post_delete")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("p_post_id", Types.BIGINT),
                        new SqlParameter("p_user_id", Types.BIGINT),
                        new SqlOutParameter("o_affected", Types.INTEGER)
                );
    }

    public long create(long userId, String content, String image) {
        Map<String, Object> result = createPostCall.execute(new MapSqlParameterSource()
                .addValue("p_user_id", userId)
                .addValue("p_content", content)
                .addValue("p_image", image));
        return ((Number) result.get("o_post_id")).longValue();
    }

    public List<PostRecord> findAll() {
        return jdbcTemplate.query("{CALL sp_post_list()}", POST_MAPPER);
    }

    public Optional<PostRecord> findById(long postId) {
        return jdbcTemplate.query(
                "{CALL sp_post_find_by_id(?)}",
                POST_MAPPER,
                postId
        ).stream().findFirst();
    }

    public int update(long postId, long userId, String content, String image) {
        Map<String, Object> result = updatePostCall.execute(new MapSqlParameterSource()
                .addValue("p_post_id", postId)
                .addValue("p_user_id", userId)
                .addValue("p_content", content)
                .addValue("p_image", image));
        return ((Number) result.get("o_affected")).intValue();
    }

    public int delete(long postId, long userId) {
        Map<String, Object> result = deletePostCall.execute(new MapSqlParameterSource()
                .addValue("p_post_id", postId)
                .addValue("p_user_id", userId));
        return ((Number) result.get("o_affected")).intValue();
    }
}
