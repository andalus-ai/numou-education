package tech.kayys.numou.education.school.application.command;

import tech.kayys.numou.education.core.Nisn;
import tech.kayys.numou.education.core.StudentId;
import tech.kayys.numou.education.school.domain.Student;
import tech.kayys.numou.education.school.spi.SchoolRepository;
import tech.kayys.numou.education.school.spi.StudentRepository;
import tech.kayys.numou.education.security.application.EducationAccessDeniedException;
import tech.kayys.numou.education.security.application.EducationAuthorizationGuard;
import tech.kayys.numou.foundation.application.result.Result;
import tech.kayys.numou.security.domain.valueobject.ActionType;

import java.util.Objects;
import java.util.concurrent.CompletionStage;

public class RegisterStudentHandler {

    private final SchoolRepository schools;
    private final StudentRepository students;
    private final EducationAuthorizationGuard authorization;

    public RegisterStudentHandler(SchoolRepository schools, StudentRepository students,
                                  EducationAuthorizationGuard authorization) {
        this.schools = Objects.requireNonNull(schools);
        this.students = Objects.requireNonNull(students);
        this.authorization = Objects.requireNonNull(authorization);
    }

    public CompletionStage<Result<StudentId>> handle(RegisterStudentCommand cmd) {
        return authorization.authorize(cmd.tenantId(), ActionType.CREATE, "education-student", "",
                        cmd.schoolId().value().toString())
                .thenCompose(verified -> {
                    var tenantId = verified.tenantId();
                    Nisn nisn;
                    try {
                        nisn = cmd.nisn() == null ? null : Nisn.of(cmd.nisn());
                    } catch (IllegalArgumentException e) {
                        return Outcomes.<StudentId>failed("school.student.invalid-nisn", e.getMessage());
                    }
                    return schools.findById(cmd.schoolId()).thenCompose(school -> {
                        if (school.isEmpty() || !school.get().getTenantId().equals(tenantId)) {
                            return Outcomes.<StudentId>failed("school.not-found", "School not found");
                        }
                        CompletionStage<java.util.Optional<Student>> dup = nisn == null
                                ? java.util.concurrent.CompletableFuture.completedFuture(java.util.Optional.empty())
                                : students.findByNisn(tenantId, nisn);
                        return dup.thenCompose(existing -> {
                            if (existing.isPresent()) {
                                return Outcomes.<StudentId>failed("school.student.duplicate-nisn", "NISN is already registered");
                            }
                            Student student;
                            try {
                                student = Student.register(StudentId.generate(), tenantId, cmd.schoolId(), cmd.fullName(),
                                        cmd.gender(), cmd.birthDate(), cmd.birthPlace(), cmd.religion(), nisn, cmd.nis());
                            } catch (IllegalArgumentException | NullPointerException e) {
                                return Outcomes.<StudentId>failed("school.student.invalid", e.getMessage());
                            }
                            return students.save(student).thenApply(saved -> Result.success(saved.getId()));
                        });
                    });
                })
                .exceptionallyCompose(error -> EducationAccessDeniedException.isCausedBy(error)
                        ? Outcomes.failed("education.access.denied", "Access denied")
                        : java.util.concurrent.CompletableFuture.failedFuture(error));
    }
}
