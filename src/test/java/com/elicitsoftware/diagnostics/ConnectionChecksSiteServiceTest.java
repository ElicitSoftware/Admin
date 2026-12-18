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

import com.elicitsoftware.diagnostics.ConnectionChecks.Kind;
import com.elicitsoftware.diagnostics.ConnectionChecks.Target;
import com.elicitsoftware.service.SiteServices;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * UC-025: Check Connections — an address that names a site service (UC-005 BR-206) is shown and
 * probed where this console's mapping sends it (BR-208), and one it cannot resolve is not probed;
 * its result names the setting (A5).
 */
class ConnectionChecksSiteServiceTest {

    private static final SiteServices FHHS_MAPPED = new SiteServices(setting -> Optional.ofNullable(
            Map.of("elicit.services.fhhs.url", "http://elicit-fhhs:8080/").get(setting)));

    @Test
    void br208_aMappedServiceIsShownAtItsResolvedAddress() {
        assertEquals("http://elicit-fhhs:8080/proband/report",
                ConnectionChecks.reportAddress("http://survey:8080", "{service:fhhs}/proband/report", FHHS_MAPPED));
        assertEquals(Optional.of("http://elicit-fhhs:8080/familyhistory/generate"),
                ConnectionChecks.siteAddress("{service:fhhs}/familyhistory/generate", FHHS_MAPPED), "a post-survey action");
        assertEquals("http://survey:8080/api/reports/respondent-summary",
                ConnectionChecks.reportAddress("http://survey:8080", "/api/reports/respondent-summary", FHHS_MAPPED),
                "a Survey path is resolved as before");
    }

    @Test
    void br208_anUnresolvedServiceIsShownAsStoredAndNeverUnderSurvey() {
        assertEquals("{service:other}/proband/report",
                ConnectionChecks.reportAddress("http://survey:8080", "{service:other}/proband/report", FHHS_MAPPED));
        assertEquals(Optional.empty(), ConnectionChecks.siteAddress("{service:other}/x", FHHS_MAPPED));
        assertEquals(Optional.empty(), ConnectionChecks.siteAddress("http://fhhs:8080/x", FHHS_MAPPED));
    }

    @Test
    void a5_anUnmappedServiceIsNotProbedAndItsResultNamesTheSetting() {
        ConnectionChecks checks = new ConnectionChecks();
        checks.siteServices = FHHS_MAPPED;

        CheckResult result = checks.check(new Target("Report service", "Proband (FHHS)", "{service:other}/proband/report", Kind.HTTP));

        assertEquals(CheckResult.Status.UNKNOWN, result.status());
        assertEquals("Site service 'other' is not mapped: set elicit.services.other.url (ELICIT_SERVICES_OTHER_URL)",
                result.detail());
    }

    @Test
    void a5_aMalformedReferenceIsNotProbed() {
        ConnectionChecks checks = new ConnectionChecks();
        checks.siteServices = FHHS_MAPPED;

        CheckResult result = checks.check(new Target("Post-survey action", "Generate (FHHS)", "{service:fhhs}generate", Kind.HTTP));

        assertEquals(CheckResult.Status.UNKNOWN, result.status());
        assertEquals("The address names a site service in a form that is not understood: write {service:<name>}"
                + " followed by nothing or a path beginning with /", result.detail());
    }
}
