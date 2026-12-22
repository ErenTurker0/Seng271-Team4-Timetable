import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public final class ClassroomRequestExporter {
    private ClassroomRequestExporter() {}

    public static String buildEmail(Session session, String preferredDays, String failureReason) {
        Course course = session != null ? session.getCourse() : null;
        String courseCode = (course != null && course.getCode() != null) ? course.getCode() : "UNKNOWN";
        int studentCount = course != null ? course.getStudentCount() : 0;
        int year = course != null ? course.getYear() : 0;
        String kindLabel = (session != null && session.getType() == 'L') ? "Laboratory" : "Classroom";
        String days = (preferredDays == null || preferredDays.isBlank()) ? "Mon-Fri" : preferredDays;
        String reason = (failureReason == null || failureReason.isBlank())
                ? "Room capacity, room type, or slot conflicts."
                : failureReason;
        String sessionId = session != null ? session.getId() : "UNKNOWN_SESSION";
        int duration = session != null ? session.getDurationHours() : 0;

        return "Subject: Classroom Request for Unscheduled Session - " + courseCode + " (" + sessionId + ")\n\n"
                + "Hello Room Allocation Team,\n\n"
                + "Session " + sessionId + " (" + courseCode + ", type: " + kindLabel
                + ", duration: " + duration + "h, students: " + studentCount
                + ", year: " + year + ") could not be scheduled automatically.\n"
                + "Reason: " + reason + "\n\n"
                + "Please advise if a suitable room is available during " + days + " between 09:00 and 17:00.\n\n"
                + "Best regards,\n"
                + "Eren Turker & Efe Can\n";
    }

    public static Path exportAll(Scheduler scheduler, String preferredDays) throws IOException {
        Path outDir = Paths.get("docs", "final");
        Files.createDirectories(outDir);
        Path outFile = outDir.resolve("classroom_requests.txt");

        StringBuilder sb = new StringBuilder();
        List<Session> unscheduled = scheduler.getUnscheduledSessions();
        for (Session session : unscheduled) {
            String reason = scheduler.getFailureReason(session);
            sb.append(buildEmail(session, preferredDays, reason)).append("\n---\n\n");
        }
        Files.writeString(outFile, sb.toString(), StandardCharsets.UTF_8);
        return outFile;
    }
}