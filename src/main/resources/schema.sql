CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE IF NOT EXISTS products (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    price NUMERIC,
    rating NUMERIC,
    rating_count INTEGER,
    category TEXT,
    store TEXT,
    description TEXT,
    features TEXT,
    image_url TEXT,
    embedding vector(1024)
);
