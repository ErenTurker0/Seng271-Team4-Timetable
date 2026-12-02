import java.util.List;

public class ReportGenerator {

    public void printSummary(Scheduler scheduler) {
        Timetable timetable = scheduler.getTimetable();
        List<Session> assigned = timetable.getAssignments();
        List<Session> unscheduled = scheduler.getUnscheduledSessions();

        System.out.println("=================================================");
        System.out.println(" TIMETABLE GENERATION SUMMARY");
        System.out.println("=================================================");
        System.out.println("Scheduled sessions   : " + assigned.size());
        System.out.println("Unscheduled sessions : " + unscheduled.size());
        System.out.println("Warnings             : " + scheduler.getWarnings().size());
    }

    public void printTimetableByYear(Timetable timetable) {
        Session[][][] grid = timetable.getYearGrid();
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};

        for (int y = 0; y < 4; y++) {
            System.out.println("\n================ YEAR " + (y + 1) + " TIMETABLE ================");
            System.out.printf("%-13s | %-18s | %-18s | %-18s | %-18s | %-18s%n",
                    "Time", days[0], days[1], days[2], days[3], days[4]);
            System.out.println("-------------------------------------------------------------------------------------------------------------------");

            for (int h = 0; h < 8; h++) {
                String timeLabel = String.format("%02d:00-%02d:00", 9 + h, 10 + h);
                String[] cells = new String[5];
                for (int d = 0; d < 5; d++) {
                    Session s = grid[y][d][h];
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
        }
    }

    public void printUnscheduledReport(Scheduler scheduler) {
        System.out.println("\n================ UNSCHEDULED & WARNINGS ================");
        List<Session> unscheduled = scheduler.getUnscheduledSessions();
        if (unscheduled.isEmpty()) {
            System.out.println("All sessions scheduled successfully.");
        } else {
            for (Session s : unscheduled) {
                String title = s.getCourse() != null ? s.getCourse().getTitle() : "";
                int students = s.getCourse() != null ? s.getCourse().getStudentCount() : 0;
                System.out.println("- " + s.getId() + " | " + title + " | Students: " + students);
            }
        }
        for (String warning : scheduler.getWarnings()) {
            System.out.println("* " + warning);
        }
    }
}