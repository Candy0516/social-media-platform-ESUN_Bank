-- 課堂範例的 Application DB 帳號。
-- 正式環境請改成 Secret Manager / 環境變數產生的高強度密碼。

CREATE USER IF NOT EXISTS 'social_user'@'%' IDENTIFIED BY 'social_password';
ALTER USER 'social_user'@'%' IDENTIFIED BY 'social_password';

-- Application 僅授予 CALL Stored Procedure 所需的 EXECUTE 權限。
GRANT EXECUTE ON social_platform.* TO 'social_user'@'%';
FLUSH PRIVILEGES;
