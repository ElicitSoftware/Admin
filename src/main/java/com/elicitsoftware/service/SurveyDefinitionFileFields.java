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
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Field-parsing and ID-resolution helpers shared by {@link SurveyDefinitionImportService} and
 * {@link SurveyDefinitionUpdateService} — both consume the same {@code ELICIT_SURVEY_EXPORT_V1}
 * pipe-delimited line format (see {@link SurveyDefinitionExportService}), they just differ in
 * what they do with each parsed row (always-create vs. match-and-version).
 */
final class SurveyDefinitionFileFields {

    private SurveyDefinitionFileFields() {
    }

    /**
     * Header line carrying the file's revision identifier — the exporting system's timestamp at
     * the moment the file was written (see {@link SurveyDefinitionExportService}).
     */
    static final String REVISION_HEADER = "# survey_revision:";

    /** Index of {@code url_path} on a {@code surveys:} record; optional, after content_languages. */
    static final int URL_PATH_INDEX = 12;

    /** What a survey's path is made of (Survey V027, Survey UC-001 BR-022). */
    private static final java.util.regex.Pattern URL_PATH = java.util.regex.Pattern.compile("[a-z0-9][a-z0-9_-]{0,62}");

    /**
     * Paths the Survey application serves itself, so no survey may have them (Survey UC-001
     * BR-023). The same list is in Author's validation and in Survey's V027 and V028.
     */
    static final java.util.Set<String> RESERVED_URL_PATHS = java.util.Set.of(
            "section", "report", "review", "about", "version", "logout", "login",
            "api", "brand", "q", "vaadin", "icons", "images", "themes", "connect", "error",
            "aura", "lumo", "assets");

