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
import io.quarkus.security.identity.IdentityProviderManager;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.request.AuthenticationRequest;
import io.quarkus.security.identity.request.TrustedAuthenticationRequest;
import io.quarkus.vertx.http.runtime.security.ChallengeData;
import io.quarkus.vertx.http.runtime.security.HttpAuthenticationMechanism;
import io.quarkus.vertx.http.runtime.security.HttpSecurityUtils;
import io.smallrye.mutiny.Uni;
import io.vertx.core.net.SocketAddress;
import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Set;

/**
 * Signs a request in under the username a trusted proxy put in the header {@code ELICIT_AUTH_HEADER}
 * names (UC-033 steps 2 and 3). The header counts only on a connection from a trusted proxy, judged
 * by the connection's own peer address rather than any forwarded one (BR-195). The identity is made
 * by {@link ProxyHeaderIdentityProvider} through the identity provider manager, so the role
 * augmentation runs on it as on any other (step 4).
 */
@ApplicationScoped
public class ProxyHeaderAuthentication implements HttpAuthenticationMechanism {

    @Inject
    ProxyHeader proxyHeader;

    @Inject
    TrustedProxies trustedProxies;

    @Override
    public Uni<SecurityIdentity> authenticate(RoutingContext context, IdentityProviderManager identityProviderManager) {
        if (!proxyHeader.isEnabled()) {
            return Uni.createFrom().nullItem();
        }
        if (signedOut(context)) {
            // A4 / BR-199: this browser signed out; the gatekeeper's header no longer counts.
            return Uni.createFrom().nullItem();
        }
        String username = context.request().getHeader(proxyHeader.name().get());
        if (username == null || username.isBlank()) {
            // A2: no name, no sign-in.
            return Uni.createFrom().nullItem();
        }
        InetAddress peer = peer(context);
        if (!trustedProxies.isTrusted(peer)) {
            // A1: anyone else could have written it.
            Log.debugf("Ignoring %s from %s, which is not a trusted proxy", proxyHeader.name().get(), peer);
            return Uni.createFrom().nullItem();
        }
        AuthenticationRequest request = new TrustedAuthenticationRequest(username.strip());
        HttpSecurityUtils.setRoutingContextAttribute(request, context);
        return identityProviderManager.authenticate(request);
    }

    /** The address of the machine on the other end of this connection, before any forwarding header. */
    private static InetAddress peer(RoutingContext context) {
        SocketAddress address = context.request().connection().remoteAddress();
        if (address == null || address.hostAddress() == null) {
            return null;
        }
        try {
            return InetAddress.getByName(address.hostAddress());
        } catch (UnknownHostException e) {
            return null;
        }
    }

    @Override
    public Uni<ChallengeData> getChallenge(RoutingContext context) {
        if (!proxyHeader.isEnabled()) {
            return Uni.createFrom().nullItem();
        }
        if (signedOut(context)) {
            // A4: a signed-out browser is shown the signed-out page, which offers the way back in.
            return Uni.createFrom().item(new ChallengeData(303, "Location", ProxySignOutResource.SIGNED_OUT_PATH));
        }
        // With the header named, a request without it is answered 401: the proxy is where people sign in.
        return Uni.createFrom().item(new ChallengeData(401, null, null));
    }

    private static boolean signedOut(RoutingContext context) {
        return context.request().getCookie(ProxyHeader.SIGNED_OUT_COOKIE) != null;
    }

    /**
     * Above the identity provider's mechanism, so that while the header is named this mechanism's
     * challenge is the one sent: the signed-out page for a marked browser, 401 otherwise. Without
     * it the two share the default priority and the order is not fixed. With no header named this
     * mechanism neither authenticates nor challenges, so its rank changes nothing.
     */
    @Override
    public int getPriority() {
        return DEFAULT_PRIORITY + 1000;
    }

    @Override
    public Set<Class<? extends AuthenticationRequest>> getCredentialTypes() {
        return Set.of(TrustedAuthenticationRequest.class);
    }
}
