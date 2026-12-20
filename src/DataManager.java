import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DataManager {
    private List<Course> courses;
    private List<Room> rooms;
    private List<Instructor> instructors;
    private List<String> warnings;
    private boolean dataLoaded;

    public DataManager() {
        this.courses = new ArrayList<>();
        this.rooms = new ArrayList<>();
        this.instructors = new ArrayList<>();
        this.warnings = new ArrayList<>();
        this.dataLoaded = false;
    }

    public void loadAllData(String dataDir) {
        courses.clear();
        rooms.clear();
        instructors.clear();
        warnings.clear();
        dataLoaded = false;

        File dir = new File(dataDir);
        if (!dir.exists() || !dir.isDirectory()) {
            System.out.println("Error: Cannot find " + dataDir + "/ directory.");
            return;
        }

        boolean roomsOk = loadRooms(dataDir + File.separator + "rooms.csv");
        boolean instructorsOk = loadInstructors(dataDir + File.separator + "instructors.txt");
        boolean coursesOk = loadCourses(dataDir + File.separator + "courses.csv");

        if (!roomsOk || !instructorsOk || !coursesOk) {
            return;
        }

        loadConstraints(dataDir + File.separator + "constraints.txt");
        validateInputIntegrity();
        dataLoaded = true;

        System.out.println(courses.size() + " courses loaded");
        System.out.println(instructors.size() + " instructors loaded");
        System.out.println(rooms.size() + " rooms loaded");
        if (warnings.isEmpty()) {
            System.out.println("Data loaded with 0 warnings.");
        } else {
            System.out.println("Data loaded with " + warnings.size() + " warning(s).");
        }
    }

    private boolean loadRooms(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("Error: Cannot find rooms.csv in data/ directory.");
            return false;
        }
        System.out.println("Reading " + filePath);
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.replace("\uFEFF", "").trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (lineNum == 1 && line.toLowerCase(Locale.ENGLISH).startsWith("roomid")) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length < 3) {
                    addWarning("rooms.csv, line " + lineNum + ": missing fields -> record skipped");
                    continue;
                }
                String id = parts[0].trim();
                String capacityStr = parts[1].trim();
                String type = parts[2].trim();
                int capacity;
                try {
                    capacity = Integer.parseInt(capacityStr);
                } catch (NumberFormatException e) {
                    addWarning("rooms.csv, line " + lineNum + ": invalid value \"" + capacityStr + "\" for capacity -> record skipped");
                    continue;
                }
                if (capacity <= 0) {
                    addWarning("rooms.csv, line " + lineNum + ": capacity must be > 0 -> record skipped");
                    continue;
                }
                rooms.add(new Room(id, type, capacity));
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error: Failed to read rooms.csv (" + e.getMessage() + ")");
            return false;
        }
    }

    private boolean loadInstructors(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("Error: Cannot find instructors.txt in data/ directory.");
            return false;
        }
        System.out.println("Reading " + filePath);
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.replace("\uFEFF", "").trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (lineNum == 1 && line.toLowerCase(Locale.ENGLISH).startsWith("instructorid")) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length < 2) {
                    addWarning("instructors.txt, line " + lineNum + ": missing fields -> record skipped");
                    continue;
                }
                String id = parts[0].trim();
                String name = parts[1].trim();
                Instructor instructor = new Instructor(id, name);
                if (parts.length >= 3) {
                    String unavailableRaw = parts[2].trim();
                    if (!unavailableRaw.isEmpty() && !unavailableRaw.equalsIgnoreCase("NONE")) {
                        String[] entries = unavailableRaw.split("[;|]");
                        for (String entry : entries) {
                            String cleanEntry = entry.trim();
                            if (!cleanEntry.isEmpty()) {
                                TimeSlot blocked = parseTimeSlotOrDay(cleanEntry);
                                if (blocked != null) {
                                    instructor.addUnavailableSlot(blocked);
                                } else {
                                    addWarning("instructors.txt, line " + lineNum + ": invalid unavailable slot \"" + cleanEntry + "\" -> ignored");
                                }
                            }
                        }
                    }
                }
                instructors.add(instructor);
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error: Failed to read instructors.txt (" + e.getMessage() + ")");
            return false;
        }
    }

    private boolean loadCourses(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("Error: Cannot find courses.csv in data/ directory.");
            return false;
        }
        System.out.println("Reading " + filePath);
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.replace("\uFEFF", "").trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (lineNum == 1 && line.toLowerCase(Locale.ENGLISH).startsWith("coursecode")) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length < 8) {
                    addWarning("courses.csv, line " + lineNum + ": missing fields -> record skipped");
                    continue;
                }
                String code = parts[0].trim();
                String title = parts[1].trim();
                String instructorId = parts[3].trim();
                int year;
                int theoryHours;
                int labHours;
                int students;
                try {
                    year = Integer.parseInt(parts[2].trim());
                    theoryHours = Integer.parseInt(parts[4].trim());
                    labHours = Integer.parseInt(parts[5].trim());
                    students = Integer.parseInt(parts[6].trim());
                } catch (NumberFormatException e) {
                    addWarning("courses.csv, line " + lineNum + ": invalid numeric value -> record skipped");
                    continue;
                }
                Instructor instructor = findInstructorById(instructorId);
                if (instructor == null) {
                    addWarning("courses.csv, line " + lineNum + ": instructor \"" + instructorId + "\" not found -> record skipped");
                    continue;
                }
                if (year < 1 || year > 4 || theoryHours < 0 || labHours < 0 || students <= 0) {
                    addWarning("courses.csv, line " + lineNum + ": values out of valid range -> record skipped");
                    continue;
                }
                courses.add(new Course(code, title, year, instructor, theoryHours, labHours, students));
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error: Failed to read courses.csv (" + e.getMessage() + ")");
            return false;
        }
    }

    private void loadConstraints(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            addWarning("constraints.txt not found -> continuing without special requests");
            return;
        }
        System.out.println("Reading " + filePath);
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.replace("\uFEFF", "").trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (lineNum == 1 && line.toLowerCase(Locale.ENGLISH).startsWith("coursecode")) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length < 4) {
                    addWarning("constraints.txt, line " + lineNum + ": missing fields -> request ignored");
                    continue;
                }
                String targetId = parts[0].trim();
                String requestType = parts[1].trim();
                String requestedValue = parts[2].trim();
                boolean isMandatory = Boolean.parseBoolean(parts[3].trim());

                if (requestType.equalsIgnoreCase("Room unavailable") || requestType.equalsIgnoreCase("Room unavailable day")) {
                    Room room = findRoomById(targetId);
                    if (room == null) {
                        addWarning("constraints.txt, line " + lineNum + ": room \"" + targetId + "\" not found -> request ignored");
                        continue;
                    }
                    TimeSlot blockedSlot = parseTimeSlotOrDay(requestedValue);
                    if (blockedSlot == null) {
                        addWarning("constraints.txt, line " + lineNum + ": invalid room unavailable value \"" + requestedValue + "\" -> request ignored");
                        continue;
                    }
                    room.addUnavailableSlot(blockedSlot);
                    continue;
                }

                Course course = findCourseByCode(targetId);
                if (course == null) {
                    addWarning("constraints.txt, line " + lineNum + ": course \"" + targetId + "\" not found -> request ignored");
                    continue;
                }

                if (requestType.equalsIgnoreCase("Fixed time")) {
                    TimeSlot fixedSlot = parseTimeSlot(requestedValue);
                    if (fixedSlot == null) {
                        addWarning("constraints.txt, line " + lineNum + ": invalid time format \"" + requestedValue + "\" -> request ignored");
                        continue;
                    }
                    Session target = findMatchingSessionForSlot(course, fixedSlot);
                    if (target != null) {
                        if (isMandatory) {
                            target.setFixed(true);
                            target.setFixedSlot(fixedSlot);
                        } else if (course.getInstructor() != null) {
                            course.getInstructor().addPreferredSlot(fixedSlot);
                        }
                    }
                } else if (requestType.equalsIgnoreCase("Specific room")) {
                    Room room = findRoomById(requestedValue);
                    if (room == null) {
                        addWarning("constraints.txt, line " + lineNum + ": room \"" + requestedValue + "\" not found -> request ignored");
                        continue;
                    }
                    Session target = findMatchingSessionForRoom(course, room);
                    if (target != null && isMandatory) {
                        target.setRequiredRoom(room);
                    }
                } else if (requestType.equalsIgnoreCase("Instructor unavailable day") || requestType.equalsIgnoreCase("Instructor unavailable")) {
                    TimeSlot blockedSlot = parseTimeSlotOrDay(requestedValue);
                    if (blockedSlot == null) {
                        addWarning("constraints.txt, line " + lineNum + ": invalid unavailable slot \"" + requestedValue + "\" -> request ignored");
                        continue;
                    }
                    if (course.getInstructor() != null) {
                        course.getInstructor().addUnavailableSlot(blockedSlot);
                    }
                } else if (requestType.equalsIgnoreCase("Laboratory before theory")) {
                    for (Session s : course.getSessions()) {
                        s.setAllowLabBeforeTheory(true);
                    }
                } else if (requestType.equalsIgnoreCase("Preferred time")) {
                    List<TimeSlot> prefSlots = parsePreferredSlots(requestedValue);
                    if (prefSlots.isEmpty()) {
                        addWarning("constraints.txt, line " + lineNum + ": invalid preferred time \"" + requestedValue + "\" -> request ignored");
                        continue;
                    }
                    if (course.getInstructor() != null) {
                        for (TimeSlot pref : prefSlots) {
                            course.getInstructor().addPreferredSlot(pref);
                        }
                    }
                } else {
                    addWarning("constraints.txt, line " + lineNum + ": unknown request type \"" + requestType + "\" -> request ignored");
                }
            }
        } catch (IOException e) {
            addWarning("Error reading constraints.txt: " + e.getMessage());
        }
    }

    public void validateInputIntegrity() {
        for (Course c : courses) {
            if (c.getSessions().isEmpty()) {
                addWarning("Course " + c.getCode() + " has 0 theory and 0 lab hours.");
            }
        }
    }

    private TimeSlot parseTimeSlotOrDay(String value) {
        TimeSlot parsed = parseTimeSlot(value);
        if (parsed != null) {
            return parsed;
        }
        String day = normalizeWeekday(value);
        if (day != null) {
            return new TimeSlot(day, 9, 17);
        }
        return null;
    }

    private List<TimeSlot> parsePreferredSlots(String value) {
        List<TimeSlot> result = new ArrayList<>();
        String clean = value.trim().toLowerCase(Locale.ENGLISH);
        String[] weekdays = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};

        if (clean.equals("morning") || clean.equals("mornings")) {
            for (String day : weekdays) {
                result.add(new TimeSlot(day, 9, 12));
            }
            return result;
        }
        if (clean.equals("afternoon") || clean.equals("afternoons")) {
            for (String day : weekdays) {
                result.add(new TimeSlot(day, 13, 17));
            }
            return result;
        }

        String[] tokens = value.trim().split("\\s+");
        if (tokens.length == 2) {
            String day = normalizeWeekday(tokens[0]);
            String part = tokens[1].trim().toLowerCase(Locale.ENGLISH);
            if (day != null && (part.equals("morning") || part.equals("mornings"))) {
                result.add(new TimeSlot(day, 9, 12));
                return result;
            }
            if (day != null && (part.equals("afternoon") || part.equals("afternoons"))) {
                result.add(new TimeSlot(day, 13, 17));
                return result;
            }
        }

        TimeSlot slot = parseTimeSlot(value);
        if (slot != null) {
            result.add(slot);
        }
        return result;
    }

    private TimeSlot parseTimeSlot(String value) {
        String[] tokens = value.trim().split("\\s+");
        if (tokens.length != 2) {
            return null;
        }
        String day = normalizeWeekday(tokens[0]);
        if (day == null) {
            return null;
        }
        String[] hours = tokens[1].split("-");
        if (hours.length != 2) {
            return null;
        }
        try {
            int start = Integer.parseInt(hours[0].split(":")[0].trim());
            int end = Integer.parseInt(hours[1].split(":")[0].trim());
            return new TimeSlot(day, start, end);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String normalizeWeekday(String raw) {
        if (raw == null) {
            return null;
        }
        switch (raw.trim().toLowerCase(Locale.ENGLISH)) {
            case "mon":
            case "monday":
                return "Monday";
            case "tue":
            case "tues":
            case "tuesday":
                return "Tuesday";
            case "wed":
            case "wednesday":
                return "Wednesday";
            case "thu":
            case "thur":
            case "thurs":
            case "thursday":
                return "Thursday";
            case "fri":
            case "friday":
                return "Friday";
            default:
                return null;
        }
    }

    private Session findMatchingSessionForSlot(Course course, TimeSlot slot) {
        int duration = slot.getEndHour() - slot.getStartHour();
        for (Session s : course.getSessions()) {
            if (s.getDurationHours() == duration) {
                return s;
            }
        }
        return course.getSessions().isEmpty() ? null : course.getSessions().get(0);
    }

    private Session findMatchingSessionForRoom(Course course, Room room) {
        char expectedType = room.getType().equalsIgnoreCase("Laboratory") ? 'L' : 'T';
        for (Session s : course.getSessions()) {
            if (s.getType() == expectedType) {
                return s;
            }
        }
        return course.getSessions().isEmpty() ? null : course.getSessions().get(0);
    }

    public Instructor findInstructorById(String id) {
        for (Instructor inst : instructors) {
            if (inst.getId().equalsIgnoreCase(id)) {
                return inst;
            }
        }
        return null;
    }

    public Course findCourseByCode(String code) {
        for (Course c : courses) {
            if (c.getCode().equalsIgnoreCase(code)) {
                return c;
            }
        }
        return null;
    }

    public Room findRoomById(String id) {
        for (Room r : rooms) {
            if (r.getId().equalsIgnoreCase(id)) {
                return r;
            }
        }
        return null;
    }

    private void addWarning(String message) {
        warnings.add(message);
        System.out.println("Warning: " + message);
    }

    public List<Course> getCourses() {
        return courses;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public List<Instructor> getInstructors() {
        return instructors;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public boolean isDataLoaded() {
        return dataLoaded;
    }
}
