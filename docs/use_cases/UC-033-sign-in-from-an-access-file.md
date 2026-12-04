# Use Case: Sign In from an Access File

## Overview

**Use Case ID:** UC-033
**Use Case Name:** Sign In from an Access File
**Primary Actor:** Survey Administrator
**Secondary Actors:** Survey User
**Goal:** Sign people in to the console from a plain file of usernames and passwords instead of the identity provider, so that the roles kept in the database (UC-016) can be tested.
**Trigger:** The administrator wants to test the database role fallback without an identity provider that sends no roles.
**Status:** Implemented
**Requirements:** [FR-048, C-007](../requirements.md)

## Preconditions

- The administrator can configure and restart the console.

## Main Success Scenario

1. The administrator writes an access file, `users.properties`, with one line per person: a username, an equals sign and a password.
2. The administrator names the file in `ELICIT_ACCESS_FILE`, sets the `DATABASE` authorization mode and starts the console.
3. The system turns the identity provider off, writes a warning that sign-in comes from the access file and is meant for testing, and lists the same warning among the System overview's outstanding items.
4. A person opens the console.
5. The system shows its own sign-in form instead of sending the person to the identity provider.
6. The person enters a username and password from the file.
7. The system checks them against the file as it reads now, signs the person in with that username and no role, and takes the person's roles from the database (UC-016).
8. The person works with the pages those roles open; the debug page shows that the person signed in from the access file and that the roles came from the database.

## Alternative Flows

### A1: Wrong username or password

**Trigger:** The username is not in the file, or the password does not match (step 7).
**Flow:**

1. The system shows the sign-in form again with a message that the username or password is wrong, without saying which.
2. Use case continues at step 6.

### A2: The authorization mode is OIDC

**Trigger:** `ELICIT_ACCESS_FILE` is set but the authorization mode is `OIDC` (step 2).
**Flow:**

1. The system starts, signs people in from the file, and writes a warning that nobody signed in this way receives a role.
2. Use case ends.

### A3: The access file cannot be read

**Trigger:** The named file does not exist or cannot be read (step 7).
**Flow:**

1. The system writes a warning naming the file and refuses the sign-in as in A1.
2. Use case continues at step 6.

### A4: The person signs out

**Trigger:** The person chooses Logout (step 8).
**Flow:**

1. The system ends the session and shows the sign-in form.
2. Use case ends.

## Postconditions

### Success Postconditions

- The person has a session under the username in the file, holding exactly the roles the database assigns that user.

### Failure Postconditions

- No session is opened for a username and password the file does not hold.
- No role is ever taken from the access file.

## Business Rules

### BR-194: The file holds no roles

The access file names people and their passwords only. Roles come from `survey.user_roles` in the `DATABASE` mode (UC-016), so the file exercises exactly the path a provider that sends no Elicit role would.

### BR-195: Off unless the file is named

Without `ELICIT_ACCESS_FILE` the console signs people in through the identity provider as before, and the sign-in form refuses every attempt.

### BR-196: The identity provider is not used while the file is named

With `ELICIT_ACCESS_FILE` set nobody is sent to the identity provider, and import clients, which authenticate with the provider's tokens, cannot reach the registration API.

### BR-197: The file is read at every request

A change to the file takes effect with no restart: a changed password at the next sign-in, and a user removed from the file is signed out at their next request.

### BR-198: For testing only

Passwords in the file are plain text. The console writes a warning at every start while the file is named and lists it among the System overview's outstanding items.

### BR-199: A wrong sign-in names nothing

A refused sign-in does not say whether the username or the password was wrong, and the password is never written to a log.

---

## Reference

Derived from `AccessFile`, `AccessFileIdentityProvider`, `AccessFileSessionIdentityProvider` and `AccessFileConfigSourceFactory` (under `com.elicitsoftware.security`), on Quarkus's form authentication, with `LoginView` and `LogoutView`. Verified by `AccessFileSignInTest`, `AccessFileOffTest` and `AccessFileViewsTest`. Author has the same setting (Author UC-058).
