# Use Case: Sign In Through a Trusted Proxy

## Overview

**Use Case ID:** UC-033
**Use Case Name:** Sign In Through a Trusted Proxy
**Primary Actor:** Survey User
**Secondary Actors:** Survey Administrator, Trusted Proxy
**Goal:** Reach the console through the gatekeeper a site already puts in front of its applications — an identity-aware proxy, an htaccess or LDAP check, an OIDC proxy — which signs the person in and passes on who they are, so that the console needs no identity provider of its own.
**Trigger:** A person opens the console at the address the proxy serves.
**Status:** Implemented
**Requirements:** [FR-048, C-007](../requirements.md)

## Preconditions

- The administrator has started the console with `ELICIT_AUTH_HEADER` naming the header the proxy sets, `X-Forwarded-User` for example, and with the proxy's address among the trusted proxies (`ELICIT_TRUSTED_PROXIES`).
- The proxy signs people in and sets that header to the signed-in username on every request it forwards, replacing any value the browser sent.

## Main Success Scenario

1. The person opens the console at the proxy's address.
2. The proxy signs the person in by its own means and forwards the request with the username in the header.
3. The system confirms the request came from a trusted proxy and signs the person in under the username in the header, with no role.
4. The system takes the person's roles from the database (UC-016) for the active user of that username.
5. The person works with the pages those roles open; the debug page shows that the person signed in through the proxy header and that the roles came from the database.

## Alternative Flows

### A1: The request did not come from a trusted proxy

**Trigger:** The header arrives on a request from an address that is not a trusted proxy (step 3).
**Flow:**

1. The system ignores the header and answers that sign-in is required.

### A2: The header is missing or empty

**Trigger:** A request from the proxy carries no username in the header (step 3).
**Flow:**

1. The system answers that sign-in is required.

### A3: The authorization mode is OIDC

**Trigger:** `ELICIT_AUTH_HEADER` is set but the authorization mode is `OIDC` (step 4).
**Flow:**

1. The system signs the person in under the username but grants no role, because the header carries none.

### A4: The person signs out

**Trigger:** The person chooses Logout (step 5).
**Flow:**

1. The system ends the console session and returns to the start page; the proxy keeps its own sign-in.

## Postconditions

### Success Postconditions

- The person has a session under the username the proxy passed on, holding exactly the roles the database assigns that user.

### Failure Postconditions

- No request is signed in on a header that did not come from a trusted proxy.
- No role is ever taken from the header.

## Business Rules

### BR-194: The header names the person, never a role

The proxy decides who may reach the console; the console decides what they may do. Roles come from `survey.user_roles` in the `DATABASE` mode (UC-016).

### BR-195: Only a trusted proxy is believed

The header counts only on a connection from an address in `quarkus.http.proxy.trusted-proxies` (`ELICIT_TRUSTED_PROXIES`), the same list the forwarding headers are trusted from (NFR-026), judged by the connection's own peer address.

### BR-196: The identity provider is not used while the header is named

With `ELICIT_AUTH_HEADER` set, nobody is sent to the identity provider, and import clients, which authenticate with the provider's tokens, cannot reach the registration API.

### BR-197: Off unless the header is named

Without `ELICIT_AUTH_HEADER` the header is ignored, whatever a request carries.

### BR-198: A broad trust list is reported

While the header is named and the trusted proxies are still the shipped default (loopback and every private range), the console writes a warning at start and lists it among the System overview's outstanding items, because any machine in those ranges could name a user.

---

## Reference

Derived from `ProxyHeaderAuthentication`, `ProxyHeaderIdentityProvider`, `TrustedProxies`, `ProxyHeader` and `ProxyHeaderConfigSourceFactory` (under `com.elicitsoftware.security`). The umbrella's `docker-compose.yml` carries an nginx test proxy behind the `header-auth` profile that replicates such a gatekeeper with basic authentication. Verified by `ProxyHeaderSignInTest`, `ProxyHeaderUntrustedTest`, `ProxyHeaderOffTest` and `TrustedProxiesTest`. Author has the same setting (Author UC-058).
