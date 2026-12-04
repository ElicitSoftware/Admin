package com.elicitsoftware.diagnostics;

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

import static org.junit.jupiter.api.Assertions.assertTrue;

/** UC-033 BR-198: with the header named and the shipped trust list, the overview lists a warning. */
@QuarkusTest
@TestProfile(ProxyHeaderTestProfile.class)
@QuarkusTestResource(PostgresTestResource.class)
class ProxyHeaderSetupWarningTest {

    @Inject
    SetupWarnings setupWarnings;

    @Test
    void aBroadTrustListIsAnOutstandingItem() {
        assertTrue(setupWarnings.warnings().stream()
                        .anyMatch(w -> w.text().contains("ELICIT_AUTH_HEADER") && w.text().contains("ELICIT_TRUSTED_PROXIES")),
                "expected the trust-list warning among " + setupWarnings.warnings());
    }
}
