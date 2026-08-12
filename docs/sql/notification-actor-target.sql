-- Production uses spring.jpa.hibernate.ddl-auto=validate.
-- Apply this migration before deploying the notification actor/target application change.

ALTER TABLE notifications
    ADD COLUMN actor_id BIGINT NULL AFTER user_id,
    ADD COLUMN actor_anonymous BOOLEAN NOT NULL DEFAULT FALSE AFTER actor_id,
    ADD COLUMN actor_display_name VARCHAR(50) NULL AFTER actor_anonymous,
    ADD COLUMN target_type VARCHAR(40) NULL AFTER actor_display_name,
    ADD COLUMN target_id BIGINT NULL AFTER target_type,
    ADD COLUMN target_parent_id BIGINT NULL AFTER target_id;

ALTER TABLE notifications
    ADD CONSTRAINT fk_notifications_actor
        FOREIGN KEY (actor_id)
        REFERENCES users (user_id)
        ON DELETE SET NULL;

CREATE INDEX idx_notifications_user_created
    ON notifications (user_id, created_at, notification_id);

CREATE INDEX idx_notifications_user_read
    ON notifications (user_id, is_read);

-- Rollback (run manually only when reverting the application change):
-- ALTER TABLE notifications DROP FOREIGN KEY fk_notifications_actor;
-- DROP INDEX idx_notifications_user_created ON notifications;
-- DROP INDEX idx_notifications_user_read ON notifications;
-- ALTER TABLE notifications
--     DROP COLUMN target_parent_id,
--     DROP COLUMN target_id,
--     DROP COLUMN target_type,
--     DROP COLUMN actor_display_name,
--     DROP COLUMN actor_anonymous,
--     DROP COLUMN actor_id;
