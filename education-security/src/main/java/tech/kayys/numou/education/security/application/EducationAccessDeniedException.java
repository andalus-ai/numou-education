package tech.kayys.numou.education.security.application;

import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

/** Deliberately generic: callers must not receive policy internals or resource-existence details. */
public final class EducationAccessDeniedException extends SecurityException {
    public EducationAccessDeniedException() {
        super("Education access denied");
    }

    /** Checks wrapped asynchronous failures without confusing infrastructure errors with denials. */
    public static boolean isCausedBy(Throwable failure) {
        Throwable current = failure;
        while ((current instanceof CompletionException || current instanceof ExecutionException)
                && current.getCause() != null) {
            current = current.getCause();
        }
        return current instanceof EducationAccessDeniedException;
    }
}
