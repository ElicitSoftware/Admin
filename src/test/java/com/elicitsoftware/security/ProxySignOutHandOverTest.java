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
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertNull;

/** UC-033 A4 step 2 / BR-201: with the gatekeeper's sign-out address named, Logout goes there. */
@QuarkusTest
@TestProfile(ProxyHeaderTestProfile.WithLogoutUrl.class)
@QuarkusTestResource(PostgresTestResource.class)
class ProxySignOutHandOverTest {

    @Test
    void signingOutHandsOverToTheGatekeeper() {
        Response response = given().redirects().follow(false).when().get(ProxySignOutResource.SIGN_OUT_PATH);
        response.then().statusCode(303).header("Location", locatedAt(ProxyHeaderTestProfile.WithLogoutUrl.LOGOUT_URL));
        assertNull(response.getCookie(ProxyHeader.SIGNED_OUT_COOKIE));
    }

    /** The redirect's path is exactly {@code path}, whether the Location is absolute or not. */
    private static org.hamcrest.Matcher<String> locatedAt(String path) {
        return org.hamcrest.Matchers.anyOf(org.hamcrest.Matchers.equalTo(path),
                org.hamcrest.Matchers.matchesPattern("^https?://[^/]+" + java.util.regex.Pattern.quote(path) + "$"));
    }
}
