CREATE TABLE IF NOT EXISTS app_user (
    id BIGSERIAL PRIMARY KEY,
    email TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    is_admin BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS saved_book (
    id BIGSERIAL PRIMARY KEY,
    openlibrary_key TEXT NOT NULL UNIQUE,
    title TEXT NOT NULL,
    authors TEXT,
    cover_id INTEGER,
    first_publish_year INTEGER,
    source TEXT DEFAULT 'openlibrary',
    file_path TEXT,
    college TEXT,
    department TEXT,
    category TEXT DEFAULT 'Book',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

ALTER TABLE saved_book ADD COLUMN IF NOT EXISTS college TEXT;
ALTER TABLE saved_book ADD COLUMN IF NOT EXISTS department TEXT;
ALTER TABLE saved_book ADD COLUMN IF NOT EXISTS category TEXT DEFAULT 'Book';

CREATE TABLE IF NOT EXISTS user_bookshelf (
    user_id BIGINT NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
    book_id BIGINT NOT NULL REFERENCES saved_book(id) ON DELETE CASCADE,
    saved_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, book_id)
);
