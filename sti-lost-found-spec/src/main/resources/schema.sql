-- WHAT THIS FILE DOES:
-- Changes the type column of activity_logs from a fixed H2 ENUM to VARCHAR(30).
-- The ENUM was created the first time the database was made, so new ActivityType values
-- (such as ITEM_DELETED) were rejected. VARCHAR accepts any ActivityType value.
-- Runs on every start (see application.properties). Running it again is harmless.
-- It runs after Hibernate creates the tables, because of defer-datasource-initialization.
--
-- DITO PUMAPASOK: OOP - the ActivityType enum (Java) is saved as text, so new values can be added
-- without changing the database. DSA - none in this file.

ALTER TABLE activity_logs ALTER COLUMN type SET DATA TYPE VARCHAR(30);
