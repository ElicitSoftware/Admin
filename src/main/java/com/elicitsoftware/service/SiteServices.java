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

import com.elicitsoftware.admin.i18n.Translations;
import org.eclipse.microprofile.config.ConfigProvider;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolves a definition address that names a site service (UC-005 BR-206; umbrella UC-020
 * BR-010): {@code {service:fhhs}/proband/report} is called at the address this console maps
 * {@code fhhs} to, {@code elicit.services.fhhs.url} (environment variable
 * {@code ELICIT_SERVICES_FHHS_URL}), followed by the rest of the address.
 * <p>
 * The mapping is read at every resolution, through MicroProfile Config by default, so a service
 * mapped after an apply is found without one. An address that does not begin with
 * {@link #PREFIX} is not this class's business: a full address and a Survey path are resolved as
 * before ({@link ReportingService#resolveReportUri(String, String)}).
 * <p>
 * The mapped value is never put in a message: it is configuration and may be wrong in a way that
 * carries a secret (user information). Messages name the service, the setting and the variable.
 */
public final class SiteServices {

    /** How an address that names a site service begins. */
    public static final String PREFIX = "{service:";

    /** A reference at the start of an address, then nothing or a path. */
    private static final Pattern REFERENCE = Pattern.compile("\\{service:([a-z][a-z0-9-]{0,62})\\}(/.*)?", Pattern.DOTALL);

    /** What the console shows as the form of a reference. */
    static final String FORM = "{service:<name>}";

    private final Function<String, Optional<String>> lookup;

    /** Reads each mapping from this application's configuration when it is needed. */
    public SiteServices() {
        this(property -> ConfigProvider.getConfig().getOptionalValue(property, String.class));
    }

    /**
     * Reads each mapping through {@code lookup}, which is given the setting's name
     * ({@code elicit.services.<name>.url}) and answers its value, if any. For tests.
     *
     * @param lookup the setting's value by name
     */
    public SiteServices(Function<String, Optional<String>> lookup) {
        this.lookup = lookup;
    }

    /**
     * A reference to a site service, read from the start of an address.
     *
     * @param name the service's name
     * @param rest what follows the reference: empty, or a path beginning with {@code /}
     */
    public record Reference(String name, String rest) {

        /** @return {@code elicit.services.<name>.url} */
        public String setting() {
            return SiteServices.setting(name);
        }

        /** @return {@code ELICIT_SERVICES_<NAME>_URL} */
        public String variable() {
            return SiteServices.variable(name);
        }
    }

    /** Why an address that names a site service cannot be called. */
    public enum Problem {
        /** The address begins <code>{service:</code> but is not a reference followed by a path. */
        MALFORMED,
        /** This console has no mapping for the name. */
        UNMAPPED,
        /** The mapping is not an absolute http(s) address with a host and nothing after the path. */
        BAD_MAPPING
    }

    /**
     * Thrown instead of resolving an address that names a site service this console cannot
     * call. The call is never made (UC-005 BR-206). The message is English, for the log; what a
     * person reads is {@link #describe()}.
     */
    public static final class UnresolvedException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        private final Problem problem;
        private final String name;

        UnresolvedException(Problem problem, String name) {
            super(englishMessage(problem, name));
            this.problem = problem;
            this.name = name;
        }

        /** @return why the address cannot be called */
        public Problem problem() {
            return problem;
        }

        /** @return the service's name, or null for a malformed reference */
        public String name() {
            return name;
        }

        /**
         * The reason, translated, for a report's error block or the Connections screen. It names
         * the service, the setting and the variable, never the mapped value or the address.
         *
         * @return the translated reason
         */
        public String describe() {
            return switch (problem) {
                case MALFORMED -> Translations.get("siteServices.malformed", FORM);
                case UNMAPPED -> Translations.get("siteServices.unmapped", name, setting(name), variable(name));
                case BAD_MAPPING -> Translations.get("siteServices.badMapping", name, setting(name), variable(name));
            };
        }

        private static String englishMessage(Problem problem, String name) {
            return switch (problem) {
                case MALFORMED -> "The address names a site service in a form that is not understood: write " + FORM
                        + " followed by nothing or a path beginning with /";
                case UNMAPPED -> "Site service '" + name + "' is not mapped: set " + setting(name) + " (" + variable(name) + ")";
                case BAD_MAPPING -> "Site service '" + name + "' is mapped wrongly: " + setting(name) + " (" + variable(name)
                        + ") must be an absolute http or https address with a host and no user information, query or fragment";
            };
        }
    }

    /**
     * Whether an address names a site service, well formed or not.
     *
     * @param address a report's or post-survey action's address, or null
     * @return true when it begins <code>{service:</code>
     */
    public static boolean namesService(String address) {
        return address != null && address.startsWith(PREFIX);
    }

    /**
     * The site-service reference at the start of an address.
     *
     * @param address a report's or post-survey action's address, or null
     * @return the reference, or empty for an address that does not name a site service
     * @throws UnresolvedException ({@link Problem#MALFORMED}) for an address that begins
     *                             <code>{service:</code> in any other form
     */
    public static Optional<Reference> reference(String address) {
        if (!namesService(address)) {
            return Optional.empty();
        }
        Matcher matcher = REFERENCE.matcher(address);
        if (!matcher.matches()) {
            throw new UnresolvedException(Problem.MALFORMED, null);
        }
        return Optional.of(new Reference(matcher.group(1), matcher.group(2) == null ? "" : matcher.group(2)));
    }

    /**
     * The address a reference is called at: the mapped value without a trailing {@code /},
     * followed by the rest of the definition's address, as written. The result is text, since a
     * post-survey action's rest may carry placeholders that are not yet a valid URI.
     *
     * @param reference the reference read from a definition's address
     * @return the address to call
     * @throws UnresolvedException when the name is not mapped, or is mapped to something other
     *                             than an absolute http or https address with a host and no user
     *                             information, query or fragment
     */
    public String resolve(Reference reference) {
        String mapped = mapping(reference.name())
                .orElseThrow(() -> new UnresolvedException(Problem.UNMAPPED, reference.name()));
        if (!acceptable(mapped)) {
            throw new UnresolvedException(Problem.BAD_MAPPING, reference.name());
        }
        String base = mapped;
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base + reference.rest();
    }

    /**
     * Resolves an address if it names a site service.
     *
     * @param address a report's or post-survey action's address, or null
     * @return the address to call, or empty for an address that does not name a site service
     * @throws UnresolvedException when it names one this console cannot call
     */
    public Optional<String> resolve(String address) {
        return reference(address).map(this::resolve);
    }

    /**
     * What an apply reports about a definition's addresses (UC-018 BR-207): one translated line
     * per site service this console cannot call, each named once, and one per malformed address,
     * in the order the addresses come. Addresses that do not name a site service, and services
     * that resolve, add nothing.
     *
     * @param addresses the report and post-survey action addresses of the applied definition
     * @return the lines, empty when every named service resolves
     */
    public List<String> applyWarnings(Collection<String> addresses) {
        Set<String> seen = new LinkedHashSet<>();
        List<String> lines = new ArrayList<>();
        for (String address : addresses) {
            if (!namesService(address)) {
                continue;
            }
            try {
                resolve(address);
            } catch (UnresolvedException e) {
                String key = e.problem() == Problem.MALFORMED ? "address:" + address : "name:" + e.name();
                if (!seen.add(key)) {
                    continue;
                }
                lines.add(switch (e.problem()) {
                    case MALFORMED -> Translations.get("siteServices.malformedAtApply", address, FORM);
                    case UNMAPPED -> Translations.get("siteServices.unmappedAtApply", e.name(), setting(e.name()), variable(e.name()));
                    case BAD_MAPPING -> e.describe();
                });
            }
        }
        return lines;
    }

    /**
     * The setting that maps a site service.
     *
     * @param name the service's name
     * @return {@code elicit.services.<name>.url}
     */
    public static String setting(String name) {
        return "elicit.services." + name + ".url";
    }

    /**
     * The environment variable that maps a site service: the name upper-cased with each hyphen
     * as {@code _}, which is how MicroProfile Config finds {@link #setting(String)} in the
     * environment.
     *
     * @param name the service's name
     * @return {@code ELICIT_SERVICES_<NAME>_URL}
     */
    public static String variable(String name) {
        return "ELICIT_SERVICES_" + name.toUpperCase(Locale.ROOT).replace('-', '_') + "_URL";
    }

    /** The mapped value, trimmed; empty when it is not set or blank. */
    private Optional<String> mapping(String name) {
        Optional<String> value;
        try {
            value = lookup.apply(setting(name));
        } catch (RuntimeException e) {
            value = Optional.empty();
        }
        return value.map(String::trim).filter(v -> !v.isEmpty());
    }

    /** An absolute http or https address with a host, and no user information, query or fragment. */
    static boolean acceptable(String mapped) {
        URI uri;
        try {
            uri = new URI(mapped);
        } catch (URISyntaxException e) {
            return false;
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        return (scheme.equals("http") || scheme.equals("https"))
                && uri.getHost() != null && !uri.getHost().isEmpty()
                && uri.getRawUserInfo() == null
                && uri.getRawQuery() == null
                && uri.getRawFragment() == null;
    }
}
