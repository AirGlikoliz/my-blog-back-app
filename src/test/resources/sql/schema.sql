
CREATE TABLE IF NOT EXISTS posts (
                                     id BIGSERIAL PRIMARY KEY,
                                     title VARCHAR(255) NOT NULL,
                                     text TEXT NOT NULL,
                                     tags TEXT DEFAULT '[]',
                                     likes_count INTEGER DEFAULT 0,
                                     comments_count INTEGER DEFAULT 0,
                                     image_base64 TEXT,
                                     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                     updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS comments (
                                        id BIGSERIAL PRIMARY KEY,
                                        text TEXT NOT NULL,
                                        post_id BIGINT NOT NULL,
                                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                        CONSTRAINT fk_comments_post FOREIGN KEY (post_id)
                                            REFERENCES posts(id) ON DELETE CASCADE
);