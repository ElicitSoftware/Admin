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
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.oneOf;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** UC-033 BR-197: with no header named, a request carrying one is not signed in by it. */
@QuarkusTest
@QuarkusTestResource(PostgresTestResource.class)
class ProxyHeaderOffTest {

    @Inject
    ProxyHeader proxyHeader;

    /** UC-033 BR-197: the sign-out pages do not exist without the header. */
    @Test
    void theSignOutPagesAnswerNotFound() {
        for (String path : new String[]{ProxySignOutResource.SIGN_OUT_PATH, ProxySignOutResource.SIGNED_OUT_PATH,
                ProxySignOutResource.SIGN_IN_AGAIN_PATH}) {
            given().redirects().follow(false).when().get(path).then().statusCode(404);
        }
    }

    @Test
    void theHeaderIsIgnored() {
        assertFalse(proxyHeader.isEnabled());
        given().redirects().follow(false).header("X-Forwarded-User", "admin")
                .when().get("/api/secured/survey/export").then().statusCode(oneOf(302, 401));
    }
}
