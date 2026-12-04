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


import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Optional;

/**
 * The addresses a proxy's header is believed from (UC-033 BR-195): the entries of
 * {@code quarkus.http.proxy.trusted-proxies} ({@code ELICIT_TRUSTED_PROXIES}), the same list the
 * forwarding headers are trusted from (NFR-026). An entry is an address, a CIDR range or a host
 * name, which is resolved when a request is checked, so a proxy known by its compose service name
 * can be listed.
 */
@ApplicationScoped
public class TrustedProxies {

    /** The list the image ships with: loopback and every private range. */
    static final String SHIPPED_DEFAULT =
            "127.0.0.1,0:0:0:0:0:0:0:1,10.0.0.0/8,172.16.0.0/12,192.168.0.0/16,fc00::/7";

    @ConfigProperty(name = "quarkus.http.proxy.trusted-proxies")
    Optional<List<String>> configured;

    /**
     * Whether a connection from this address comes from a trusted proxy.
     *
     * @param peer the address the connection came from
     * @return {@code true} when an entry of the list covers it
     */
    public boolean isTrusted(InetAddress peer) {
        return peer != null && entries().stream().anyMatch(entry -> covers(entry.strip(), peer));
    }

    /**
     * Whether the list is still the one the image ships with (UC-033 BR-198).
     *
     * @return {@code true} when no deployment narrowed it
     */
    public boolean isShippedDefault() {
        return String.join(",", entries()).replace(" ", "").equals(SHIPPED_DEFAULT);
    }

    /**
     * The configured entries.
     *
     * @return the list, empty when none is configured
     */
    public List<String> entries() {
        return configured.orElse(List.of());
    }

    static boolean covers(String entry, InetAddress peer) {
        if (entry.isEmpty()) {
            return false;
        }
        try {
            int slash = entry.indexOf('/');
            if (slash < 0) {
                for (InetAddress address : InetAddress.getAllByName(entry)) {
                    if (address.equals(peer)) {
                        return true;
                    }
                }
                return false;
            }
            byte[] network = InetAddress.getByName(entry.substring(0, slash)).getAddress();
            byte[] address = peer.getAddress();
            if (network.length != address.length) {
                return false;
            }
            int bits = Integer.parseInt(entry.substring(slash + 1));
            for (int i = 0; i < network.length && bits > 0; i++, bits -= 8) {
                int mask = bits >= 8 ? 0xFF : (0xFF << (8 - bits)) & 0xFF;
                if ((network[i] & mask) != (address[i] & mask)) {
                    return false;
                }
            }
            return true;
        } catch (UnknownHostException | NumberFormatException e) {
            return false;
        }
    }
}
