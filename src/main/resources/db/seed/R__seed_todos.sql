-- Dev-only sample data (loaded by the `local` profile via spring.flyway.locations).
-- Repeatable and idempotent: fixed ids + ON CONFLICT DO NOTHING.
INSERT INTO todos (id, name, done, created_at, updated_at) VALUES
    ('00000000-0000-0000-0000-000000000001', 'Feed the lions',        false, now(), now()),
    ('00000000-0000-0000-0000-000000000002', 'Clean the penguin pool', true,  now(), now()),
    ('00000000-0000-0000-0000-000000000003', 'Restock monkey fruit',   false, now(), now()),
    ('00000000-0000-0000-0000-000000000004', 'Vet check for giraffes', false, now(), now())
ON CONFLICT (id) DO NOTHING;
