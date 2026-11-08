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
        return false;
    }

    public void evaluateSoftConstraints(Session session, TimeSlot slot) {
    }
}
