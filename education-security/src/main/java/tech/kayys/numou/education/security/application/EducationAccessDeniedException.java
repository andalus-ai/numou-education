package tech.kayys.numou.education.security.application;

/** Deliberately generic: callers must not receive policy internals or resource-existence details. */
public final class EducationAccessDeniedException extends SecurityException {
    public EducationAccessDeniedException() {
        super("Education access denied");
    }
}
