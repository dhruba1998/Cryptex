package com.cryptex;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationModulesTest {

    @Test
    void featureModulesRespectBoundaries() {
        var modules = ApplicationModules.of(CryptexApplication.class);

        modules.verify();
        assertThat(modules.stream().map(module -> module.getIdentifier().toString()))
                .contains("identity", "access", "vault", "protection", "audit", "notification");
    }
}
