package tech.kayys.numou.education.security.application;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EducationResourceTypeDefinitionProviderTest {

    @Test
    void declaresStableScopedResourceTypesOwnedByEducationCapabilities() {
        var types = new EducationResourceTypeDefinitionProvider().resourceTypes();

        assertThat(types).hasSize(11);
        assertThat(types).allSatisfy(type -> {
            assertThat(type.resourceType()).matches("[a-z][a-z0-9-]*");
            assertThat(type.ownerCapability()).isNotBlank();
            assertThat(type.instanceScopeRequired()).isTrue();
        });
    }
}
