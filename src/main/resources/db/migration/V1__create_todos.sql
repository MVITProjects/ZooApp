CREATE TABLE todos (
    id         UUID         PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    done       BOOLEAN      NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    deleted_at TIMESTAMP WITH TIME ZONE
);
