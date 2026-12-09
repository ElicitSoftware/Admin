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


import com.elicitsoftware.admin.i18n.Translations;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;

import java.util.Locale;

/**
 * Signing out behind a trusted proxy (UC-033 A4). A gatekeeper such as a basic-authentication
 * proxy keeps sending its header after the console session has ended, so Sign out marks the browser
 * with a cookie the header check honours (BR-199), shows a page saying so, and offers the way back
 * in. When the site named its gatekeeper's own sign-out address, Sign out goes there instead
 * (BR-201). Plain pages rather than Vaadin views: they are reached without a session, and a Vaadin
 * page's own requests would be challenged. Every path answers 404 while no header is named.
 */
@Path("/session")
@PermitAll
public class ProxySignOutResource {

    /** Where a signed-out browser is sent. */
    public static final String SIGNED_OUT_PATH = "/api/session/signed-out";
    /** Where Sign out goes. */
    public static final String SIGN_OUT_PATH = "/api/session/sign-out";
    /** Where the way back in goes. */
    public static final String SIGN_IN_AGAIN_PATH = "/api/session/sign-in-again";

    @Inject
    ProxyHeader proxyHeader;

    /** Creates the resource; CDI injects the setting. */
    public ProxySignOutResource() {
        // CDI managed bean
    }

    /**
     * A4 steps 2 and 3: hands over to the gatekeeper's sign-out, or marks the browser signed out.
     *
     * @return a redirect to the gatekeeper's sign-out address or to the signed-out page
     */
    @GET
    @Path("/sign-out")
    public Response signOut() {
        if (!proxyHeader.isEnabled()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        if (proxyHeader.logoutUrl().isPresent()) {
            return redirect(proxyHeader.logoutUrl().get()).build();
        }
        return redirect(SIGNED_OUT_PATH).cookie(mark(true)).build();
    }

    /**
     * A4 step 3: the signed-out page, which names no one (BR-200).
     *
     * @param acceptLanguage the browser's preferred languages
     * @return the page
     */
    @GET
    @Path("/signed-out")
    @Produces(MediaType.TEXT_HTML + ";charset=UTF-8")
    public Response signedOut(@HeaderParam("Accept-Language") String acceptLanguage) {
        if (!proxyHeader.isEnabled()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        Locale locale = locale(acceptLanguage);
        String title = escape(Translations.get(locale, "signedOutPage.title"));
        String message = escape(Translations.get(locale, "signedOutPage.message"));
        String again = escape(Translations.get(locale, "signedOutPage.signInAgain"));
        String html = """
                <!doctype html>
                <html lang="%s" dir="auto">
                <head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
                <title>%s</title>
                <style>
                  body { font-family: "IBM Plex Sans", system-ui, sans-serif; background: #f4f6f8; color: #1b2733;
                         display: grid; place-items: center; min-height: 100vh; margin: 0; }
                  main { background: #fff; padding: 2rem 2.5rem; border-radius: 8px; max-width: 32rem;
                         box-shadow: 0 1px 4px rgba(0,0,0,.12); }
                  h1 { color: #0A3D62; margin-top: 0; }
                  a.button { display: inline-block; background: #0A3D62; color: #fff; padding: .6rem 1.2rem;
                             border-radius: 4px; text-decoration: none; font-weight: 600; }
                </style></head>
                <body><main><h1>%s</h1><p>%s</p><p><a class="button" href="%s">%s</a></p></main></body>
                </html>
                """.formatted(locale.toLanguageTag(), title, title, message, SIGN_IN_AGAIN_PATH, again);
        return Response.ok(html).header("Cache-Control", "no-store").build();
    }

    /**
     * A4 step 5: removes the mark and returns to the start page, signed in from the header again.
     *
     * @return a redirect to the start page
     */
    @GET
    @Path("/sign-in-again")
    public Response signInAgain() {
        if (!proxyHeader.isEnabled()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return redirect("/").cookie(mark(false)).build();
    }

    /**
     * A 303 to exactly this address. {@code Response.seeOther} would resolve a path against the
     * REST root, turning {@code /} into {@code /api/}; the header is set as written instead.
     */
    private static Response.ResponseBuilder redirect(String location) {
        return Response.status(Response.Status.SEE_OTHER).header(HttpHeaders.LOCATION, location);
    }

    /** The signed-out mark: set until the browser closes, or expired at once. */
    private static NewCookie mark(boolean set) {
        return new NewCookie.Builder(ProxyHeader.SIGNED_OUT_COOKIE)
                .value(set ? "1" : "")
                .path("/")
                .httpOnly(true)
                .sameSite(NewCookie.SameSite.LAX)
                .maxAge(set ? NewCookie.DEFAULT_MAX_AGE : 0)
                .build();
    }

    /** The first language the browser asks for, or English. */
    static Locale locale(String acceptLanguage) {
        if (acceptLanguage == null || acceptLanguage.isBlank()) {
            return Locale.ENGLISH;
        }
        String first = acceptLanguage.split(",")[0].split(";")[0].strip();
        return first.isEmpty() || "*".equals(first) ? Locale.ENGLISH : Locale.forLanguageTag(first);
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
