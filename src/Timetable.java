import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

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

    public void removeAssignment(Session session) {
        if (session == null) {
            return;
        }
        for (int y = 0; y < 4; y++) {
            for (int d = 0; d < 5; d++) {
                for (int h = 0; h < 8; h++) {
                    if (session.equals(yearGrid[y][d][h])) {
                        yearGrid[y][d][h] = null;
                    }
                }
            }
        }
        assignments.remove(session);
        session.unassign();
    }

    public boolean isYearGroupFree(int year, TimeSlot slot) {
        return isYearGroupFree(year, slot, null);
    }

    public boolean isYearGroupFree(int year, TimeSlot slot, Session excluded) {
        if (slot == null) {
            return false;
        }

        int yearIdx = year - 1;
        int dayIdx = getDayIndex(slot.getDay());
        int startIdx = slot.getStartHour() - 9;
        int endIdx = slot.getEndHour() - 9;

        if (yearIdx < 0 || yearIdx >= 4 || dayIdx < 0 || dayIdx >= 5 || startIdx < 0 || endIdx > 8 || startIdx >= endIdx) {
            return false;
        }

        for (int h = startIdx; h < endIdx; h++) {
            Session occupying = yearGrid[yearIdx][dayIdx][h];
            if (occupying != null && !occupying.equals(excluded)) {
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

    public int getDayIndex(String day) {
        if (day == null) {
            return -1;
        }
        switch (day.trim().toLowerCase(Locale.ENGLISH)) {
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
