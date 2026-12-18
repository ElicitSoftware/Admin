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

import com.elicitsoftware.model.ReportDefinition;
import com.elicitsoftware.report.ReportResponse;
import com.elicitsoftware.security.ServiceToken;
import com.elicitsoftware.test.PostgresTestResource;
import com.elicitsoftware.test.ScriptedEntityManager;
import com.sun.net.httpserver.HttpServer;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * UC-005: Generate and Download a Subject Report — a report whose address names a site service
 * (BR-206; umbrella UC-020 BR-010) over real HTTP against a local stand-in: called at the mapped
 * address with the service token (UC-018 BR-160) though its origin is not listed as trusted, and
 * not called at all when the name is unmapped, wrongly mapped or malformed (A2).
 */
@QuarkusTest
@QuarkusTestResource(PostgresTestResource.class)
class ReportingServiceSiteServiceTest {

    private static final String TOKEN = "report-test-service-token-0123456789abcdef";
    private static final String REPORT = "{\"title\":\"Summary\",\"innerHTML\":\"<p>ok</p>\"}";

    private static HttpServer server;
    private static final List<String> paths = Collections.synchronizedList(new ArrayList<>());
    private static final List<String> authorizations = Collections.synchronizedList(new ArrayList<>());

    @BeforeAll
    static void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            paths.add(exchange.getRequestURI().getPath());
            authorizations.add(String.valueOf(exchange.getRequestHeaders().getFirst("Authorization")));
            exchange.getRequestBody().readAllBytes();
            byte[] bytes = REPORT.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.start();
    }

    @AfterAll
    static void stop() {
        server.stop(0);
    }

    @BeforeEach
    void reset() {
        paths.clear();
        authorizations.clear();
    }

    private static String origin() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    /** Survey elsewhere, nothing listed as trusted, and the stand-in mapped as {@code fhhs}. */
    private static ReportingService service(String token, Map<String, String> mappings) {
        ReportingService service = new ReportingService();
        service.em = new ScriptedEntityManager(call -> List.of()).entityManager();
        service.surveyUrl = "http://127.0.0.1:9/elicit";
        service.serviceToken = new ServiceToken(Optional.ofNullable(token), Optional.empty(), service.surveyUrl);
        service.siteServices = new SiteServices(setting -> Optional.ofNullable(mappings.get(setting)));
        return service;
    }

    private static Map<String, String> fhhsMapped(String suffix) {
        Map<String, String> mappings = new HashMap<>();
        mappings.put("elicit.services.fhhs.url", origin() + suffix);
        return mappings;
    }

    private static ReportResponse call(ReportingService service, String url) {
        ReportDefinition report = new ReportDefinition();
        report.name = "Proband";
        report.url = url;
        return service.callReport(report, 17);
    }

    @Test
    void br206_aMappedServiceIsCalledAtItsMappedAddressWithTheToken() {
        ReportResponse response = call(service(TOKEN, fhhsMapped("/fhhs/")), "{service:fhhs}/proband/report");

        assertEquals("Summary", response.title);
        assertEquals(List.of("/fhhs/proband/report"), paths, "the path prefix is kept and the slash not doubled");
        assertEquals(List.of("Bearer " + TOKEN), authorizations,
                "a mapped service is configuration, so it gets the token without a trusted origin (UC-018 BR-160)");
    }

    @Test
    void br206_anUnmappedServiceIsNotCalledAndItsBlockNamesTheSetting() {
        ReportResponse response = call(service(TOKEN, Map.of()), "{service:fhhs}/proband/report");

        assertTrue(paths.isEmpty(), "nothing is sent");
        String reason = "Site service 'fhhs' is not mapped: set elicit.services.fhhs.url (ELICIT_SERVICES_FHHS_URL)";
        assertEquals("Error - Proband", response.title);
        assertEquals("Report Generation Error - Service: Proband - Error: " + reason, response.pdf.content[0].text);
        assertTrue(response.innerHTML.contains(reason), response.innerHTML);
    }

    @Test
    void br206_aWronglyMappedServiceIsNotCalledAndTheValueIsNotShown() {
        Map<String, String> mappings = Map.of("elicit.services.fhhs.url", "http://user:secret@127.0.0.1:1/");
        ReportResponse response = call(service(TOKEN, mappings), "{service:fhhs}/proband/report");

        assertTrue(paths.isEmpty(), "nothing is sent");
        assertTrue(response.pdf.content[0].text.contains("Site service 'fhhs' is mapped wrongly"), response.pdf.content[0].text);
        assertFalse(response.innerHTML.contains("secret"));
    }

    @Test
    void br206_aMalformedReferenceIsRefused() {
        ReportResponse response = call(service(TOKEN, fhhsMapped("")), "{service:fhhs}proband/report");

        assertTrue(paths.isEmpty(), "nothing is sent");
        assertTrue(response.pdf.content[0].text.contains("names a site service in a form that is not understood"),
                response.pdf.content[0].text);
    }

    @Test
    void br161_aMappedServiceIsNotCalledWithoutAToken() {
        ReportResponse response = call(service(null, fhhsMapped("")), "{service:fhhs}/proband/report");

        assertTrue(paths.isEmpty(), "no request leaves without the token");
        assertTrue(response.pdf.content[0].text.contains("service token not configured"), response.pdf.content[0].text);
    }

    @Test
    void br023_aFullAddressAtAnUntrustedOriginIsStillCalledWithoutTheToken() {
        ReportResponse response = call(service(TOKEN, fhhsMapped("")), origin() + "/proband/report");

        assertEquals("Summary", response.title);
        assertEquals(List.of("null"), authorizations, "mapping a service does not trust its origin for full addresses");
    }
}
