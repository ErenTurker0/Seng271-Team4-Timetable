import java.util.ArrayList;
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

    public boolean checkHardConstraints(Session session, TimeSlot slot, Room room) {
        if (timetable == null || session == null || slot == null || room == null) {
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
