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
                    timetableGenerated = false;
                }
                case 2 -> {
                    if (!dataManager.isDataLoaded()) {
                        System.out.println("Please load input data first (Option 1).");
                    } else {
                        scheduler.generateTimetable(dataManager.getCourses(), dataManager.getRooms());
                        timetableGenerated = true;
                        reportGenerator.printSummary(scheduler);
                        reportGenerator.printTimetableByYear(scheduler.getTimetable());
                        reportGenerator.printUnscheduledReport(scheduler);
                    }
                }
                case 3 -> {
                    if (!timetableGenerated) {
                        System.out.println("Please generate the timetable first (Option 2).");
                    } else {
                        reportGenerator.printTimetableByYear(scheduler.getTimetable());
                    }
                }
                case 4 -> {
                    if (!timetableGenerated) {
                        System.out.println("Please generate the timetable first (Option 2).");
                    } else {
                        reportGenerator.printUnscheduledReport(scheduler);
                    }
                }
                case 0 -> System.out.println("Goodbye.");
                default -> System.out.println("Unknown option: " + choice);
            }
        }
    }

    private static void printMenu() {
        System.out.println("=================================================");
        System.out.println(" DEPARTMENT COURSE TIMETABLE MANAGEMENT SYSTEM");
        System.out.println("=================================================");
        System.out.println(" 1. Load input data");
        System.out.println(" 2. Generate timetable automatically");
        System.out.println(" 3. View weekly timetable by year");
        System.out.println(" 4. View unscheduled sessions & warnings");
        System.out.println(" 0. Exit");
        System.out.print("Select an option: ");
    }
}