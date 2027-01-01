# Use Case: Manage Users

## Overview

**Use Case ID:** UC-008
**Use Case Name:** Manage Users
**Primary Actor:** Survey Administrator
**Goal:** Maintain application user records and control which departments each user is affiliated with.
**Status:** Implemented

## Preconditions

- The administrator is authenticated and holds the `elicit_admin` role (UC-001).

## Main Success Scenario

1. The administrator opens the users view and sees an introduction stating where roles are assigned (BR-183) and the list of users with username, first and last name, active flag, and assigned departments.
2. The administrator chooses to add a new user or edit an existing one.
3. The administrator enters or changes the username, first name, last name, active flag, and the set of assigned departments.
4. The administrator saves.
5. The system stores the user and their department associations, then returns to the list.

## Alternative Flows

### A1: User not found

**Trigger:** The administrator opens an edit link for a user that no longer exists.
**Flow:**

1. The system reports the user was not found and returns to the list.

### A2: The username is taken

**Trigger:** The administrator saves a username that another user holds, or that an import client holds (step 4).
**Flow:**

1. The system says which of the two holds the name, stores nothing and leaves the form open (BR-166).

## Postconditions

### Success Postconditions

- The user record and its department associations reflect the administrator's changes.

### Failure Postconditions

- No change is stored.

## Business Rules

### BR-029: Username identifies the account

A user's username is the identifier matched against the authenticated identity when resolving the application account and its roles.

### BR-030: New users active by default

A newly created user is marked active unless the administrator clears the active flag.

### BR-031: Inactive users cannot act

An inactive user is not granted database-sourced roles and cannot operate on data, even with a valid identity (see UC-001, BR-003).

### BR-032: Department affiliation governs visibility

The departments assigned to a user determine which subjects, message-template departments, and registration departments that user can see and use.

### BR-166: A name is a user or an import client, never both

A username that an import client (UC-032) holds is refused here, as a user's name is refused there. A machine client of the registration API is not entered on this screen.

### BR-183: The introduction says where roles come from

The users view opens with one sentence on roles, chosen by `survey.authorization.mode`, which decides whether the database is ever consulted (UC-016). In `OIDC` mode, roles are assigned in the identity provider. In `DATABASE` mode, a user's role is assigned on the Edit User screen unless the identity provider supplies an ElicitSurvey role, which then takes precedence (UC-001). Both name every ElicitSurvey role: `elicit_admin`, `elicit_user` and `elicit_importer`. The introduction never sends an administrator to configure a role where this site does not read it. Departments are always assigned here.

---

## Reference

Derived from `UsersView`, `EditUserView`, `User`, and the `survey.user_departments` / `survey.user_surveys` join tables. Deleting users is not supported; the active flag is the intended way to disable an account. Role assignment, as distinct from department assignment, is covered separately by UC-016 and is available only when `survey.authorization.mode=DATABASE`.
