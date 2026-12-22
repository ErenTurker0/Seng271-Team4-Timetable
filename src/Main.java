import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    private static DataManager dataManager = new DataManager();
    private static Scheduler scheduler = new Scheduler();
    private static ReportGenerator reportGenerator = new ReportGenerator();
    private static boolean timetableGenerated = false;

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int choice = -1;
        while (choice != 0) {
            printMenu();
            String line = in.nextLine().trim();
            try {
                choice = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number from the menu.");
                continue;
            }
            switch (choice) {
                case 1 -> {
                    dataManager.loadAllData("data");
                    scheduler = new Scheduler();
                    timetableGenerated = false;
                }
                case 2 -> {
                    if (!dataManager.isDataLoaded()) {
                        System.out.println("Please load input data first (Option 1).");
                    } else {
                        scheduler.generateTimetable(dataManager.getCourses(), dataManager.getRooms());
                        timetableGenerated = true;
                        reportGenerator.printSummary(scheduler);
                    }
                }
                case 3 -> {
                    if (!timetableGenerated) {
                        System.out.println("Please generate the timetable first (Option 2).");
                    } else {
                        handleViewByYear(in);
                    }
                }
                case 4 -> {
                    if (!timetableGenerated) {
                        System.out.println("Please generate the timetable first (Option 2).");
                    } else {
                        reportGenerator.printAllScheduledSessions(scheduler.getTimetable());
                    }
                }
                case 5 -> {
                    if (!timetableGenerated) {
                        System.out.println("Please generate the timetable first (Option 2).");
                    } else {
                        reportGenerator.printUnscheduledReport(scheduler);
                    }
                }
                case 6 -> {
                    if (!timetableGenerated) {
                        System.out.println("Please generate the timetable first (Option 2).");
                    } else {
                        handleManualModification(in);
                    }
                }
                case 7 -> {
                    if (!timetableGenerated) {
                        System.out.println("Please generate the timetable first (Option 2).");
                    } else if (scheduler.getUnscheduledSessions().isEmpty()) {
                        System.out.println("No unscheduled sessions found.");
                    } else {
                        try {
                            java.nio.file.Path exported = ClassroomRequestExporter.exportAll(scheduler, "Mon-Fri");
                            for (Session session : scheduler.getUnscheduledSessions()) {
                                System.out.println(ClassroomRequestExporter.buildEmail(
                                        session, "Mon-Fri", scheduler.getFailureReason(session)));
                            }
                            System.out.println("Classroom request emails saved to: " + exported.toAbsolutePath());
                        } catch (java.io.IOException e) {
                            System.out.println("Failed to export classroom request emails: " + e.getMessage());
                        }
                    }
                }
                case 8 -> {
                    if (!timetableGenerated) {
                        System.out.println("Please generate the timetable first (Option 2).");
                    } else {
                        try {
                            java.nio.file.Path outDir = java.nio.file.Paths.get("docs", "final");
                            java.nio.file.Files.createDirectories(outDir);
                            java.nio.file.Path outFile = outDir.resolve("timetable_output.txt");

                            StringBuilder sb = new StringBuilder();
                            sb.append("=== SCHEDULED SESSIONS ===\n");
                            for (Session session : scheduler.getAllSessions()) {
                                if (session.isScheduled()) {
                                    sb.append(session.getId())
                                            .append(" -> ").append(session.getAssignedSlot())
                                            .append(", ").append(session.getAssignedRoom().getId())
                                            .append("\n");
                                }
                            }
                            sb.append("\n=== UNSCHEDULED SESSIONS ===\n");
                            for (Session session : scheduler.getUnscheduledSessions()) {
                                sb.append(session.getId())
                                        .append(" -> ").append(scheduler.getFailureReason(session))
                                        .append("\n");
                            }

                            java.nio.file.Files.writeString(outFile, sb.toString(), java.nio.charset.StandardCharsets.UTF_8);
                            System.out.println("Timetable saved to: " + outFile.toAbsolutePath());
                        } catch (java.io.IOException e) {
                            System.out.println("Failed to save timetable: " + e.getMessage());
                        }
                    }
                }
                case 0 -> System.out.println("Goodbye.");
                default -> System.out.println("Unknown option: " + choice);
            }
        }
    }

    private static void handleViewByYear(Scanner in) {
        System.out.print("Enter year group (1-4, or 0 for all years): ");
        String input = in.nextLine().trim();
        int year;
        try {
            year = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number between 0 and 4.");
            return;
        }
        if (year == 0) {
            reportGenerator.printAllYearTimetables(scheduler.getTimetable(), scheduler.getUnscheduledSessions());
        } else if (year >= 1 && year <= 4) {
            reportGenerator.printTimetableByYear(scheduler.getTimetable(), year, scheduler.getUnscheduledSessions());
        } else {
            System.out.println("Year must be between 1 and 4 (or 0 for all years).");
        }
    }

    private static void handleManualModification(Scanner in) {
        System.out.println("\n=== MODIFY / REMOVE AN ASSIGNMENT ===");
        System.out.println("1. Modify / move a session");
        System.out.println("2. Remove a scheduled assignment");
        System.out.println("0. Cancel");
        System.out.print("Select an action: ");
        String action = in.nextLine().trim();

        if (action.equals("1")) {
            handleMoveSession(in);
        } else if (action.equals("2")) {
            handleRemoveSession(in);
        } else if (!action.equals("0")) {
            System.out.println("Invalid action.");
        }
    }

    private static void handleMoveSession(Scanner in) {
        System.out.println("\nAvailable sessions:");
        for (Session s : scheduler.getAllSessions()) {
            String status = s.isScheduled()
                    ? s.getAssignedSlot() + ", " + s.getAssignedRoom().getId()
                    : "Unscheduled";
            System.out.printf("  %-10s (%dh) -> %s%n", s.getId(), s.getDurationHours(), status);
        }

        System.out.print("Session ID to modify: ");
        String sessionId = in.nextLine().trim();
        Session session = scheduler.findSessionById(sessionId);
        if (session == null) {
            System.out.println("Session not found: " + sessionId);
            return;
        }

        if (session.isScheduled()) {
            System.out.println("Current assignment: " + session.getAssignedSlot() + ", " + session.getAssignedRoom().getId());
        } else {
            System.out.println("Current assignment: Unscheduled");
        }

        boolean keepTrying = true;
        while (keepTrying) {
            System.out.print("New day (Monday-Friday): ");
            String day = normalizeDay(in.nextLine());

            System.out.print("New start time (9-16 or HH:00): ");
            int startHour = parseStartHour(in.nextLine());
            if (startHour < 0) {
                System.out.println("Invalid time format. Use an hour like 13 or 13:00.");
                keepTrying = askRetry(in);
                continue;
            }
            int endHour = startHour + session.getDurationHours();
            TimeSlot newSlot = new TimeSlot(day, startHour, endHour);

            System.out.println("Available rooms:");
            for (Room r : dataManager.getRooms()) {
                System.out.printf("  %-6s (%s, capacity %d)%n", r.getId(), r.getType(), r.getCapacity());
            }
            System.out.print("New room ID: ");
            String roomId = in.nextLine().trim();
            Room newRoom = dataManager.findRoomById(roomId);
            if (newRoom == null) {
                System.out.println("Room not found: " + roomId);
                keepTrying = askRetry(in);
                continue;
            }

            System.out.println("Checking hard constraints...");
            String violation = scheduler.previewManualMove(session, newSlot, newRoom);
            if (violation != null) {
                System.out.println("[X] " + violation);
                System.out.println("Modification REJECTED. The current assignment is kept.");
                keepTrying = askRetry(in);
                continue;
            }

            System.out.println("[OK] All hard constraints satisfied.");
            List<String> softWarnings = scheduler.previewSoftWarnings(session, newSlot);
            if (!softWarnings.isEmpty()) {
                for (String w : softWarnings) {
                    System.out.println("[!] " + w);
                }
                System.out.print("Apply the change anyway? (y/n): ");
                String confirm = in.nextLine().trim().toLowerCase(Locale.ENGLISH);
                if (!confirm.equals("y") && !confirm.equals("yes")) {
                    System.out.println("Modification cancelled. The current assignment is kept.");
                    return;
                }
            }

            scheduler.applyManualMove(session, newSlot, newRoom);
            System.out.println("Assignment updated: " + session.getId() + " -> " + newSlot + ", " + newRoom.getId());
            return;
        }
    }

    private static void handleRemoveSession(Scanner in) {
        List<Session> scheduled = scheduler.getTimetable().getAssignments();
        if (scheduled.isEmpty()) {
            System.out.println("No scheduled sessions to remove.");
            return;
        }
        System.out.println("\nScheduled sessions:");
        for (Session s : scheduled) {
            System.out.printf("  %-10s -> %s, %s%n", s.getId(), s.getAssignedSlot(), s.getAssignedRoom().getId());
        }
        System.out.print("Session ID to remove: ");
        String sessionId = in.nextLine().trim();
        Session session = scheduler.findSessionById(sessionId);
        if (session == null || !session.isScheduled()) {
            System.out.println("Scheduled session not found: " + sessionId);
            return;
        }
        scheduler.removeScheduledSession(session);
        System.out.println(session.getId() + " removed from timetable and moved to unscheduled list.");
    }

    private static boolean askRetry(Scanner in) {
        System.out.print("Try another option? (y/n): ");
        String answer = in.nextLine().trim().toLowerCase(Locale.ENGLISH);
        return answer.equals("y") || answer.equals("yes");
    }

    private static String normalizeDay(String raw) {
        if (raw == null) {
            return "";
        }
        switch (raw.trim().toLowerCase(Locale.ENGLISH)) {
            case "mon", "monday" -> { return "Monday"; }
            case "tue", "tues", "tuesday" -> { return "Tuesday"; }
            case "wed", "wednesday" -> { return "Wednesday"; }
            case "thu", "thur", "thurs", "thursday" -> { return "Thursday"; }
            case "fri", "friday" -> { return "Friday"; }
            default -> { return raw.trim(); }
        }
    }

    private static int parseStartHour(String input) {
        String clean = input.trim();
        if (clean.contains(":")) {
            String[] parts = clean.split(":");
            if (parts.length != 2) {
                return -1;
            }
            try {
                int hour = Integer.parseInt(parts[0].trim());
                int minute = Integer.parseInt(parts[1].trim());
                return minute == 0 ? hour : -1;
            } catch (NumberFormatException e) {
                return -1;
            }
        }
        try {
            return Integer.parseInt(clean);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void printMenu() {
        System.out.println("=================================================");
        System.out.println(" DEPARTMENT COURSE TIMETABLE MANAGEMENT SYSTEM");
        System.out.println("=================================================");
        System.out.println(" 1. Load input data");
        System.out.println(" 2. Generate timetable automatically");
        System.out.println(" 3. View timetable by year group");
        System.out.println(" 4. View all scheduled sessions");
        System.out.println(" 5. View unscheduled sessions and warnings");
        System.out.println(" 6. Modify / remove an assignment");
        System.out.println(" 7. Generate classroom request email");
        System.out.println(" 8. Save timetable to file");
        System.out.println(" 0. Exit");
        System.out.print("Select an option: ");
    }
}
