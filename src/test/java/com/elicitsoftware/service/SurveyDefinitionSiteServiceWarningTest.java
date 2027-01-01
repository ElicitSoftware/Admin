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

import com.elicitsoftware.model.Survey;
import com.elicitsoftware.test.PostgresTestResource;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * UC-018 BR-207 (with UC-014 A6 and UC-017 A9): a definition whose report and post-survey action
 * addresses name a site service this console has not mapped is applied, the service is named with
 * the setting that maps it, and the rows carry only the name (UC-005 BR-206). The test
 * configuration maps {@code mapped-test} and nothing else.
 */
@QuarkusTest
@QuarkusTestResource(PostgresTestResource.class)
class SurveyDefinitionSiteServiceWarningTest {

    private static final String UNMAPPED = "Site service 'fhhs-unmapped' is not mapped on this console: set"
            + " survey.services.fhhs-unmapped.url (SURVEY_SERVICES_FHHS_UNMAPPED_URL) on every module that calls it,"
            + " Admin and Survey for a report and Survey for a post-survey action";

    @Inject
    SurveyDefinitionApplyService applyService;

    @Inject
    SurveyDefinitionImportService importService;

    @Inject
    SurveyDefinitionUpdateService updateService;

    @Inject
    SurveyDefinitionExportService exportService;

    @Inject
    EntityManager em;

    private Survey newSurvey(String name) {
        return QuarkusTransaction.requiringNew().call(() -> {
            Survey survey = new Survey();
            survey.name = name;
            survey.displayOrder = 1000 + (int) (Math.random() * 100000);
            survey.title = "Title " + name;
            survey.persist();
            return survey;
        });
    }

    /** The survey's own file, with two reports and an action that name site services. */
    private String fileNamingServices(Survey survey) {
        return exportService.exportSurvey(survey.id)
                + "\nreports: 901|" + UUID.randomUUID() + "|Proband|d|{service:fhhs-unmapped}/proband/report|1"
                + "\nreports: 902|" + UUID.randomUUID() + "|Summary|d|{service:mapped-test}/summary|2"
                + "\npost_survey_actions: 903|" + UUID.randomUUID() + "|Generate|d|{service:fhhs-unmapped}/familyhistory/generate|1|POST|false"
                + "\n";
    }

    private List<String> storedReportUrls(UUID surveyKey) {
        return em.createNativeQuery("SELECT r.url FROM survey.reports r JOIN survey.surveys s ON s.id = r.survey_id"
                        + " WHERE s.survey_key = ?1 ORDER BY r.display_order")
                .setParameter(1, surveyKey).getResultList().stream().map(String::valueOf).toList();
    }

    @Test
    @TestTransaction
    void br207_anImportNamingAnUnmappedServiceSucceedsAndNamesItOnce() {
        Survey source = newSurvey("SiteServiceImport");
        UUID freshKey = UUID.randomUUID();
        String file = fileNamingServices(source)
                .replace(source.surveyKey.toString(), freshKey.toString())
                .replace("SiteServiceImport", "SiteServiceImportArrived");

        SurveyDefinitionApplyService.ApplyResult result =
                applyService.apply(file.getBytes(StandardCharsets.UTF_8), "site-services.esurvey");

        assertTrue(result.success(), () -> "apply failed: " + result.message());
        assertEquals(SurveyDefinitionApplyService.ApplyResult.Action.IMPORT, result.action());
        SurveyDefinitionImportService.ImportResult detail = (SurveyDefinitionImportService.ImportResult) result.detail();
        assertEquals(List.of(UNMAPPED), detail.getWarnings(), "the mapped service adds nothing");
        assertEquals(List.of("{service:fhhs-unmapped}/proband/report", "{service:mapped-test}/summary"),
                storedReportUrls(freshKey), "the rows carry only the name, never a resolved address");
    }

    @Test
    @TestTransaction
    void br207_anUpdateNamingAnUnmappedServiceSucceedsAndNamesIt() {
        Survey survey = newSurvey("SiteServiceUpdate");
        String file = fileNamingServices(survey);

        SurveyDefinitionUpdateService.UpdateResult result = updateService.updateFromFile(
                new ByteArrayInputStream(file.getBytes(StandardCharsets.UTF_8)), "site-services.esurvey", survey.id);

        assertTrue(result.isSuccess(), () -> "update failed: " + result.getErrors());
        assertEquals(List.of(UNMAPPED), result.getWarnings());
        assertEquals(List.of("{service:fhhs-unmapped}/proband/report", "{service:mapped-test}/summary"),
                storedReportUrls(survey.surveyKey));
    }

    @Test
    @TestTransaction
    void br207_aMalformedReferenceIsNamedNotRefused() {
        Survey source = newSurvey("SiteServiceMalformed");
        UUID freshKey = UUID.randomUUID();
        String file = exportService.exportSurvey(source.id)
                .replace(source.surveyKey.toString(), freshKey.toString())
                .replace("SiteServiceMalformed", "SiteServiceMalformedArrived")
                + "\nreports: 901|" + UUID.randomUUID() + "|Proband|d|{service:FHHS}/proband/report|1\n";

        SurveyDefinitionImportService.ImportResult result = importService.importFromFile(
                new ByteArrayInputStream(file.getBytes(StandardCharsets.UTF_8)), "malformed.esurvey");

        assertTrue(result.isSuccess(), () -> "import failed: " + result.getErrors());
        assertEquals(List.of("The address {service:FHHS}/proband/report names a site service in a form that is not"
                + " understood: write {service:<name>} followed by nothing or a path beginning with /"), result.getWarnings());
    }

    @Test
    @TestTransaction
    void br207_aDefinitionWhoseServicesAreAllMappedWarnsOfNothing() {
        Survey survey = newSurvey("SiteServiceMapped");
        String file = exportService.exportSurvey(survey.id)
                + "\nreports: 901|" + UUID.randomUUID() + "|Summary|d|{service:mapped-test}/summary|1\n";

        SurveyDefinitionUpdateService.UpdateResult result = updateService.updateFromFile(
                new ByteArrayInputStream(file.getBytes(StandardCharsets.UTF_8)), "mapped.esurvey", survey.id);

        assertTrue(result.isSuccess(), () -> "update failed: " + result.getErrors());
        assertEquals(List.of(), result.getWarnings());
    }
}
