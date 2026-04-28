CREATE DATABASE blog_db;

CREATE USER blog_user WITH PASSWORD 'password';
GRANT ALL PRIVILEGES ON DATABASE blog_db TO blog_user;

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

CREATE OR REPLACE FUNCTION update_updated_at_column()
    RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_posts_updated_at
    BEFORE UPDATE ON posts
    FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_comments_updated_at
    BEFORE UPDATE ON comments
    FOR EACH ROW
EXECUTE FUNCTION update_updated_at_column();