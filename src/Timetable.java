import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class Timetable {
    private List<Session> assignments;
    private Session[][][] yearGrid;

    public Timetable() {
        this.assignments = new ArrayList<>();
        this.yearGrid = new Session[4][5][8];
    }

    public void addAssignment(Session session, TimeSlot slot, Room room) {
        if (session == null || slot == null || room == null || !slot.isValidWorkingHours()) {
            return;
        }

        int yearIdx = getYearIndex(session);
        int dayIdx = getDayIndex(slot.getDay());
        int startIdx = slot.getStartHour() - 9;
        int endIdx = slot.getEndHour() - 9;

        if (yearIdx < 0 || yearIdx >= 4 || dayIdx < 0 || dayIdx >= 5 || startIdx < 0 || endIdx > 8 || startIdx >= endIdx) {
            return;
        }

        session.assign(slot, room);
        if (!assignments.contains(session)) {
            assignments.add(session);
        }

        for (int h = startIdx; h < endIdx; h++) {
            yearGrid[yearIdx][dayIdx][h] = session;
        }
    }


    public boolean isYearGroupFree(int year, TimeSlot slot) {
        //return false;

        int yearIdx = year - 1;
        int dayIdx = getDayIndex(slot.getDay());
        int startIdx = slot.getStartHour() - 9;
        int endIdx = slot.getEndHour() - 9;

        if (yearIdx < 0 || yearIdx >= 4 || dayIdx < 0 || dayIdx >= 5 || startIdx < 0 || endIdx > 8 || startIdx >= endIdx) {
            return false;
        }

        for (int h = startIdx; h < endIdx; h++) {
            if (yearGrid[yearIdx][dayIdx][h] != null) {
                return false;
            }
        }
        return true;
    }


    private int getYearIndex(Session session) {
        if (session.getCourse() == null) {
            return -1;
        }
        return session.getCourse().getYear() - 1;
    }

    private int getDayIndex(String day) {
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

    public List<Session> getAssignments() {
        return Collections.unmodifiableList(assignments);
    }

    public Session[][][] getYearGrid() {
        return yearGrid;
    }
}