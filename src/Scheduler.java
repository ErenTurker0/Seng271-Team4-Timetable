import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Scheduler {
    private Timetable timetable;
    private List<Session> allSessions;
    private List<Session> unscheduledSessions;
    private List<String> warnings;
    private Map<Session, String> failureTypes;
    private Map<Session, String> failureReasons;

    public Scheduler() {
        this.timetable = new Timetable();
        this.allSessions = new ArrayList<>();
        this.unscheduledSessions = new ArrayList<>();
        this.warnings = new ArrayList<>();
        this.failureTypes = new HashMap<>();
        this.failureReasons = new HashMap<>();
    }

    public void generateTimetable() {
    }

    public void generateTimetable(List<Course> courses, List<Room> rooms) {
        this.timetable = new Timetable();
        this.allSessions = new ArrayList<>();
        this.unscheduledSessions = new ArrayList<>();
        this.warnings = new ArrayList<>();
        this.failureTypes = new HashMap<>();
        this.failureReasons = new HashMap<>();

        if (courses == null || rooms == null || courses.isEmpty() || rooms.isEmpty()) {
            warnings.add("Cannot generate timetable: courses or rooms list is empty.");
            System.out.println("Error: courses or rooms list is empty.");
            return;
        }

        for (Course course : courses) {
            for (Session session : course.getSessions()) {
                session.unassign();
                allSessions.add(session);
            }
        }

        List<Room> sortedRooms = new ArrayList<>(rooms);
        sortedRooms.sort(Comparator.comparingInt(Room::getCapacity));

        System.out.println("\n=== AUTOMATIC TIMETABLE GENERATION ===");
        System.out.println("Step 1/2: Processing fixed-time requests...");
        scheduleFixedSessions(allSessions, sortedRooms);

        List<Session> remaining = new ArrayList<>();
        for (Session session : allSessions) {
            if (!session.isScheduled() && !unscheduledSessions.contains(session)) {
                remaining.add(session);
            }
        }

        remaining.sort(new Comparator<Session>() {
            @Override
            public int compare(Session a, Session b) {
                if (a.getKind() != b.getKind()) {
                    return a.getKind() == 'T' ? -1 : 1;
                }
                int studentsA = a.getCourse() != null ? a.getCourse().getStudentCount() : 0;
                int studentsB = b.getCourse() != null ? b.getCourse().getStudentCount() : 0;
                if (studentsA != studentsB) {
                    return Integer.compare(studentsB, studentsA);
                }
                return Integer.compare(b.getDurationHours(), a.getDurationHours());
            }
        });

        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        int[] candidateStarts = {9, 13, 10, 14, 15, 11, 12};

        System.out.println("\nStep 2/2: Scheduling remaining sessions...");
        for (Session session : remaining) {
            if (!hasAnySuitableRoom(session, sortedRooms)) {
                String reason = buildNoRoomReason(session);
                markUnscheduled(session, "NO ROOM", reason);
                System.out.println("[FAIL] " + session.getId() + " -> " + reason);
                continue;
            }

            boolean placed = false;
            int duration = session.getDurationHours();
            int hardRejectsPass1 = 0;

            for (String day : days) {
                if (placed) {
                    break;
                }
                for (int start : candidateStarts) {
                    int end = start + duration;
                    if (end > 17) {
                        continue;
                    }
                    TimeSlot candidateSlot = new TimeSlot(day, start, end);
                    if (!getSoftConstraintViolations(session, candidateSlot).isEmpty()) {
                        continue;
                    }
                    for (Room room : sortedRooms) {
                        if (checkHardConstraints(session, candidateSlot, room)) {
                            timetable.addAssignment(session, candidateSlot, room);
                            placed = true;
                            String suffix = hardRejectsPass1 > 0
                                    ? " (after " + hardRejectsPass1 + " rejected attempt(s))"
                                    : "";
                            if (session.getRequiredRoom() != null) {
                                suffix += " [required room: " + room.getId() + "]";
                            }
                            System.out.println("[OK]   " + session.getId() + " -> " + candidateSlot + ", " + room.getId() + suffix);
                            break;
                        } else {
                            hardRejectsPass1++;
                        }
                    }
                    if (placed) {
                        break;
                    }
                }
            }

            int hardRejectsPass2 = 0;
            String lastViolation = null;
            if (!placed) {
                for (String day : days) {
                    if (placed) {
                        break;
                    }
                    for (int start : candidateStarts) {
                        int end = start + duration;
                        if (end > 17) {
                            continue;
                        }
                        TimeSlot candidateSlot = new TimeSlot(day, start, end);
                        for (Room room : sortedRooms) {
                            String violation = getHardConstraintViolation(session, candidateSlot, room);
                            if (violation == null) {
                                timetable.addAssignment(session, candidateSlot, room);
                                placed = true;
                                String suffix = hardRejectsPass2 > 0
                                        ? " (after " + hardRejectsPass2 + " rejected attempt(s))"
                                        : "";
                                if (session.getRequiredRoom() != null) {
                                    suffix += " [required room: " + room.getId() + "]";
                                }
                                System.out.println("[OK]   " + session.getId() + " -> " + candidateSlot + ", " + room.getId() + suffix);
                                evaluateSoftConstraints(session, candidateSlot);
                                break;
                            } else {
                                hardRejectsPass2++;
                                if (room.isSuitableFor(session) || lastViolation == null) {
                                    lastViolation = violation;
                                }
                            }
                        }
                        if (placed) {
                            break;
                        }
                    }
                }
            }

            if (!placed) {
                String reason = lastViolation != null
                        ? "No conflict-free time slot/room available. Last error: " + lastViolation
                        : "No conflict-free time slot/room available.";
                markUnscheduled(session, "CONSTRAINT", reason);
                System.out.println("[FAIL] " + session.getId() + " -> " + reason);
            }
        }
    }

    public boolean checkHardConstraints(Session session, TimeSlot slot, Room room) {
        return getHardConstraintViolation(session, slot, room) == null;
    }

    public String getHardConstraintViolation(Session session, TimeSlot slot, Room room) {
        if (timetable == null || session == null || slot == null || room == null) {
            return "Invalid session, time slot, or room.";
        }
        if (!slot.isValidWorkingHours()) {
            return "HC-04 Working hours: " + slot + " is outside Monday-Friday 09:00-17:00.";
        }
        if (session.isFixed() && session.getFixedSlot() != null) {
            TimeSlot fixed = session.getFixedSlot();
            if (!fixed.getDay().equalsIgnoreCase(slot.getDay())
                    || fixed.getStartHour() != slot.getStartHour()
                    || fixed.getEndHour() != slot.getEndHour()) {
                return "HC-08 Fixed-time requirement: " + session.getId() + " must stay on " + fixed + ".";
            }
        }
        if (session.getRequiredRoom() != null && !session.getRequiredRoom().equals(room)) {
            return "Special request: " + session.getId() + " must use room " + session.getRequiredRoom().getId() + ".";
        }

        boolean roomTypeOk = session.getType() == 'L'
                ? room.getType().equalsIgnoreCase("Laboratory")
                : (room.getType().equalsIgnoreCase("Classroom") || room.getType().equalsIgnoreCase("Standard"));
        if (!roomTypeOk) {
            String needed = session.getType() == 'L' ? "Laboratory" : "Classroom";
            return "HC-06 Room type: " + room.getId() + " (" + room.getType() + ") does not match required " + needed + ".";
        }

        Course course = session.getCourse();
        if (course != null && room.getCapacity() < course.getStudentCount()) {
            return "HC-05 Room capacity: " + room.getId() + " holds " + room.getCapacity()
                    + ", but " + course.getCode() + " has " + course.getStudentCount() + " students.";
        }
        if (!room.isSuitableFor(session)) {
            return "HC-05/HC-06: Room " + room.getId() + " is not suitable for " + session.getId() + ".";
        }
        if (!room.isAvailable(slot)) {
            return "HC-09 Room availability: " + room.getId() + " is unavailable on " + slot + ".";
        }

        if (course != null) {
            Instructor instructor = course.getInstructor();
            if (instructor != null && !instructor.isAvailable(slot)) {
                return "HC-07 Instructor availability: " + instructor.getName() + " is unavailable on " + slot + ".";
            }
            int year = course.getYearGroup() > 0 ? course.getYearGroup() : course.getYear();
            if (!timetable.isYearGroupFree(year, slot, session)) {
                return "HC-03 Year-group conflict: Year " + year + " already has another session on " + slot + ".";
            }
        }

        for (Session existing : timetable.getAssignments()) {
            if (existing.equals(session) || !existing.isScheduled()) {
                continue;
            }
            TimeSlot existingSlot = existing.getAssignedSlot();
            if (existingSlot != null && existingSlot.overlapsWith(slot)) {
                if (existing.getAssignedRoom() != null && existing.getAssignedRoom().equals(room)) {
                    return "HC-02 Room conflict: " + room.getId() + " is already used by " + existing.getId() + " on " + existingSlot + ".";
                }
                if (course != null && existing.getCourse() != null
                        && course.getInstructor() != null && existing.getCourse().getInstructor() != null
                        && course.getInstructor().equals(existing.getCourse().getInstructor())) {
                    return "HC-01 Instructor conflict: " + course.getInstructor().getName()
                            + " is already teaching " + existing.getId() + " on " + existingSlot + ".";
                }
            }
        }
        return null;
    }

    public void evaluateSoftConstraints(Session session, TimeSlot slot) {
        List<String> softWarnings = getSoftConstraintViolations(session, slot);
        for (String msg : softWarnings) {
            warnings.add(msg);
            System.out.println("[WARN] " + msg);
        }
    }

    public List<String> getSoftConstraintViolations(Session session, TimeSlot slot) {
        List<String> softWarnings = new ArrayList<>();
        if (session == null || slot == null || session.getCourse() == null) {
            return softWarnings;
        }

        Course course = session.getCourse();
        int candidateDay = timetable.getDayIndex(slot.getDay());

        if (!session.isAllowLabBeforeTheory()) {
            for (Session sibling : course.getSessions()) {
                if (sibling.equals(session) || !sibling.isScheduled() || sibling.getAssignedSlot() == null) {
                    continue;
                }
                TimeSlot siblingSlot = sibling.getAssignedSlot();
                int siblingDay = timetable.getDayIndex(siblingSlot.getDay());

                if (session.getKind() == 'L' && sibling.getKind() == 'T') {
                    if (candidateDay < siblingDay || (candidateDay == siblingDay && slot.getStartHour() < siblingSlot.getEndHour())) {
                        softWarnings.add("SC-01: " + session.getId() + " scheduled before theory session " + sibling.getId() + " (" + siblingSlot + ").");
                    }
                } else if (session.getKind() == 'T' && sibling.getKind() == 'L') {
                    if (candidateDay > siblingDay || (candidateDay == siblingDay && slot.getEndHour() > siblingSlot.getStartHour())) {
                        softWarnings.add("SC-01: " + session.getId() + " scheduled after laboratory session " + sibling.getId() + " (" + siblingSlot + ").");
                    }
                }
            }
        }

        Instructor instructor = course.getInstructor();
        if (instructor != null && !instructor.getPreferredSlots().isEmpty() && !instructor.prefers(slot)) {
            softWarnings.add("SC-02: " + session.getId() + " placed on " + slot + "; outside " + instructor.getName() + "'s preferred times.");
        }

        int year = course.getYearGroup() > 0 ? course.getYearGroup() : course.getYear();
        int yearIdx = year - 1;
        if (yearIdx >= 0 && yearIdx < 4 && candidateDay >= 0 && candidateDay < 5) {
            Session[][][] grid = timetable.getYearGrid();
            boolean[] occupied = new boolean[8];
            for (int h = 0; h < 8; h++) {
                Session cell = grid[yearIdx][candidateDay][h];
                if (cell != null && !cell.equals(session)) {
                    occupied[h] = true;
                }
            }
            int startIdx = slot.getStartHour() - 9;
            int endIdx = slot.getEndHour() - 9;
            for (int h = Math.max(0, startIdx); h < Math.min(8, endIdx); h++) {
                occupied[h] = true;
            }

            int first = -1;
            int last = -1;
            for (int h = 0; h < 8; h++) {
                if (occupied[h]) {
                    if (first == -1) {
                        first = h;
                    }
                    last = h;
                }
            }
            if (first != -1) {
                int currentGap = 0;
                int currentStart = -1;
                int maxGap = 0;
                int bestStart = -1;
                int bestEnd = -1;
                for (int h = first; h <= last; h++) {
                    if (!occupied[h]) {
                        if (currentGap == 0) {
                            currentStart = h;
                        }
                        currentGap++;
                        if (currentGap > maxGap) {
                            maxGap = currentGap;
                            bestStart = currentStart;
                            bestEnd = h + 1;
                        }
                    } else {
                        currentGap = 0;
                    }
                }
                if (maxGap >= 2) {
                    softWarnings.add("SC-03: Year " + year + " will have a " + maxGap + "-hour gap on "
                            + slot.getDay() + " (" + String.format("%02d:00-%02d:00", 9 + bestStart, 9 + bestEnd) + ").");
                }
            }
        }

        if (instructor != null) {
            boolean[] instBusy = new boolean[8];
            for (Session existing : timetable.getAssignments()) {
                if (existing.equals(session) || !existing.isScheduled() || existing.getAssignedSlot() == null) {
                    continue;
                }
                if (existing.getCourse() != null && instructor.equals(existing.getCourse().getInstructor())) {
                    TimeSlot existingSlot = existing.getAssignedSlot();
                    if (timetable.getDayIndex(existingSlot.getDay()) == candidateDay) {
                        int sIdx = Math.max(0, existingSlot.getStartHour() - 9);
                        int eIdx = Math.min(8, existingSlot.getEndHour() - 9);
                        for (int h = sIdx; h < eIdx; h++) {
                            instBusy[h] = true;
                        }
                    }
                }
            }
            int sIdx = Math.max(0, slot.getStartHour() - 9);
            int eIdx = Math.min(8, slot.getEndHour() - 9);
            for (int h = sIdx; h < eIdx; h++) {
                instBusy[h] = true;
            }
            int run = 0;
            int maxRun = 0;
            for (int h = 0; h < 8; h++) {
                if (instBusy[h]) {
                    run++;
                    if (run > maxRun) {
                        maxRun = run;
                    }
                } else {
                    run = 0;
                }
            }
            if (maxRun > 4) {
                softWarnings.add("SC-04: " + instructor.getName() + " will have " + maxRun
                        + " consecutive teaching hours on " + slot.getDay() + ".");
            }
        }

        return softWarnings;
    }

    public void scheduleFixedSessions(List<Session> sessions, List<Room> rooms) {
        if (sessions == null || rooms == null) {
            return;
        }
        for (Session session : sessions) {
            if (session != null && session.isFixed() && session.getFixedSlot() != null) {
                TimeSlot targetSlot = session.getFixedSlot();
                Room targetRoom = session.getRequiredRoom();
                boolean placed = false;
                String failReason = null;
                String failType = "CONSTRAINT";

                if (targetRoom != null) {
                    String violation = getHardConstraintViolation(session, targetSlot, targetRoom);
                    if (violation == null) {
                        timetable.addAssignment(session, targetSlot, targetRoom);
                        placed = true;
                        System.out.println("[OK]   " + session.getId() + " -> " + targetSlot + ", " + targetRoom.getId() + " (fixed)");
                        evaluateSoftConstraints(session, targetSlot);
                    } else {
                        failReason = "Fixed time " + targetSlot + " violates " + violation;
                        if (!targetRoom.isSuitableFor(session)) {
                            failType = "NO ROOM";
                        }
                    }
                } else if (!hasAnySuitableRoom(session, rooms)) {
                    failType = "NO ROOM";
                    failReason = buildNoRoomReason(session);
                } else {
                    for (Room room : rooms) {
                        String violation = getHardConstraintViolation(session, targetSlot, room);
                        if (violation == null) {
                            timetable.addAssignment(session, targetSlot, room);
                            placed = true;
                            System.out.println("[OK]   " + session.getId() + " -> " + targetSlot + ", " + room.getId() + " (fixed)");
                            evaluateSoftConstraints(session, targetSlot);
                            break;
                        } else if (room.isSuitableFor(session)) {
                            failReason = "Fixed time " + targetSlot + " violates " + violation;
                        }
                    }
                    if (failReason == null) {
                        failReason = "Fixed time " + targetSlot + " could not be placed in any suitable room.";
                    }
                }

                if (!placed) {
                    markUnscheduled(session, failType, failReason);
                    System.out.println("[FAIL] " + session.getId() + " -> " + failReason);
                }
            }
        }
    }

    public String previewManualMove(Session session, TimeSlot newSlot, Room newRoom) {
        return getHardConstraintViolation(session, newSlot, newRoom);
    }

    public List<String> previewSoftWarnings(Session session, TimeSlot newSlot) {
        return getSoftConstraintViolations(session, newSlot);
    }

    public boolean applyManualMove(Session session, TimeSlot newSlot, Room newRoom) {
        if (getHardConstraintViolation(session, newSlot, newRoom) != null) {
            return false;
        }
        List<String> softWarnings = getSoftConstraintViolations(session, newSlot);
        if (session.isScheduled()) {
            timetable.removeAssignment(session);
        }
        timetable.addAssignment(session, newSlot, newRoom);
        unscheduledSessions.remove(session);
        failureTypes.remove(session);
        failureReasons.remove(session);
        warnings.removeIf(w -> w.startsWith("Unscheduled " + session.getId() + " "));
        for (String w : softWarnings) {
            warnings.add("Manual move (" + session.getId() + "): " + w);
        }
        return true;
    }

    public boolean removeScheduledSession(Session session) {
        if (session == null || !session.isScheduled()) {
            return false;
        }
        timetable.removeAssignment(session);
        markUnscheduled(session, "CONSTRAINT", "Manually removed by coordinator.");
        return true;
    }

    public Session findSessionById(String sessionId) {
        if (sessionId == null) {
            return null;
        }
        String target = sessionId.trim();
        for (Session s : allSessions) {
            if (s.getId().equalsIgnoreCase(target)) {
                return s;
            }
        }
        return null;
    }

    private boolean hasAnySuitableRoom(Session session, List<Room> rooms) {
        for (Room room : rooms) {
            if (session.getRequiredRoom() != null && !session.getRequiredRoom().equals(room)) {
                continue;
            }
            if (room.isSuitableFor(session)) {
                return true;
            }
        }
        return false;
    }

    private String buildNoRoomReason(Session session) {
        int students = session.getCourse() != null ? session.getCourse().getStudentCount() : 0;
        String needed = session.getType() == 'L' ? "laboratory" : "classroom";
        if (session.getRequiredRoom() != null) {
            Room req = session.getRequiredRoom();
            return "HC-05/HC-06: required room " + req.getId() + " (" + req.getType() + ", capacity "
                    + req.getCapacity() + ") is not suitable for " + students + " students (" + needed + ").";
        }
        return "HC-05: no " + needed + " with capacity >= " + students + ".";
    }

    private void markUnscheduled(Session session, String type, String reason) {
        if (!unscheduledSessions.contains(session)) {
            unscheduledSessions.add(session);
        }
        failureTypes.put(session, type);
        failureReasons.put(session, reason);
        warnings.add("Unscheduled " + session.getId() + " [" + type + "]: " + reason);
    }

    public Timetable getTimetable() {
        return timetable;
    }

    public List<Session> getAllSessions() {
        return allSessions;
    }

    public List<Session> getUnscheduledSessions() {
        return unscheduledSessions;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public String getFailureType(Session session) {
        return failureTypes.getOrDefault(session, "CONSTRAINT");
    }

    public String getFailureReason(Session session) {
        return failureReasons.getOrDefault(session, "No valid time slot/room available.");
    }
}
