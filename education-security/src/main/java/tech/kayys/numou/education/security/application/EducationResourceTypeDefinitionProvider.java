package tech.kayys.numou.education.security.application;

import jakarta.enterprise.context.ApplicationScoped;
import tech.kayys.numou.security.spi.authorization.ResourceTypeDefinition;
import tech.kayys.numou.security.spi.port.ResourceTypeDefinitionProvider;

import java.util.Collection;
import java.util.List;

/** Registers Education-owned resource types with the canonical Security resource registry. */
@ApplicationScoped
public class EducationResourceTypeDefinitionProvider implements ResourceTypeDefinitionProvider {

    private static final List<ResourceTypeDefinition> RESOURCE_TYPES = List.of(
            new ResourceTypeDefinition("education-school", "education-school-management", true),
            new ResourceTypeDefinition("education-student", "education-school-management", true),
            new ResourceTypeDefinition("education-teacher", "education-school-management", true),
            new ResourceTypeDefinition("education-classroom", "education-school-management", true),
            new ResourceTypeDefinition("education-report-card", "education-school-management", true),
            new ResourceTypeDefinition("education-course", "education-lms", true),
            new ResourceTypeDefinition("education-assignment", "education-lms", true),
            new ResourceTypeDefinition("education-quiz", "education-lms", true),
            new ResourceTypeDefinition("education-submission", "education-lms", true),
            new ResourceTypeDefinition("education-quiz-attempt", "education-lms", true),
            new ResourceTypeDefinition("education-madrasah-profile", "education-madrasah", true),
            new ResourceTypeDefinition("education-pesantren", "education-pesantren", true));

    @Override
    public Collection<ResourceTypeDefinition> resourceTypes() {
        return RESOURCE_TYPES;
    }
}
