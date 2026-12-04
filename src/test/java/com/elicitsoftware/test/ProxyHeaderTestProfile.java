package com.elicitsoftware.test;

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

import io.quarkus.test.junit.QuarkusTestProfile;

import java.util.Map;

/**
 * Signs people in through a trusted proxy's {@code X-Forwarded-User} header (UC-033) in the
 * {@code DATABASE} authorization mode. The tests' requests come from loopback, which the shipped
 * trust list covers.
 */
public class ProxyHeaderTestProfile implements QuarkusTestProfile {

    /** The header the profile names. */
    public static final String HEADER = "X-Forwarded-User";

    @Override
    public Map<String, String> getConfigOverrides() {
        return Map.of(
                "elicit.auth.header", HEADER,
                "elicit.authorization.mode", "DATABASE");
    }

    /** The same, behind a gatekeeper with a sign-out address of its own (UC-033 BR-201). */
    public static class WithLogoutUrl extends ProxyHeaderTestProfile {
        /** The gatekeeper's sign-out address. */
        public static final String LOGOUT_URL = "/oauth2/sign_out";

        @Override
        public Map<String, String> getConfigOverrides() {
            return Map.of(
                    "elicit.auth.header", HEADER,
                    "elicit.authorization.mode", "DATABASE",
                    "elicit.auth.logout-url", LOGOUT_URL);
        }
    }

    /** The same, with a trust list that does not cover the tests' loopback address (UC-033 A1). */
    public static class Untrusted extends ProxyHeaderTestProfile {
        @Override
        public Map<String, String> getConfigOverrides() {
            return Map.of(
                    "elicit.auth.header", HEADER,
                    "elicit.authorization.mode", "DATABASE",
                    "quarkus.http.proxy.trusted-proxies", "10.9.9.9");
        }
    }
}
