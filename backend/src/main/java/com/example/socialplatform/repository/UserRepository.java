package com.example.socialplatform.repository;

import com.example.socialplatform.model.UserAccount;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import java.sql.Types;
import java.util.Map;
import java.util.Optional;

@Repository
public class UserRepository {
    private static final RowMapper<UserAccount> USER_MAPPER = (rs, rowNum) -> new UserAccount(
            rs.getLong("user_id"),
            rs.getString("phone"),
            rs.getString("user_name"),
            rs.getString("email"),
            rs.getString("password_hash"),
            rs.getString("cover_image"),
            rs.getString("biography"),
            rs.getTimestamp("created_at").toLocalDateTime()
    );

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcCall createUserCall;
    private final SimpleJdbcCall updateProfileCall;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.createUserCall = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_user_create")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("p_phone", Types.VARCHAR),
                        new SqlParameter("p_user_name", Types.VARCHAR),
                        new SqlParameter("p_email", Types.VARCHAR),
                        new SqlParameter("p_password_hash", Types.VARCHAR),
                        new SqlParameter("p_cover_image", Types.VARCHAR),
                        new SqlParameter("p_biography", Types.VARCHAR),
                        new SqlOutParameter("o_user_id", Types.BIGINT)
                );
        this.updateProfileCall = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("sp_user_update_profile")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("p_user_id", Types.BIGINT),
                        new SqlParameter("p_user_name", Types.VARCHAR),
                        new SqlParameter("p_email", Types.VARCHAR),
                        new SqlParameter("p_cover_image", Types.VARCHAR),
                        new SqlParameter("p_biography", Types.VARCHAR),
                        new SqlOutParameter("o_affected", Types.INTEGER)
                );
    }

    public long create(
            String phone,
            String userName,
            String email,
            String passwordHash,
            String coverImage,
            String biography
    ) {
        Map<String, Object> result = createUserCall.execute(new MapSqlParameterSource()
                .addValue("p_phone", phone)
                .addValue("p_user_name", userName)
                .addValue("p_email", email)
                .addValue("p_password_hash", passwordHash)
                .addValue("p_cover_image", coverImage)
                .addValue("p_biography", biography));

        return ((Number) result.get("o_user_id")).longValue();
    }

    public Optional<UserAccount> findById(long userId) {
        return jdbcTemplate.query(
                "{CALL sp_user_find_by_id(?)}",
                USER_MAPPER,
                userId
        ).stream().findFirst();
    }

    public int updateProfile(
            long userId,
            String userName,
            String email,
            String coverImage,
            String biography
    ) {
        Map<String, Object> result = updateProfileCall.execute(new MapSqlParameterSource()
                .addValue("p_user_id", userId)
                .addValue("p_user_name", userName)
                .addValue("p_email", email)
                .addValue("p_cover_image", coverImage)
                .addValue("p_biography", biography));
        return ((Number) result.get("o_affected")).intValue();
    }

    public Optional<UserAccount> findByPhone(String phone) {
        return jdbcTemplate.query(
                "{CALL sp_user_find_by_phone(?)}",
                USER_MAPPER,
                phone
        ).stream().findFirst();
    }
}
