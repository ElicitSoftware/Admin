package com.elicitsoftware.security;

/*-
 * ***LICENSE_START***
 * Elicit Admin
 * %%
 * Copyright (C) 2025 - 2026 Elicit Software LLC
 * %%
 * PolyForm Noncommercial License 1.0.0
 * <https://polyformproject.org/licenses/noncommercial/1.0.0>
 * ***LICENSE_END***
 */

import com.elicitsoftware.test.PostgresTestResource;
import com.elicitsoftware.test.ProxyHeaderTestProfile;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * UC-033: a trusted proxy's {@code X-Forwarded-User} names the person; the roles come from
 * {@code survey.user_roles} in the {@code DATABASE} mode. The seeded {@code admin} account holds
 * {@code elicit_admin} there (V0.0.11).
 */
@QuarkusTest
@TestProfile(ProxyHeaderTestProfile.class)
@QuarkusTestResource(PostgresTestResource.class)
class ProxyHeaderSignInTest {

    /** A GET guarded by {@code @RolesAllowed("elicit_admin")}. */
    private static final String ADMIN_ONLY = "/api/secured/survey/export";

    @Inject
    ProxyHeader proxyHeader;

    private RequestSpecification as(String username) {
        return given().redirects().follow(false).header(ProxyHeaderTestProfile.HEADER, username);
    }

    private int status(RequestSpecification request) {
        return request.when().get(ADMIN_ONLY).then().extract().statusCode();
    }

    /** UC-033 steps 3 and 4: the header names the person and the database gives the role. */
    @Test
    void theHeaderNamesThePersonAndTheDatabaseGivesTheRole() {
        int status = status(as("admin"));
        assertTrue(status != 401 && status != 403 && status != 302, "admin holds elicit_admin in the database: " + status);
    }

    /** UC-033 BR-194: the header grants no role by itself. */
    @Test
    void aNameTheDatabaseDoesNotKnowGetsNothing() {
        assertEquals(403, status(as("proxy.stranger")));
        assertEquals(403, status(as("user")), "user holds elicit_user only");
    }

    /** UC-033 A2: no header, or an empty one, is no sign-in. */
    @Test
    void noHeaderIsNoSignIn() {
        assertEquals(401, status(given().redirects().follow(false)));
        assertEquals(401, status(as("  ")));
    }

    /** UC-033 BR-196 / BR-198: the identity provider is off, and the default trust list is reported. */
    @Test
    void namingTheHeaderTurnsTheIdentityProviderOff() {
        assertEquals("false", ConfigProvider.getConfig().getValue("quarkus.oidc.tenant-enabled", String.class));
        assertTrue(proxyHeader.isTrustTooBroad(), "the test profile keeps the shipped trust list");
    }
}
