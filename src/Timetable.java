import java.util.ArrayList;
import java.util.List;

public class Timetable {
    private List<Session> assignments;
    private Session[][][] yearGrid;

    public Timetable() {
        this.assignments = new ArrayList<>();
        this.yearGrid = new Session[4][5][8];
    }

    public void addAssignment(Session session, TimeSlot slot, Room room) {
    }

    public boolean isYearGroupFree(int year, TimeSlot slot) {
        return false;
    }
}