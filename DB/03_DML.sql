SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

USE social_platform;

-- 示範帳號：
-- 手機：0912345678
-- 密碼：Demo1234!
-- password_hash 為 BCrypt cost 12，不儲存明文密碼。

SET @demo_user_id = 0;
CALL sp_user_create(
    '0912345678',
    '示範使用者',
    'demo@example.com',
    '$2a$12$eztXzC3bMXs3JJ8.AtMd6O88rRZubE1iHDJczPl1goEvBH9KvksLa',
    NULL,
    '這是一個透過 Stored Procedure 建立的示範帳號。',
    @demo_user_id
);

SET @demo_post_id = 0;
CALL sp_post_create(
    @demo_user_id,
    '歡迎使用簡易社群媒體平台！這篇文章由 DB/03_DML.sql 建立。',
    NULL,
    @demo_post_id
);

SET @demo_comment_id = 0;
CALL sp_comment_create(
    @demo_user_id,
    @demo_post_id,
    '第一則示範留言。',
    @demo_comment_id
);
