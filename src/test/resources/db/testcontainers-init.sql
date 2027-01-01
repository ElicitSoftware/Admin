---
-- ***LICENSE_START***
-- Elicit Admin
-- %%
-- Copyright (C) 2025 - 2026 Elicit Software LLC
-- %%
-- PolyForm Noncommercial License 1.0.0
-- <https://polyformproject.org/licenses/noncommercial/1.0.0>
-- ***LICENSE_END***
---

-- Runs once, as the container's superuser, right after the Testcontainers PostgreSQL reports
-- healthy and before Flyway or the application connects. It prepares the cluster the way a site
-- does before any module starts (installation manual, "The database"): the roles and the two
-- empty schemas. No migration creates either, and none of the roles is a superuser (umbrella
-- C-020), so from here on nothing in a test run holds more than the application does on a site:
-- Flyway migrates as survey_db_owner and the application connects as survey_db_admin
-- (PostgresTestResource).
CREATE ROLE dbowner WITH NOLOGIN NOSUPERUSER INHERIT NOCREATEDB NOCREATEROLE NOREPLICATION;
CREATE ROLE dbuser WITH NOLOGIN NOSUPERUSER INHERIT NOCREATEDB NOCREATEROLE NOREPLICATION;

CREATE ROLE survey_db_owner WITH LOGIN NOSUPERUSER INHERIT NOCREATEDB NOCREATEROLE NOREPLICATION
    PASSWORD 'SURVEYPW';
GRANT dbowner TO survey_db_owner;

CREATE ROLE survey_db_user WITH LOGIN NOSUPERUSER INHERIT NOCREATEDB NOCREATEROLE NOREPLICATION
    PASSWORD 'SURVEYPW';
GRANT dbuser TO survey_db_user;

CREATE ROLE survey_db_admin WITH LOGIN NOSUPERUSER INHERIT NOCREATEDB NOCREATEROLE NOREPLICATION
    PASSWORD 'SAOWNERPW';
GRANT dbuser TO survey_db_admin;

CREATE ROLE survey_db_report WITH LOGIN NOSUPERUSER INHERIT NOCREATEDB NOCREATEROLE NOREPLICATION
    PASSWORD 'SRUSERPW';
GRANT dbuser TO survey_db_report;

GRANT CONNECT, CREATE ON DATABASE survey TO dbowner;
GRANT CONNECT ON DATABASE survey TO dbuser;

GRANT USAGE, CREATE ON SCHEMA public TO dbowner;
GRANT USAGE ON SCHEMA public TO dbuser;

CREATE SCHEMA survey AUTHORIZATION survey_db_owner;
GRANT USAGE ON SCHEMA survey TO survey_db_user;
GRANT USAGE ON SCHEMA survey TO survey_db_admin;
GRANT USAGE ON SCHEMA survey TO survey_db_report;

CREATE SCHEMA surveyreport AUTHORIZATION survey_db_owner;
GRANT USAGE ON SCHEMA surveyreport TO survey_db_user;
GRANT USAGE ON SCHEMA surveyreport TO survey_db_admin;
GRANT USAGE ON SCHEMA surveyreport TO survey_db_report;
