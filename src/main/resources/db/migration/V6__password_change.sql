ALTER TABLE admin_user ADD COLUMN password_change_required boolean NOT NULL DEFAULT false;
UPDATE admin_user SET password_change_required = true WHERE activation_hash IS NOT NULL;
