package com.elicitsoftware.service;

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

import io.smallrye.config.EnvConfigSource;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * UC-005 BR-206 (umbrella UC-020 BR-010): an address that names a site service is resolved
 * through {@code survey.services.<name>.url}; and UC-018 BR-207: what an apply says about the
 * ones that cannot be.
 */
class SiteServicesTest {

    private static SiteServices mapping(Map<String, String> settings) {
        return new SiteServices(setting -> Optional.ofNullable(settings.get(setting)));
    }

    // --- BR-206: the form ------------------------------------------------------------------------

    @Test
    void br206_aReferenceIsANameAtTheStartFollowedByNothingOrAPath() {
        assertEquals(Optional.of(new SiteServices.Reference("fhhs", "/proband/report")),
                SiteServices.reference("{service:fhhs}/proband/report"));
        assertEquals(Optional.of(new SiteServices.Reference("fhhs-2", "")), SiteServices.reference("{service:fhhs-2}"));
        assertEquals(Optional.empty(), SiteServices.reference("http://fhhs:8080/proband/report"));
        assertEquals(Optional.empty(), SiteServices.reference("/api/reports/respondent-summary"));
        assertEquals(Optional.empty(), SiteServices.reference(null));
    }

    @Test
    void br206_anAddressBeginningServiceInAnyOtherFormIsMalformed() {
        for (String address : List.of("{service:FHHS}/x", "{service:1fhhs}/x", "{service:fhhs}x", "{service:fhhs}?a=b",
                "{service:}/x", "{service:fhhs/x", "{service:fh_hs}/x", "{service:" + "a".repeat(64) + "}/x")) {
            SiteServices.UnresolvedException e = assertThrows(SiteServices.UnresolvedException.class,
                    () -> SiteServices.reference(address), address);
            assertEquals(SiteServices.Problem.MALFORMED, e.problem(), address);
        }
        assertTrue(SiteServices.reference("{service:" + "a".repeat(63) + "}/x").isPresent(), "63 characters is the most");
    }

    @Test
    void br206_theSettingAndVariableFollowTheName() {
        assertEquals("survey.services.fhhs-reports.url", SiteServices.setting("fhhs-reports"));
        assertEquals("SURVEY_SERVICES_FHHS_REPORTS_URL", SiteServices.variable("fhhs-reports"));
    }

    /** BR-206: the environment variable maps the setting as MicroProfile Config reads it. */
    @Test
    void br206_theEnvironmentVariableIsTheOneMicroProfileConfigReads() {
        EnvConfigSource environment = new EnvConfigSource(
                Map.of(SiteServices.variable("fhhs-reports"), "http://reports:8080"), 300);
        assertEquals("http://reports:8080", environment.getValue(SiteServices.setting("fhhs-reports")));
        SiteServices fromEnvironment = new SiteServices(name -> Optional.ofNullable(environment.getValue(name)));
        assertEquals(Optional.of("http://reports:8080/r"), fromEnvironment.resolve("{service:fhhs-reports}/r"));
    }

    // --- BR-206: the resolution ------------------------------------------------------------------

    @Test
    void br206_theMappedAddressWithoutItsTrailingSlashIsFollowedByTheRest() {
        SiteServices services = mapping(Map.of(
                "survey.services.fhhs.url", " http://elicit-fhhs:8080/ ",
                "survey.services.prefixed.url", "https://reports.example.org/fhhs//"));

        assertEquals(Optional.of("http://elicit-fhhs:8080/proband/report"), services.resolve("{service:fhhs}/proband/report"));
        assertEquals(Optional.of("https://reports.example.org/fhhs/proband/report"),
                services.resolve("{service:prefixed}/proband/report"));
        assertEquals(Optional.of("http://elicit-fhhs:8080"), services.resolve("{service:fhhs}"));
        assertEquals(Optional.of("http://elicit-fhhs:8080/familyhistory/generate/{respondentId}"),
                services.resolve("{service:fhhs}/familyhistory/generate/{respondentId}"), "the rest is kept as written");
        assertEquals(Optional.empty(), services.resolve("http://elsewhere/report"), "a full address is not this class's");
    }

    @Test
    void br206_anUnmappedOrBlankNameIsNotResolved() {
        SiteServices services = mapping(Map.of("survey.services.blank.url", "  "));
        for (String name : List.of("fhhs", "blank")) {
            SiteServices.UnresolvedException e = assertThrows(SiteServices.UnresolvedException.class,
                    () -> services.resolve("{service:" + name + "}/x"));
            assertEquals(SiteServices.Problem.UNMAPPED, e.problem());
            assertEquals(name, e.name());
        }
    }

    @Test
    void br206_aMappingThatIsNotAnAbsoluteHttpAddressWithAHostIsRefused() {
        for (String value : List.of("fhhs:8080", "/fhhs", "ftp://fhhs/x", "http://user:secret@fhhs:8080",
                "http://fhhs:8080/?a=b", "http://fhhs:8080/#top", "http:///nohost", "not a url")) {
            SiteServices services = mapping(Map.of("survey.services.fhhs.url", value));
            SiteServices.UnresolvedException e = assertThrows(SiteServices.UnresolvedException.class,
                    () -> services.resolve("{service:fhhs}/x"), value);
            assertEquals(SiteServices.Problem.BAD_MAPPING, e.problem(), value);
            assertFalse(e.getMessage().contains(value), "the mapped value is never repeated");
            assertFalse(e.describe().contains(value), "the mapped value is never repeated");
        }
    }

    @Test
    void br206_theReasonNamesTheServiceTheSettingAndTheVariable() {
        SiteServices.UnresolvedException e = assertThrows(SiteServices.UnresolvedException.class,
                () -> mapping(Map.of()).resolve("{service:fhhs}/proband/report"));
        assertEquals("Site service 'fhhs' is not mapped: set survey.services.fhhs.url (SURVEY_SERVICES_FHHS_URL)",
                e.describe());
        assertEquals(e.describe(), e.getMessage(), "the log reads the same in English");
    }

    // --- UC-018 BR-207: the apply's lines --------------------------------------------------------

    @Test
    void br207_eachServiceThatCannotBeResolvedIsNamedOnceAndTheRestAddNothing() {
        SiteServices services = mapping(Map.of(
                "survey.services.mapped.url", "http://mapped:8080",
                "survey.services.wrong.url", "mapped:8080"));

        List<String> lines = services.applyWarnings(List.of(
                "{service:fhhs}/proband/report",
                "{service:fhhs}/familyhistory/generate",
                "{service:mapped}/report",
                "http://elsewhere/report",
                "/api/reports/respondent-summary",
                "{service:wrong}/x",
                "{service:Bad}/x"));

        assertEquals(List.of(
                "Site service 'fhhs' is not mapped on this console: set survey.services.fhhs.url (SURVEY_SERVICES_FHHS_URL)"
                        + " on every module that calls it, Admin and Survey for a report and Survey for a post-survey action",
                "Site service 'wrong' is mapped wrongly: survey.services.wrong.url (SURVEY_SERVICES_WRONG_URL) must be an"
                        + " absolute http or https address with a host and no user information, query or fragment",
                "The address {service:Bad}/x names a site service in a form that is not understood: write"
                        + " {service:<name>} followed by nothing or a path beginning with /"), lines);
    }
}
