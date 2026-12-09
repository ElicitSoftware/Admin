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
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** UC-033 A4 / BR-199, BR-200: signing out while a proxy keeps sending the header. */
@QuarkusTest
@TestProfile(ProxyHeaderTestProfile.class)
@QuarkusTestResource(PostgresTestResource.class)
class ProxySignOutTest {

    /** A GET guarded by {@code @RolesAllowed("elicit_admin")}; the seeded admin holds that role. */
    private static final String ADMIN_ONLY = "/api/secured/survey/export";

    /** A4 step 3: Logout marks the browser and shows the signed-out page. */
    @Test
    void signingOutMarksTheBrowser() {
        Response response = given().redirects().follow(false)
                .header(ProxyHeaderTestProfile.HEADER, "admin")
                .when().get(ProxySignOutResource.SIGN_OUT_PATH);
        response.then().statusCode(303).header("Location", locatedAt(ProxySignOutResource.SIGNED_OUT_PATH));
        assertNotNull(response.getCookie(ProxyHeader.SIGNED_OUT_COOKIE));
    }

    /** A4 step 3 / BR-199: while marked, the header is ignored and the signed-out page is shown. */
    @Test
    void aMarkedBrowserIsNotSignedInByTheHeader() {
        int signedIn = given().redirects().follow(false).header(ProxyHeaderTestProfile.HEADER, "admin")
                .when().get(ADMIN_ONLY).then().extract().statusCode();
        assertTrue(signedIn != 401 && signedIn != 403 && signedIn != 303, "admin is signed in: " + signedIn);
        given().redirects().follow(false).header(ProxyHeaderTestProfile.HEADER, "admin")
                .cookie(ProxyHeader.SIGNED_OUT_COOKIE, "1")
                .when().get(ADMIN_ONLY)
                .then().statusCode(303).header("Location", locatedAt(ProxySignOutResource.SIGNED_OUT_PATH));
    }

    /** A4 step 3 / BR-200: the page is reached without signing in, names no one, offers the way back. */
    @Test
    void theSignedOutPageOffersTheWayBackIn() {
        given().cookie(ProxyHeader.SIGNED_OUT_COOKIE, "1").header(ProxyHeaderTestProfile.HEADER, "admin")
                .when().get(ProxySignOutResource.SIGNED_OUT_PATH)
                .then().statusCode(200)
                .body(containsString("Signed out"))
                .body(containsString("href=\"" + ProxySignOutResource.SIGN_IN_AGAIN_PATH + "\""))
                .body(not(containsString(">admin<")));
    }

    /** A4 step 4: signing in again removes the mark and returns to the start page. */
    @Test
    void signingInAgainRemovesTheMark() {
        Response response = given().redirects().follow(false).cookie(ProxyHeader.SIGNED_OUT_COOKIE, "1")
                .when().get(ProxySignOutResource.SIGN_IN_AGAIN_PATH);
        response.then().statusCode(303).header("Location", locatedAt("/"));
        assertEquals(0, response.getDetailedCookie(ProxyHeader.SIGNED_OUT_COOKIE).getMaxAge());
    }

    /** The redirect's path is exactly {@code path}, whether the Location is absolute or not. */
    private static org.hamcrest.Matcher<String> locatedAt(String path) {
        return org.hamcrest.Matchers.anyOf(org.hamcrest.Matchers.equalTo(path),
                org.hamcrest.Matchers.matchesPattern("^https?://[^/]+" + java.util.regex.Pattern.quote(path) + "$"));
    }
}
