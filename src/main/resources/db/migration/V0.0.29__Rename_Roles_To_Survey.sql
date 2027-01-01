---
-- ***LICENSE_START***
-- Elicit Admin
-- %%
-- Copyright (C) 2025 - 2027 Elicit Software LLC
-- %%
-- PolyForm Noncommercial License 1.0.0
-- <https://polyformproject.org/licenses/noncommercial/1.0.0>
-- ***LICENSE_END***
---

-- ElicitSurvey#298 (3.0.0-rc.6): the roles are survey_admin, survey_user and survey_importer,
-- no longer elicit_admin, elicit_user and elicit_importer. A user's database role fallback is
-- renamed in place; the check constraint is dropped first so the old and the new names can pass
-- through it, and then accepts only the new ones. survey_importer is held by import clients
-- only and never stored here (V0.0.25).
ALTER TABLE survey.user_roles DROP CONSTRAINT user_roles_role_name_ck;

UPDATE survey.user_roles SET role_name = 'survey_admin' WHERE role_name = 'elicit_admin';
UPDATE survey.user_roles SET role_name = 'survey_user' WHERE role_name = 'elicit_user';

ALTER TABLE survey.user_roles
    ADD CONSTRAINT user_roles_role_name_ck
        CHECK (role_name IN ('survey_admin', 'survey_user'));
