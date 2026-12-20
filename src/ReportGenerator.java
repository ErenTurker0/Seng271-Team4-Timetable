import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ReportGenerator {

    public void printSummary(Scheduler scheduler) {
        Timetable timetable = scheduler.getTimetable();
        List<Session> assigned = timetable.getAssignments();
        List<Session> unscheduled = scheduler.getUnscheduledSessions();

        System.out.println("\n=================================================");
        System.out.println(" TIMETABLE GENERATION SUMMARY");
        System.out.println("=================================================");
        System.out.println("Total sessions       : " + scheduler.getAllSessions().size());
        System.out.println("Scheduled sessions   : " + assigned.size());
        System.out.println("Unscheduled sessions : " + unscheduled.size());
        System.out.println("Warnings             : " + scheduler.getWarnings().size());
    }

    public void printTimetableByYear(Timetable timetable) {
        printAllYearTimetables(timetable, new ArrayList<>());
    }

    public void printAllYearTimetables(Timetable timetable, List<Session> unscheduled) {
        for (int y = 1; y <= 4; y++) {
            printTimetableByYear(timetable, y, unscheduled);
        }
    }

    public void printTimetableByYear(Timetable timetable, int year, List<Session> unscheduled) {
        if (year < 1 || year > 4) {
            System.out.println("Invalid year group: " + year + " (must be 1-4).");
            return;
        }
        Session[][][] grid = timetable.getYearGrid();
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        int yIdx = year - 1;

        System.out.println("\n================ YEAR " + year + " TIMETABLE ================");
        System.out.printf("%-13s | %-18s | %-18s | %-18s | %-18s | %-18s%n",
                "Time", days[0], days[1], days[2], days[3], days[4]);
        System.out.println("-------------------------------------------------------------------------------------------------------------------");

        for (int h = 0; h < 8; h++) {
            String timeLabel = String.format("%02d:00-%02d:00", 9 + h, 10 + h);
            String[] cells = new String[5];
            for (int d = 0; d < 5; d++) {
                Session s = grid[yIdx][d][h];
                if (s == null) {
                    cells[d] = "-";
                } else {
                    String roomId = s.getAssignedRoom() != null ? s.getAssignedRoom().getId() : "?";
                    cells[d] = s.getId() + " (" + roomId + ")";
                }
            }
            System.out.printf("%-13s | %-18s | %-18s | %-18s | %-18s | %-18s%n",
                    timeLabel, cells[0], cells[1], cells[2], cells[3], cells[4]);
        }

        System.out.println("T = Theory, L = Laboratory");
        System.out.println("\nSession details (Year " + year + "):");
        List<Session> yearSessions = new ArrayList<>();
        for (Session s : timetable.getAssignments()) {
            if (s.getCourse() != null && s.getCourse().getYear() == year) {
                yearSessions.add(s);
            }
        }
        yearSessions.sort(Comparator
                .comparingInt((Session s) -> timetable.getDayIndex(s.getAssignedSlot().getDay()))
                .thenComparingInt(s -> s.getAssignedSlot().getStartHour()));

        if (yearSessions.isEmpty()) {
            System.out.println("  None scheduled.");
        } else {
            for (Session s : yearSessions) {
                Course c = s.getCourse();
                String inst = c.getInstructor() != null ? c.getInstructor().getName() : "N/A";
                String roomId = s.getAssignedRoom() != null ? s.getAssignedRoom().getId() : "N/A";
                System.out.printf("  %-10s | %-34s | %-12s | %-20s | %s%n",
                        s.getId(), c.getTitle(), inst, s.getAssignedSlot(), roomId);
            }
        }

        if (unscheduled != null) {
            List<Session> yearUnscheduled = new ArrayList<>();
            for (Session s : unscheduled) {
                if (s.getCourse() != null && s.getCourse().getYear() == year) {
                    yearUnscheduled.add(s);
                }
            }
            if (!yearUnscheduled.isEmpty()) {
                System.out.print("Not scheduled for Year " + year + ": ");
                for (int i = 0; i < yearUnscheduled.size(); i++) {
                    Session u = yearUnscheduled.get(i);
                    System.out.print(u.getId() + " (" + u.getDurationHours() + "h)");
                    if (i < yearUnscheduled.size() - 1) {
                        System.out.print(", ");
                    }
                }
                System.out.println(" -> see option 5");
            }
        }
    }

    public void printAllScheduledSessions(Timetable timetable) {
        List<Session> sorted = new ArrayList<>(timetable.getAssignments());
        sorted.sort(Comparator
                .comparingInt((Session s) -> timetable.getDayIndex(s.getAssignedSlot().getDay()))
                .thenComparingInt(s -> s.getAssignedSlot().getStartHour())
                .thenComparingInt(s -> s.getCourse() != null ? s.getCourse().getYear() : 0));

        System.out.println("\n================ ALL SCHEDULED SESSIONS ================");
        if (sorted.isEmpty()) {
            System.out.println("No sessions are currently scheduled.");
            return;
        }
        System.out.printf("%-10s | %-4s | %-34s | %-12s | %-20s | %-6s%n",
                "Session", "Year", "Course Title", "Instructor", "Time Slot", "Room");
        System.out.println("----------------------------------------------------------------------------------------------------");
        for (Session s : sorted) {
            Course c = s.getCourse();
            int year = c != null ? c.getYear() : 0;
            String title = c != null ? c.getTitle() : "";
            String inst = (c != null && c.getInstructor() != null) ? c.getInstructor().getName() : "N/A";
            String roomId = s.getAssignedRoom() != null ? s.getAssignedRoom().getId() : "N/A";
            System.out.printf("%-10s | %-4d | %-34s | %-12s | %-20s | %-6s%n",
                    s.getId(), year, title, inst, s.getAssignedSlot(), roomId);
        }
        System.out.println("Total scheduled: " + sorted.size());
    }

    public void printUnscheduledReport(Scheduler scheduler) {
        System.out.println("\n================ UNSCHEDULED & WARNINGS ================");
        List<Session> unscheduled = scheduler.getUnscheduledSessions();
        if (unscheduled.isEmpty()) {
            System.out.println("All sessions scheduled successfully.");
        } else {
            System.out.printf("%-3s | %-10s | %-4s | %-5s | %-8s | %-11s | %s%n",
                    "#", "Session", "Year", "Hours", "Students", "Type", "Reason");
            System.out.println("----------------------------------------------------------------------------------------------------");
            for (int i = 0; i < unscheduled.size(); i++) {
                Session s = unscheduled.get(i);
                Course c = s.getCourse();
                int year = c != null ? c.getYear() : 0;
                int students = c != null ? c.getStudentCount() : 0;
                System.out.printf("%-3d | %-10s | %-4d | %-5d | %-8d | %-11s | %s%n",
                        i + 1, s.getId(), year, s.getDurationHours(), students,
                        scheduler.getFailureType(s), scheduler.getFailureReason(s));
            }
        }
        System.out.println("\nWarnings:");
        if (scheduler.getWarnings().isEmpty()) {
            System.out.println("- No warnings.");
        } else {
            for (String warning : scheduler.getWarnings()) {
                System.out.println("* " + warning);
            }
        }
    }
}
