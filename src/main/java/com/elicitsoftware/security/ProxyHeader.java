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


import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Optional;

/**
 * Sign-in through a trusted proxy (UC-033): {@code ELICIT_AUTH_HEADER} names the header a site's
 * gatekeeper sets to the signed-in username, {@code X-Forwarded-User} for example. Off unless it is
 * named (BR-197).
 */
@ApplicationScoped
public class ProxyHeader {

    /** The environment variable the packaged configuration reads the setting from. */
    public static final String VARIABLE = "ELICIT_AUTH_HEADER";

    /** The identity attribute recording how a session signed in. */
    public static final String SIGN_IN_ATTRIBUTE = "signIn";
    /** {@value #SIGN_IN_ATTRIBUTE} for a session signed in through the proxy's header. */
    public static final String SIGN_IN_HEADER = "proxy header";

    /**
     * The cookie that marks a browser as signed out (UC-033 A4, BR-199). While it is present the
     * header is ignored; it lasts until the browser is closed.
     */
    public static final String SIGNED_OUT_COOKIE = "elicit-signed-out";

    @ConfigProperty(name = "elicit.auth.header")
    Optional<String> configured;

    @ConfigProperty(name = "elicit.auth.logout-url")
    Optional<String> logoutUrl;

    @Inject
    TrustedProxies trustedProxies;

    @Inject
    AuthorizationModeConfig authorizationMode;

    /**
     * Whether sign-in comes from the proxy's header.
     *
     * @return {@code true} when {@code ELICIT_AUTH_HEADER} names a header
     */
    public boolean isEnabled() {
        return name().isPresent();
    }

    /**
     * The header's name.
     *
     * @return the name, or empty when none is configured
     */
    public Optional<String> name() {
        return configured.map(String::strip).filter(n -> !n.isEmpty());
    }

    /**
     * The gatekeeper's own sign-out address (UC-033 BR-201).
     *
     * @return the address, or empty when the site named none
     */
    public Optional<String> logoutUrl() {
        return logoutUrl.map(String::strip).filter(u -> !u.isEmpty());
    }

    /**
     * Whether the header is named while any machine in the private ranges is a trusted proxy
     * (UC-033 BR-198).
     *
     * @return {@code true} when the trust list should be narrowed
     */
    public boolean isTrustTooBroad() {
        return isEnabled() && trustedProxies.isShippedDefault();
    }

    void onStart(@Observes StartupEvent event) {
        name().ifPresent(header -> {
            Log.infof("%s names %s: the console signs people in under that header's value from a trusted proxy %s, "
                    + "and does not use the identity provider.", VARIABLE, header, trustedProxies.entries());
            if (isTrustTooBroad()) {
                Log.warnf("%s is set but the trusted proxies are still the default (loopback and every private "
                        + "range): any machine there can name a user. Set ELICIT_TRUSTED_PROXIES to the proxy.", VARIABLE);
            }
            if (!authorizationMode.isDatabaseMode()) {
                Log.warnf("%s is set but elicit.authorization.mode is OIDC: the header carries no role, so nobody "
                        + "signed in through it receives one. Set ELICIT_AUTHORIZATION=DATABASE.", VARIABLE);
            }
        });
    }
}
