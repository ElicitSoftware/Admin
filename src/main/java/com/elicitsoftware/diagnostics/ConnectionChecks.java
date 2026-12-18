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

import com.elicitsoftware.admin.i18n.Translations;
import com.elicitsoftware.service.ReportingService;
import com.elicitsoftware.service.SiteServices;
import com.elicitsoftware.model.PostSurveyAction;
import com.elicitsoftware.model.ReportDefinition;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigProvider;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Bounded, harmless probes of every outbound dependency (UC-025).
 * <p>
 * Web targets get one read-only GET with redirects disabled; a post-survey action is never
 * invoked and no report is generated (BR-096). No probe carries a credential, and never the
 * service token: a platform service that answers 401 or 503 without it is reachable (UC-025 A4). Socket targets are connected to and closed.
 * Every probe gives up after {@link #TIMEOUT} (BR-097, NFR-012). Targets are read from the
 * same stored rows and configuration the runtime uses (BR-098).
 */
@ApplicationScoped
public class ConnectionChecks {

    /** The bound on every probe. */
    public static final Duration TIMEOUT = Duration.ofSeconds(5);

    static final String DISCOVERY_SUFFIX = ".well-known/openid-configuration";

    /** How a target is probed. */
    public enum Kind {
        /** GET the OIDC discovery document and expect an issuer. */
        OIDC_DISCOVERY,
        /** GET the address; any HTTP answer counts as reachable. */
        HTTP,
        /** Open a TCP connection to host:port. */
        TCP
    }

    /**
     * One outbound dependency.
     *
     * @param group   what kind of dependency ("Identity provider", "Report service", ...)
     * @param name    the row or setting it came from
     * @param address the address as configured or stored
     * @param kind    how it is probed
     */
    public record Target(String group, String name, String address, Kind kind) {
    }

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(TIMEOUT)
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    /**
     * Resolves an address that names a site service through this console's mapping (UC-025
     * BR-208). Not a bean: it reads the configuration at every call.
     */
    SiteServices siteServices = new SiteServices();

    /** Creates the bean; CDI manages its lifecycle. */
    public ConnectionChecks() {
        // CDI managed bean
    }

    /**
     * Every target this deployment knows, in display order.
     *
     * @return the identity provider, the Survey application, the reports, the post-survey actions,
     *         the mail relay and the telemetry collector, each only where configured or stored
     */
    @Transactional
    public List<Target> targets() {
        Config config = ConfigProvider.getConfig();
        List<Target> targets = new ArrayList<>();

        value(config, "quarkus.oidc.auth-server-url").ifPresent(url ->
                targets.add(new Target(Translations.get("systemConnectionsView.group.identityProvider"), "quarkus.oidc.auth-server-url", url, Kind.OIDC_DISCOVERY)));

        // The Survey application, which a survey definition apply asks to rebuild its reporting
        // schema (UC-018 step 7). Probed at its root: the endpoint itself only takes POST.
        boolean etlBuild = config.getOptionalValue("elicit.survey.etl-build.enabled", Boolean.class).orElse(true);
        if (etlBuild) {
            value(config, "elicit.survey.url").ifPresent(url ->
                    targets.add(new Target(Translations.get("systemConnectionsView.group.surveyApplication"),
                            Translations.get("systemConnectionsView.source.surveyUrl"), url, Kind.HTTP)));
        }

        String surveyUrl = value(config, "elicit.survey.url").orElse(null);
        for (ReportDefinition report : ReportDefinition.<ReportDefinition>listAll()) {
            if (report.url != null && !report.url.isBlank()) {
                String survey = report.survey != null ? report.survey.name : "?";
                targets.add(new Target(Translations.get("systemConnectionsView.group.reportService"), report.name + " (" + survey + ")",
                        reportAddress(surveyUrl, report.url, siteServices), Kind.HTTP));
            }
        }
        for (PostSurveyAction action : PostSurveyAction.<PostSurveyAction>listAll()) {
            if (action.url != null && !action.url.isBlank()) {
                String survey = action.survey != null ? action.survey.name : "?";
                targets.add(new Target(Translations.get("systemConnectionsView.group.postSurveyAction"), action.name + " (" + survey + ")",
                        siteAddress(action.url, siteServices).orElse(action.url), Kind.HTTP));
            }
        }

        boolean mailMock = config.getOptionalValue("quarkus.mailer.mock", Boolean.class).orElse(false);
        if (!mailMock) {
            String host = value(config, "quarkus.mailer.host").orElse("localhost");
            int port = config.getOptionalValue("quarkus.mailer.port", Integer.class).orElse(25);
            targets.add(new Target(Translations.get("systemConnectionsView.group.mailRelay"), "quarkus.mailer.host/port", host + ":" + port, Kind.TCP));
        }

        Optional<String> otlp = value(config, "quarkus.otel.exporter.otlp.endpoint")
                .or(() -> value(config, "quarkus.otel.exporter.otlp.traces.endpoint"));
        otlp.ifPresent(endpoint -> targets.add(new Target(Translations.get("systemConnectionsView.group.telemetryCollector"),
                "quarkus.otel.exporter.otlp.endpoint", endpoint, Kind.TCP)));
        return targets;
    }

    /**
     * The address a report is called at (UC-025 BR-098): an absolute address as stored, a path
     * resolved under the Survey address exactly as the runtime resolves it (UC-005 BR-023). An
     * address that cannot be resolved is returned as stored, and the probe reports why it fails.
     */
    static String reportAddress(String surveyUrl, String reportUrl) {
        return reportAddress(surveyUrl, reportUrl, new SiteServices());
    }

    /**
     * As {@link #reportAddress(String, String)}, with an address that names a site service
     * resolved through {@code siteServices} (UC-025 BR-208) and returned as stored when it cannot be.
     */
    static String reportAddress(String surveyUrl, String reportUrl, SiteServices siteServices) {
        Optional<String> site = siteAddress(reportUrl, siteServices);
        if (site.isPresent()) {
            return site.get();
        }
        if (SiteServices.namesService(reportUrl) || surveyUrl == null) {
            return reportUrl;
        }
        try {
            return ReportingService.resolveReportUri(surveyUrl, reportUrl).toString();
        } catch (URISyntaxException | RuntimeException e) {
            return reportUrl;
        }
    }

    /**
     * Where an address that names a site service is called (UC-025 BR-208): the mapped address
     * followed by the rest of the stored one.
     *
     * @return the resolved address; empty for an address that names no site service, or one this
     *         console cannot resolve, which is then shown as stored and not probed
     */
    static Optional<String> siteAddress(String address, SiteServices siteServices) {
        try {
            return siteServices.resolve(address);
        } catch (SiteServices.UnresolvedException e) {
            return Optional.empty();
        }
    }

    /**
     * Probes one target within {@link #TIMEOUT}.
     *
     * @param target the dependency to probe
     * @return the outcome; a timeout, an I/O failure or an interruption is reported as down, never thrown
     */
    public CheckResult check(Target target) {
        long start = System.nanoTime();
        if (target.kind() == Kind.HTTP && SiteServices.namesService(target.address())) {
            // UC-025 A5: still a site-service reference, so this console cannot resolve it; the
            // reason names the setting, and nothing is sent.
            try {
                siteServices.resolve(target.address());
            } catch (SiteServices.UnresolvedException e) {
                return CheckResult.unknown(target.name(), e.describe());
            }
        }
        try {
            return switch (target.kind()) {
                case OIDC_DISCOVERY -> discovery(target, start);
                case HTTP -> http(target, start);
                case TCP -> tcp(target, start);
            };
        } catch (HttpTimeoutException e) {
            return CheckResult.down(target.name(), Translations.get("systemConnectionsView.result.timedOut",
                    Long.toString(TIMEOUT.toSeconds())), elapsed(start));
        } catch (IOException | RuntimeException e) {
            return CheckResult.down(target.name(), reason(e), elapsed(start));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return CheckResult.down(target.name(), Translations.get("systemConnectionsView.result.interrupted"), elapsed(start));
        }
    }

    /**
     * Probes every target, one after another.
     *
     * @return one result per target, in the order of {@link #targets()}
     */
    public List<CheckResult> checkAll() {
        return targets().stream().map(this::check).toList();
    }

    private CheckResult discovery(Target target, long start) throws IOException, InterruptedException {
        String base = target.address().endsWith("/") ? target.address() : target.address() + "/";
        URI uri = URI.create(base + DISCOVERY_SUFFIX);
        HttpResponse<String> response = client.send(get(uri), HttpResponse.BodyHandlers.ofString());
        long ms = elapsed(start);
        if (response.statusCode() == HttpURLConnection.HTTP_OK && response.body().contains("\"issuer\"")) {
            return CheckResult.up(target.name(), Translations.get("systemConnectionsView.result.discoveryServed", uri.toString()), ms);
        }
        return CheckResult.down(target.name(), Translations.get("systemConnectionsView.result.notDiscovery",
                Integer.toString(response.statusCode()), uri.toString()), ms);
    }

    private CheckResult http(Target target, long start) throws IOException, InterruptedException {
        URI uri = URI.create(target.address());
        HttpResponse<Void> response = client.send(get(uri), HttpResponse.BodyHandlers.discarding());
        long ms = elapsed(start);
        int status = response.statusCode();
        if (status == HttpURLConnection.HTTP_FORBIDDEN) {
            return CheckResult.up(target.name(), Translations.get("systemConnectionsView.result.reachableForbidden"), ms);
        }
        return CheckResult.up(target.name(), Translations.get("systemConnectionsView.result.reachable", Integer.toString(status)), ms);
    }

    private static CheckResult tcp(Target target, long start) throws IOException {
        URI uri = target.address().contains("://") ? URI.create(target.address()) : URI.create("tcp://" + target.address());
        String host = uri.getHost();
        int port = uri.getPort();
        if (host == null || port < 0) {
            return CheckResult.unknown(target.name(), Translations.get("systemConnectionsView.result.noHostPort", target.address()));
        }
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), (int) TIMEOUT.toMillis());
        }
        return CheckResult.up(target.name(), Translations.get("systemConnectionsView.result.connected", host, Integer.toString(port)),
                elapsed(start));
    }

    private static HttpRequest get(URI uri) {
        return HttpRequest.newBuilder(uri).GET().timeout(TIMEOUT).build();
    }

    private static long elapsed(long start) {
        return (System.nanoTime() - start) / 1_000_000;
    }

    private static String reason(Exception e) {
        if (e instanceof java.net.SocketTimeoutException) {
            return Translations.get("systemConnectionsView.result.timedOut", String.valueOf(TIMEOUT.toSeconds()));
        }
        String message = e.getMessage();
        return message == null || message.isBlank() ? e.getClass().getSimpleName() : message;
    }

    private static Optional<String> value(Config config, String property) {
        try {
            return config.getOptionalValue(property, String.class).filter(v -> !v.isBlank());
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }
}
