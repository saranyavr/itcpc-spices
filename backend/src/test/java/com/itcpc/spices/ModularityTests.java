package com.itcpc.spices;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/**
 * Fails the build if one module reaches into another module's internals
 * or if modules depend on each other in a circle. Needs no database.
 */
class ModularityTests {

    @Test
    void verifyModuleStructure() {
        ApplicationModules.of(SpicesApplication.class).verify();
    }
}
