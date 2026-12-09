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


import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSource;

import java.util.List;
import java.util.Map;

/**
 * Turns the identity provider off while {@code ELICIT_AUTH_HEADER} names a header (UC-033 BR-196),
 * so that one setting is all a site changes. It supplies {@code quarkus.oidc.tenant-enabled=false}
 * above {@code application.properties} and below environment variables, so a deployment can still
 * override it. Registered in {@code META-INF/services/io.smallrye.config.ConfigSourceFactory}.
 */
public class ProxyHeaderConfigSourceFactory implements ConfigSourceFactory {

    /** Above application.properties (250), below environment variables (300). */
    static final int ORDINAL = 275;

    @Override
    public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
        if (!named(context.getValue("elicit.auth.header")) && !named(context.getValue(ProxyHeader.VARIABLE))) {
            return List.of();
        }
        return List.of(new PropertiesConfigSource(Map.of("quarkus.oidc.tenant-enabled", "false"),
                "elicit-proxy-header", ORDINAL));
    }

    private static boolean named(ConfigValue value) {
        return value != null && value.getValue() != null && !value.getValue().isBlank();
    }
}
