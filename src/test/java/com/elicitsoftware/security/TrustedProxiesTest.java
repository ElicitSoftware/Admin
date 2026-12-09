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


import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** UC-033 BR-195 / BR-198: which connections count as coming from a trusted proxy. */
class TrustedProxiesTest {

    private static InetAddress ip(String address) throws Exception {
        return InetAddress.getByName(address);
    }

    @Test
    void anAddressARangeOrAHostNameCoversThePeer() throws Exception {
        assertTrue(TrustedProxies.covers("172.16.0.0/12", ip("172.18.0.7")));
        assertFalse(TrustedProxies.covers("172.16.0.0/12", ip("172.32.0.1")));
        assertTrue(TrustedProxies.covers("10.1.2.3", ip("10.1.2.3")));
        assertFalse(TrustedProxies.covers("10.1.2.3", ip("10.1.2.4")));
        assertTrue(TrustedProxies.covers("fc00::/7", ip("fd12::1")));
        assertFalse(TrustedProxies.covers("fc00::/7", ip("10.0.0.1")), "an IPv4 peer is never in an IPv6 range");
        assertTrue(TrustedProxies.covers("localhost", ip("127.0.0.1")));
        assertTrue(TrustedProxies.covers("0.0.0.0/0", ip("8.8.8.8")));
        assertFalse(TrustedProxies.covers("not-a-host.invalid", ip("127.0.0.1")));
        assertFalse(TrustedProxies.covers("10.0.0.0/x", ip("10.0.0.1")));
    }

    @Test
    void theShippedListIsRecognised() {
        TrustedProxies shipped = new TrustedProxies();
        shipped.configured = Optional.of(List.of(TrustedProxies.SHIPPED_DEFAULT.split(",")));
        assertTrue(shipped.isShippedDefault());

        TrustedProxies narrowed = new TrustedProxies();
        narrowed.configured = Optional.of(List.of("auth-proxy"));
        assertFalse(narrowed.isShippedDefault());
    }
}
