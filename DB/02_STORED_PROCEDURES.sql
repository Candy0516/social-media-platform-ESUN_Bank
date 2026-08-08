SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

USE social_platform;

DELIMITER $$

DROP PROCEDURE IF EXISTS sp_user_create$$
CREATE PROCEDURE sp_user_create(
    IN p_phone VARCHAR(20),
    IN p_user_name VARCHAR(50),
    IN p_email VARCHAR(255),
    IN p_password_hash VARCHAR(100),
    IN p_cover_image VARCHAR(500),
    IN p_biography VARCHAR(500),
    OUT o_user_id BIGINT
)
BEGIN
    INSERT INTO users (
        phone,
        user_name,
        email,
        password_hash,
        cover_image,
        biography
    ) VALUES (
        p_phone,
        p_user_name,
        NULLIF(p_email, ''),
        p_password_hash,
        NULLIF(p_cover_image, ''),
        NULLIF(p_biography, '')
    );

    SET o_user_id = LAST_INSERT_ID();
END$$

DROP PROCEDURE IF EXISTS sp_user_find_by_phone$$
CREATE PROCEDURE sp_user_find_by_phone(IN p_phone VARCHAR(20))
READS SQL DATA
BEGIN
    SELECT
        user_id,
        phone,
        user_name,
        email,
        password_hash,
        cover_image,
        biography,
        created_at
    FROM users
    WHERE phone = p_phone
    LIMIT 1;
END$$

DROP PROCEDURE IF EXISTS sp_user_find_by_id$$
CREATE PROCEDURE sp_user_find_by_id(IN p_user_id BIGINT)
READS SQL DATA
BEGIN
    SELECT
        user_id,
        phone,
        user_name,
        email,
        password_hash,
        cover_image,
        biography,
        created_at
    FROM users
    WHERE user_id = p_user_id
    LIMIT 1;
END$$

DROP PROCEDURE IF EXISTS sp_user_update_profile$$
CREATE PROCEDURE sp_user_update_profile(
    IN p_user_id BIGINT,
    IN p_user_name VARCHAR(50),
    IN p_email VARCHAR(255),
    IN p_cover_image VARCHAR(500),
    IN p_biography VARCHAR(500),
    OUT o_affected INT
)
BEGIN
    UPDATE users
    SET
        user_name = p_user_name,
        email = NULLIF(p_email, ''),
        cover_image = NULLIF(p_cover_image, ''),
        biography = NULLIF(p_biography, '')
    WHERE user_id = p_user_id;

    SET o_affected = ROW_COUNT();
END$$

DROP PROCEDURE IF EXISTS sp_post_create$$
CREATE PROCEDURE sp_post_create(
    IN p_user_id BIGINT,
    IN p_content TEXT,
    IN p_image VARCHAR(500),
    OUT o_post_id BIGINT
)
BEGIN
    INSERT INTO posts (user_id, content, image)
    VALUES (p_user_id, p_content, NULLIF(p_image, ''));

    SET o_post_id = LAST_INSERT_ID();
END$$

DROP PROCEDURE IF EXISTS sp_post_list$$
CREATE PROCEDURE sp_post_list()
READS SQL DATA
BEGIN
    SELECT
        p.post_id,
        p.user_id,
        u.user_name,
        p.content,
        p.image,
        p.created_at,
        p.updated_at
    FROM posts p
    INNER JOIN users u ON u.user_id = p.user_id
    ORDER BY p.created_at DESC, p.post_id DESC;
END$$

DROP PROCEDURE IF EXISTS sp_post_find_by_id$$
CREATE PROCEDURE sp_post_find_by_id(IN p_post_id BIGINT)
READS SQL DATA
BEGIN
    SELECT
        p.post_id,
        p.user_id,
        u.user_name,
        p.content,
        p.image,
        p.created_at,
        p.updated_at
    FROM posts p
    INNER JOIN users u ON u.user_id = p.user_id
    WHERE p.post_id = p_post_id
    LIMIT 1;
END$$

DROP PROCEDURE IF EXISTS sp_post_update$$
CREATE PROCEDURE sp_post_update(
    IN p_post_id BIGINT,
    IN p_user_id BIGINT,
    IN p_content TEXT,
    IN p_image VARCHAR(500),
    OUT o_affected INT
)
BEGIN
    UPDATE posts
    SET
        content = p_content,
        image = NULLIF(p_image, ''),
        updated_at = CURRENT_TIMESTAMP
    WHERE post_id = p_post_id
      AND user_id = p_user_id;

    SET o_affected = ROW_COUNT();
END$$

DROP PROCEDURE IF EXISTS sp_post_delete$$
CREATE PROCEDURE sp_post_delete(
    IN p_post_id BIGINT,
    IN p_user_id BIGINT,
    OUT o_affected INT
)
BEGIN
    DELETE FROM posts
    WHERE post_id = p_post_id
      AND user_id = p_user_id;

    SET o_affected = ROW_COUNT();
END$$

DROP PROCEDURE IF EXISTS sp_comment_create$$
CREATE PROCEDURE sp_comment_create(
    IN p_user_id BIGINT,
    IN p_post_id BIGINT,
    IN p_content VARCHAR(1000),
    OUT o_comment_id BIGINT
)
BEGIN
    INSERT INTO comments (user_id, post_id, content)
    VALUES (p_user_id, p_post_id, p_content);

    SET o_comment_id = LAST_INSERT_ID();
END$$

DROP PROCEDURE IF EXISTS sp_comment_find_by_id$$
CREATE PROCEDURE sp_comment_find_by_id(IN p_comment_id BIGINT)
READS SQL DATA
BEGIN
    SELECT
        c.comment_id,
        c.user_id,
        c.post_id,
        u.user_name,
        c.content,
        c.created_at
    FROM comments c
    INNER JOIN users u ON u.user_id = c.user_id
    WHERE c.comment_id = p_comment_id
    LIMIT 1;
END$$

DROP PROCEDURE IF EXISTS sp_comment_list_by_post$$
CREATE PROCEDURE sp_comment_list_by_post(IN p_post_id BIGINT)
READS SQL DATA
BEGIN
    SELECT
        c.comment_id,
        c.user_id,
        c.post_id,
        u.user_name,
        c.content,
        c.created_at
    FROM comments c
    INNER JOIN users u ON u.user_id = c.user_id
    WHERE c.post_id = p_post_id
    ORDER BY c.created_at ASC, c.comment_id ASC;
END$$

DROP PROCEDURE IF EXISTS sp_comment_delete_by_post_for_owner$$
CREATE PROCEDURE sp_comment_delete_by_post_for_owner(
    IN p_post_id BIGINT,
    IN p_owner_user_id BIGINT,
    OUT o_affected INT
)
BEGIN
    DELETE c
    FROM comments c
    INNER JOIN posts p ON p.post_id = c.post_id
    WHERE c.post_id = p_post_id
      AND p.user_id = p_owner_user_id;

    SET o_affected = ROW_COUNT();
END$$

DELIMITER ;
