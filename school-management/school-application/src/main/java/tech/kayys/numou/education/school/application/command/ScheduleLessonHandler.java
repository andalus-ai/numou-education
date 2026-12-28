package tech.kayys.numou.education.school.application.command;

import tech.kayys.numou.education.school.domain.LessonSlot;
import tech.kayys.numou.education.school.domain.LessonSlotId;
import tech.kayys.numou.education.school.spi.ClassroomRepository;
import tech.kayys.numou.education.school.spi.LessonSlotRepository;
import tech.kayys.numou.education.school.spi.TeacherRepository;
import tech.kayys.numou.education.security.application.EducationAccessDeniedException;
import tech.kayys.numou.education.security.application.EducationAuthorizationGuard;
import tech.kayys.numou.foundation.application.result.Result;
import tech.kayys.numou.security.domain.valueobject.ActionType;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

/** Adds a timetable slot, refusing double-booked teachers and classrooms. */
public class ScheduleLessonHandler {

    private final ClassroomRepository classrooms;
    private final TeacherRepository teachers;
    private final LessonSlotRepository slots;
    private final EducationAuthorizationGuard authorization;

    public ScheduleLessonHandler(ClassroomRepository classrooms, TeacherRepository teachers, LessonSlotRepository slots,
                                 EducationAuthorizationGuard authorization) {
        this.classrooms = Objects.requireNonNull(classrooms);
        this.teachers = Objects.requireNonNull(teachers);
        this.slots = Objects.requireNonNull(slots);
        this.authorization = Objects.requireNonNull(authorization);
    }

    public CompletionStage<Result<LessonSlotId>> handle(ScheduleLessonCommand cmd) {
        return authorization.authorize(cmd.tenantId(), ActionType.UPDATE, "education-classroom",
                        cmd.classroomId().value().toString())
                .thenCompose(verified -> authorization.authorize(verified.tenantId(), ActionType.READ,
                                "education-teacher", cmd.teacherId().value().toString()))
                .thenCompose(verified -> classrooms.findById(cmd.classroomId()).thenCompose(cOpt -> {
                    if (cOpt.isEmpty() || !cOpt.get().getTenantId().equals(verified.tenantId())) {
                        return Outcomes.<LessonSlotId>failed("school.classroom.not-found", "Classroom not found");
                    }
                    var classroom = cOpt.get();
                    return teachers.findById(cmd.teacherId()).thenCompose(tOpt -> {
                        if (tOpt.isEmpty() || !tOpt.get().getTenantId().equals(verified.tenantId())) {
                            return Outcomes.<LessonSlotId>failed("school.teacher.not-found", "Teacher not found");
                        }
                        var teacher = tOpt.get();
                        if (!teacher.getSchoolId().equals(classroom.getSchoolId())) {
                            return Outcomes.<LessonSlotId>failed("school.teacher.other-school", "Teacher belongs to a different school");
                        }
                        if (!teacher.isActive()) return Outcomes.<LessonSlotId>failed("school.teacher.inactive", "Teacher is not active");
                        LessonSlot slot;
                        try {
                            slot = LessonSlot.schedule(LessonSlotId.generate(), verified.tenantId(), cmd.classroomId(), cmd.teacherId(),
                                    cmd.subjectCode(), cmd.day(), cmd.start(), cmd.end(), cmd.room());
                        } catch (IllegalArgumentException | NullPointerException e) {
                            return Outcomes.<LessonSlotId>failed("school.timetable.invalid", e.getMessage());
                        }
                        return slots.findByTeacher(verified.tenantId(), cmd.teacherId()).thenCompose(teacherSlots -> {
                            if (teacherSlots.stream().anyMatch(slot::overlaps)) {
                                return Outcomes.<LessonSlotId>failed("school.timetable.teacher-conflict", "Teacher already teaches at that time");
                            }
                            return slots.findByClassroom(cmd.classroomId()).thenCompose(classSlots -> {
                                if (classSlots.stream().anyMatch(slot::overlaps)) {
                                    return Outcomes.<LessonSlotId>failed("school.timetable.classroom-conflict", "Classroom already has a lesson at that time");
                                }
                                return slots.save(slot).thenApply(saved -> Result.success(saved.getId()));
                            });
                        });
                    });
                }))
                .exceptionallyCompose(error -> EducationAccessDeniedException.isCausedBy(error)
                        ? Outcomes.failed("education.access.denied", "Access denied")
                        : CompletableFuture.failedFuture(error));
    }
}
