CREATE TABLE IF NOT EXISTS chat_sessions (
                                        chat_id VARCHAR(128) NOT NULL PRIMARY KEY,
                                        title VARCHAR(127) NOT NULL DEFAULT '新会话',
                                        created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                        updated_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
