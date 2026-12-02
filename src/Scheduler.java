import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Scheduler {
    private Timetable timetable;
    private List<Session> unscheduledSessions;
    private List<String> warnings;

    public Scheduler() {
        this.timetable = new Timetable();
        this.unscheduledSessions = new ArrayList<>();
        this.warnings = new ArrayList<>();
    }

    public void generateTimetable() {
    }

    public void generateTimetable(List<Course> courses, List<Room> rooms) {
        this.timetable = new Timetable();
        this.unscheduledSessions = new ArrayList<>();
        this.warnings = new ArrayList<>();

        if (courses == null || rooms == null || courses.isEmpty() || rooms.isEmpty()) {
            warnings.add("Cannot generate timetable: courses or rooms list is empty.");
            return;
        }

        List<Session> allSessions = new ArrayList<>();
        for (Course course : courses) {
            for (Session session : course.getSessions()) {
                session.unassign();
                allSessions.add(session);
            }
        }

        scheduleFixedSessions(allSessions, rooms);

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

        for (Session session : remaining) {
            boolean placed = false;
            int duration = session.getDurationHours();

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
                    if (!isSequenceValid(session, candidateSlot)) {
                        continue;
                    }
                    for (Room room : rooms) {
                        if (checkHardConstraints(session, candidateSlot, room)) {
                            timetable.addAssignment(session, candidateSlot, room);
                            placed = true;
                            break;
                        }
                    }
                    if (placed) {
                        break;
                    }
                }
            }

            if (!placed) {
                unscheduledSessions.add(session);
                warnings.add("Could not schedule " + session.getId() + " (" + buildFailureReason(session, rooms) + ")");
            }
        }
    }

    private boolean isSequenceValid(Session session, TimeSlot candidateSlot) {
        if (session.getKind() != 'L' || session.isAllowLabBeforeTheory() || session.getCourse() == null) {
            return true;
        }
        for (Session sibling : session.getCourse().getSessions()) {
            if (sibling.getKind() == 'T' && sibling.isScheduled() && sibling.getAssignedSlot() != null) {
                int theoryDay = dayToOrder(sibling.getAssignedSlot().getDay());
                int labDay = dayToOrder(candidateSlot.getDay());
                if (labDay < theoryDay) {
                    return false;
                }
                if (labDay == theoryDay && candidateSlot.getStartHour() < sibling.getAssignedSlot().getEndHour()) {
                    return false;
                }
            }
        }
        return true;
    }

    private int dayToOrder(String day) {
        if (day == null) {
            return -1;
        }
        switch (day.trim().toLowerCase()) {
            case "monday":
                return 0;
            case "tuesday":
                return 1;
            case "wednesday":
                return 2;
            case "thursday":
                return 3;
            case "friday":
                return 4;
            default:
                return -1;
        }
    }

    private String buildFailureReason(Session session, List<Room> rooms) {
        boolean anySuitableRoom = false;
        for (Room room : rooms) {
            if (session.getRequiredRoom() != null && !session.getRequiredRoom().equals(room)) {
                continue;
            }
            if (room.isSuitableFor(session)) {
                anySuitableRoom = true;
                break;
            }
        }
        if (!anySuitableRoom) {
            int count = session.getCourse() != null ? session.getCourse().getStudentCount() : 0;
            return "no room with sufficient capacity/type for " + count + " students";
        }
        return "no conflict-free time slot available";
    }

    public boolean checkHardConstraints(Session session, TimeSlot slot, Room room) {
        if (timetable == null || session == null || slot == null || room == null) {
            return false;
        }
        if (session.getRequiredRoom() != null && !session.getRequiredRoom().equals(room)) {
            return false;
        }
        if (!slot.isValidWorkingHours()) {
            return false;
        }
        if (!room.isSuitableFor(session) || !room.isAvailable(slot)) {
            return false;
        }

        Course course = session.getCourse();
        if (course != null) {
            int year = course.getYearGroup() > 0 ? course.getYearGroup() : course.getYear();
            if (!timetable.isYearGroupFree(year, slot)) {
                return false;
            }
            Instructor instructor = course.getInstructor();
            if (instructor != null && !instructor.isAvailable(slot)) {
                return false;
            }
        }

        for (Session existing : timetable.getAssignments()) {
            if (existing.equals(session) || !existing.isScheduled()) {
                continue;
            }
            TimeSlot existingSlot = existing.getAssignedSlot();
            if (existingSlot != null && existingSlot.overlapsWith(slot)) {
                if (existing.getAssignedRoom() != null && existing.getAssignedRoom().equals(room)) {
                    return false;
                }
                if (course != null && existing.getCourse() != null
                        && course.getInstructor() != null && existing.getCourse().getInstructor() != null
                        && course.getInstructor().equals(existing.getCourse().getInstructor())) {
                    return false;
                }
            }
        }
        return true;
    }

    public void evaluateSoftConstraints(Session session, TimeSlot slot) {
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

                if (targetRoom != null) {
                    if (checkHardConstraints(session, targetSlot, targetRoom)) {
                        timetable.addAssignment(session, targetSlot, targetRoom);
                        placed = true;
                    }
                } else {
                    for (Room room : rooms) {
                        if (checkHardConstraints(session, targetSlot, room)) {
                            timetable.addAssignment(session, targetSlot, room);
                            placed = true;
                            break;
                        }
                    }
                }

                if (!placed) {
                    if (!unscheduledSessions.contains(session)) {
                        unscheduledSessions.add(session);
                    }
                    warnings.add("Fixed session could not be placed: " + session.getId());
                }
            }
        }
    }

    public Timetable getTimetable() {
        return timetable;
    }

    public List<Session> getUnscheduledSessions() {
        return unscheduledSessions;
    }

    public List<String> getWarnings() {
        return warnings;
    }
}