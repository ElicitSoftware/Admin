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
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** UC-033 A1 / BR-195: the header from a machine that is not a trusted proxy is ignored. */
@QuarkusTest
@TestProfile(ProxyHeaderTestProfile.Untrusted.class)
@QuarkusTestResource(PostgresTestResource.class)
class ProxyHeaderUntrustedTest {

    @Inject
    ProxyHeader proxyHeader;

    @Test
    void aHeaderFromAnUntrustedAddressIsIgnored() {
        given().redirects().follow(false).header(ProxyHeaderTestProfile.HEADER, "admin")
                .when().get("/api/secured/survey/export").then().statusCode(401);
        assertFalse(proxyHeader.isTrustTooBroad(), "a narrowed trust list raises no warning");
    }
}