    /**
     * The path a survey named {@code name} gets when its file carries none: the name in lower
     * case with every run of other characters as one {@code -} ("Family History Survey" gives
     * {@code family-history-survey}), {@code survey} for a name with no letter or digit, and
     * {@code -survey} appended to a reserved word.
     */
    static String urlPathSlug(String name) {
        String slug = (name == null ? "" : name).toLowerCase(java.util.Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
        if (slug.isEmpty()) {
            slug = "survey";
        }
        if (slug.length() > 56) {
            slug = slug.substring(0, 56).replaceAll("-+$", "");
        }
        return RESERVED_URL_PATHS.contains(slug) ? slug + "-survey" : slug;
    }

    /**
     * The path a {@code surveys:} record carries (UC-014 BR-202), or null when the file was
     * written before paths existed. A path that is malformed or reserved is refused.
     *
     * @throws IllegalArgumentException with the message for the administrator
     */
    static String urlPathInFile(String[] fields) {
        String path = fields.length > URL_PATH_INDEX ? nullIfEmpty(fields[URL_PATH_INDEX]) : null;
        if (path == null) {
            return null;
        }
        path = path.trim();
        if (!URL_PATH.matcher(path).matches()) {
            throw new IllegalArgumentException(Translations.get("definition.urlPathInvalid", path));
        }
        if (RESERVED_URL_PATHS.contains(path)) {
            throw new IllegalArgumentException(Translations.get("definition.urlPathReserved", path));
        }
        return path;
    }

    /**
     * Refuses a path another survey of this site already has (UC-014 BR-203). The path is the
     * author's, so it is not altered here: the administrator is told which survey holds it.
     *
     * @param ownSurveyId the survey being updated, which may keep its own path; null on import
     * @throws IllegalStateException with the message for the administrator
     */
    static void requireFreeUrlPath(EntityManager em, String path, Integer ownSurveyId) {
        Query query = em.createNativeQuery("SELECT id, name FROM survey.surveys WHERE url_path = ?1 AND id <> ?2");
        query.setParameter(1, path);
        query.setParameter(2, ownSurveyId == null ? -1 : ownSurveyId);
        List<?> rows = query.getResultList();
        if (!rows.isEmpty()) {
            Object[] holder = (Object[]) rows.get(0);
            throw new IllegalStateException(Translations.get("definition.urlPathTaken", path, String.valueOf(holder[1]), String.valueOf(holder[0])));
        }
    }

    /**
     * Extracts the revision from a header line, or returns {@code null} if the line is not the
     * revision header.
     * <p>
     * A file written before this header existed simply has no such line, and every consumer
     * treats a {@code null} revision as "unknown" rather than an error — the header is additive
     * to {@code ELICIT_SURVEY_EXPORT_V1}, not a new format version, since both parsers already
     * skip every {@code #} line they don't recognize.
     *
     * @param line one trimmed line from the file
     * @return the parsed revision, or {@code null} if this line is not the revision header
     * @throws IllegalArgumentException if the line IS the revision header but its value is not a
     *     parseable ISO-8601 offset date-time — a corrupt revision is not silently downgraded to
     *     "unknown", because that would quietly disable the regression check in
     *     {@link SurveyDefinitionUpdateService}
     */
    static OffsetDateTime parseRevisionHeader(String line) {
        if (!line.startsWith(REVISION_HEADER)) {
            return null;
        }
        String value = line.substring(REVISION_HEADER.length()).trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException(Translations.get("definition.emptyHeader", REVISION_HEADER));
        }
        try {
            return OffsetDateTime.parse(value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(Translations.get("definition.unparseableHeader", REVISION_HEADER, value), e);
        }
    }

    /** Zero-based index of {@code effective_to} within each Type 2 record (post-V015 layout). */
    static final java.util.Map<String, Integer> EFFECTIVE_TO_INDEX = java.util.Map.ofEntries(
            java.util.Map.entry("select_groups", 7),
            java.util.Map.entry("select_items", 8),
            java.util.Map.entry("steps", 8),
            java.util.Map.entry("sections", 8),
            java.util.Map.entry("steps_sections", 9),
            java.util.Map.entry("questions", 17),
            java.util.Map.entry("sections_questions", 7),
            java.util.Map.entry("relationships", 16),
            java.util.Map.entry("translations", 10));

    /**
     * The fields of each element a content translation may target (Survey V019; Survey UC-009
     * BR-005). This is the canonical list: Author copies it as {@code TranslatableFields} and a
     * test holds the two to each other, because a field translated at one end and rejected at the
     * other silently loses a translation.
     * <p>
     * What is absent is as deliberate as what is present. A survey's {@code name} is an identifier
     * used in file names and console lists; {@code dimension_name} and ontology tags are reporting
     * identifiers; a question's {@code default_value} is written into {@code answers.text_value}
     * and analyzed, so translating it would fork stored data by language; {@code coded_value},
     * {@code url}, {@code mask}, {@code variant}, {@code sample}, {@code token} and
     * {@code reference_value} are read by machines. {@code override_upstream_value} has no runtime
     * reader.
     */
    static final java.util.Map<String, java.util.Set<String>> TRANSLATABLE_FIELDS = java.util.Map.of(
            "surveys", java.util.Set.of("title", "description"),
            "steps", java.util.Set.of("name", "description"),
            "sections", java.util.Set.of("name", "description"),
            "questions", java.util.Set.of("text", "short_text", "tool_tip", "placeholder", "validation_text"),
            "select_items", java.util.Set.of("display_text"),
            "relationships", java.util.Set.of("default_upstream_value"),
            "reports", java.util.Set.of("name", "description"),
            "report_items", java.util.Set.of("label"));

    /**
     * Whether {@code field} of {@code elementType} may carry a translation.
     *
     * @param elementType the table the translated element lives in
     * @param field       the base column's name
     * @return true when the pair is in {@link #TRANSLATABLE_FIELDS}; false when the element type
     *         is missing
     */
    static boolean isTranslatable(String elementType, String field) {
        if (elementType == null) {
            return false;
        }
        java.util.Set<String> fields = TRANSLATABLE_FIELDS.get(elementType);
        return fields != null && fields.contains(field);
    }

    /**
     * True when a Type 2 record's {@code effective_to} field carries a real closing instant
     * rather than the open-ended sentinel (or nothing): the authoring tool removed the element,
     * and a site applying the file closes its own current row instead of versioning it.
     */
    static boolean isRetired(String table, String[] fields) {
        Integer idx = EFFECTIVE_TO_INDEX.get(table);
        if (idx == null || fields.length <= idx) {
            return false;
        }
        String value = nullIfEmpty(fields[idx]);
        if (value == null) {
            return false;
        }
        try {
            return OffsetDateTime.parse(value.trim().replace(' ', 'T')).getYear() < 9999;
        } catch (DateTimeParseException e) {
            return !value.startsWith("9999");
        }
    }

    /**
     * Parses one data line's pipe-delimited fields with escape sequence handling
     * ({@code \|}, {@code \\}, {@code \n}, {@code \r}).
     *
     * @param data the part of the line after its record type and colon
     * @return the fields, unescaped
     */
    static String[] parseFields(String data) {
        List<String> fieldList = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean escaped = false;

        for (int i = 0; i < data.length(); i++) {
            char c = data.charAt(i);
            if (escaped) {
                switch (c) {
                    case '|' -> current.append('|');
                    case '\\' -> current.append('\\');
                    case 'n' -> current.append('\n');
                    case 'r' -> current.append('\r');
                    default -> { current.append('\\'); current.append(c); }
                }
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '|') {
                fieldList.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        fieldList.add(current.toString());
        return fieldList.toArray(new String[0]);
    }

    /**
     * Converts empty input fields to {@code null} for nullable DB columns.
     */
    static String nullIfEmpty(String value) {
        return (value == null || value.isEmpty()) ? null : value;
    }

    /**
     * Rebases a display key's leading survey component onto the survey id this deployment
     * actually allocated.
     * <p>
     * A display key is {@code survey-step-stepInstance-section-sectionInstance-question-questionInstance}
     * (see {@code com.elicitsoftware.DisplayKey} in the Survey module), and its first component is
     * load-bearing at runtime: the Survey engine parses it back out and binds it as the
     * {@code surveyId} query parameter when resolving steps, sections and relationships. The
     * exporting deployment writes <em>its own</em> survey id into that position, but the importing
     * deployment allocates a fresh id from {@code survey.surveys_seq}. Carried over verbatim, every
     * key would point at whatever survey happens to hold the source id here — usually nothing at
     * all — and the imported survey would not navigate.
     * <p>
     * This is why the same authored file can be handed to several deployments: it lands on a
     * different id at each site, and each site rewrites the keys to match. Only the first component
     * is touched; step/section/question positions are properties of the definition, not of the
     * deployment, and are preserved exactly.
     *
     * @param displayKey the key as written in the file, possibly {@code null} or empty
     * @param surveyId the survey id allocated by this deployment
     * @return the key with its survey component replaced, or {@code null} if there was no key
     */
    static String rebaseDisplayKey(String displayKey, Number surveyId) {
        String value = nullIfEmpty(displayKey);
        if (value == null || surveyId == null) {
            return value;
        }
        int firstSeparator = value.indexOf('-');
        if (firstSeparator < 0) {
            // Not a structured display key. Leave it exactly as the file had it rather than
            // guess at a format this code does not recognize.
            return value;
        }
        return String.format("%04d", surveyId.longValue()) + value.substring(firstSeparator);
    }

    /**
     * Parses an integer field, returning {@code null} for empty or invalid input.
     */
    static Integer parseIntOrNull(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Parses a decimal field, returning {@code null} for empty or invalid input. Used for the
     * {@code NUMERIC} display-order columns ({@code steps.display_order},
     * {@code sections.display_order}, {@code steps_sections.step_display_order} /
     * {@code section_display_order}, {@code sections_questions.display_order}), which hold
     * decimals so a new element can be slotted between two neighbors without renumbering
     * (e.g. {@code 1.5}); {@link #parseIntOrNull} would silently turn such a value into
     * {@code null}.
     */
    static BigDecimal parseDecimalOrNull(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Null-safe numeric equality between a parsed file value and a value read back from a
     * {@code NUMERIC} column, compared by value ({@code compareTo == 0}) rather than by
     * {@link Object#equals}: the driver returns those columns as {@link BigDecimal}, so an
     * {@code Objects.equals(Integer, BigDecimal)} comparison is never true and would version
     * every row on every apply (UC-017 BR-109), and {@code BigDecimal.equals} itself treats
     * {@code 1} and {@code 1.0} as different.
     */
    static boolean sameNumber(BigDecimal file, Object stored) {
        if (file == null || stored == null) {
            return file == null && stored == null;
        }
        BigDecimal storedDecimal = stored instanceof BigDecimal d ? d : new BigDecimal(stored.toString());
        return file.compareTo(storedDecimal) == 0;
    }

    /**
     * Parses a long field, returning {@code null} for empty or invalid input.
     */
    static Long parseLongOrNull(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Parses a boolean field with support for PostgreSQL-style {@code t} values.
     * Empty input defaults to {@code false}.
     */
    static boolean parseBooleanOrFalse(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        return Boolean.parseBoolean(value) || "t".equalsIgnoreCase(value);
    }

    /** The methods a post-survey action may be called with (UC-018 BR-134, Survey UC-015 BR-001). */
    static final java.util.Set<String> POST_SURVEY_ACTION_METHODS = java.util.Set.of("POST", "GET", "PUT");

    /**
     * UC-018 BR-134: a post_survey_actions record's method, its 7th field; {@code POST} when the
     * record has none (a file written before Elicit#95). Any other value is refused.
     */
    static String postSurveyActionMethod(String[] fields) {
        if (fields.length < 7 || fields[6] == null || fields[6].isBlank()) {
            return "POST";
        }
        String method = fields[6].trim().toUpperCase();
        if (!POST_SURVEY_ACTION_METHODS.contains(method)) {
            throw new IllegalArgumentException(Translations.get("definition.badPostSurveyActionMethod", fields[6].trim()));
        }
        return method;
    }

    /** UC-018 BR-134: whether the action sends the External ID, its 8th field; {@code false} when absent. */
    static boolean postSurveyActionSendsExternalId(String[] fields) {
        return fields.length >= 8 && parseBooleanOrFalse(fields[7] == null ? null : fields[7].trim());
    }

    /**
     * UC-018 BR-135: the names of the post-survey actions in a definition file that send the
     * External ID to a full address that is not https; one that names a site service is left to
     * Survey, which sees the mapped address. A file that has any is refused as a whole,
     * before anything is written, so this reads the whole file first.
     */
    static java.util.List<String> externalIdActionsWithoutHttps(String content) {
        java.util.List<String> refused = new java.util.ArrayList<>();
        for (String raw : content.split("\\R")) {
            String line = raw.trim();
            if (!line.toLowerCase().startsWith("post_survey_actions:")) {
                continue;
            }
            String[] fields = parseFields(line.substring(line.indexOf(':') + 1).trim());
            if (isRetired("post_survey_actions", fields) || !postSurveyActionSendsExternalId(fields)) {
                continue;
            }
            String url = fields.length > 4 && fields[4] != null ? fields[4].trim() : "";
            // UC-018 BR-135: a site service's scheme is the site's mapping, which Survey checks
            // before it calls (Survey UC-015 BR-002), so only a full address is held to it here.
            if (!SiteServices.namesService(url) && !url.regionMatches(true, 0, "https://", 0, 8)) {
                refused.add(fields.length > 2 ? fields[2] : "?");
            }
        }
        return refused;
    }

    /**
     * UC-018 BR-207: the addresses of a definition file's reports and post-survey actions (the
     * fifth field of each record), in file order, which an apply checks for site services this
     * console cannot resolve. Blank addresses are left out.
     */
    static java.util.List<String> reportAndActionAddresses(String content) {
        java.util.List<String> addresses = new java.util.ArrayList<>();
        for (String raw : content.split("\\R")) {
            String line = raw.trim();
            String lower = line.toLowerCase();
            if (!lower.startsWith("reports:") && !lower.startsWith("post_survey_actions:")) {
                continue;
            }
            String[] fields = parseFields(line.substring(line.indexOf(':') + 1).trim());
            String url = fields.length > 4 && fields[4] != null ? fields[4].trim() : "";
            if (!url.isEmpty()) {
                addresses.add(url);
            }
        }
        return addresses;
    }

    /**
     * Resolves a required (NOT NULL) FK reference. Throws if not found in map.
     */
    static Long resolveRequired(Long oldId, Map<Long, Long> map, String entityDesc) {
        if (oldId == null) {
            throw new IllegalStateException(Translations.get("definition.noSourceId", entityDesc));
        }
        Long newId = map.get(oldId);
        if (newId == null) {
            throw new IllegalStateException(Translations.get("definition.noIdMapping", entityDesc, String.valueOf(oldId)));
        }
        return newId;
    }

    /**
     * Resolves a nullable FK reference. Returns null if oldId is null; throws if oldId is
     * non-null but has no mapping in the map.
     */
    static Long resolveNullable(Long oldId, Map<Long, Long> map, String entityDesc) {
        if (oldId == null) {
            return null;
        }
        Long newId = map.get(oldId);
        if (newId == null) {
            throw new IllegalStateException(Translations.get("definition.noIdMapping", entityDesc, String.valueOf(oldId)));
        }
        return newId;
    }

    /**
     * Reads back the durable Kimball Type 2 id a table's own {@code DEFAULT nextval(...)}
     * assigned to the row just inserted, keyed by that row's surrogate {@code id}.
     */
    static Long getDurableId(EntityManager em, String durableColumn, String table, Long surrogateId) {
        Query query = em.createNativeQuery(
                "SELECT " + durableColumn + " FROM " + table + " WHERE id = ?1");
        query.setParameter(1, surrogateId);
        return ((Number) query.getSingleResult()).longValue();
    }

    /**
     * Executes a scalar query expected to return one numeric ID.
     *
     * @return numeric result as {@link Long}, or {@code null} when no result/invalid type
     */
    static Long getLongResult(Query query) {
        try {
            Object result = query.getSingleResult();
            if (result instanceof Number n) {
                return n.longValue();
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
