import java.util.ArrayList;
import java.util.List;

public class Room {
    private String id;
    private String type;
    private int capacity;
    private List<TimeSlot> unavailableSlots;

    public Room(String id, String type, int capacity) {
        this.id = id;
        this.type = type;
        this.capacity = capacity;
        this.unavailableSlots = new ArrayList<>();
    }

    public boolean isSuitableFor(Session session) {
        if (session == null || session.getCourse() == null) {
            return false;
        }
        if (this.capacity < session.getCourse().getStudentCount()) {
            return false;
        }
        if (session.getType() == 'L') {
            return this.type.equalsIgnoreCase("Laboratory");
        }
        return this.type.equalsIgnoreCase("Classroom") || this.type.equalsIgnoreCase("Standard");
    }

    public boolean isAvailable(TimeSlot slot) {
        for (TimeSlot blocked : unavailableSlots) {
            if (blocked.overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }

    public void addUnavailableSlot(TimeSlot slot) {
        if (slot != null) {
            unavailableSlots.add(slot);
        }
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

    public List<TimeSlot> getUnavailableSlots() {
        return unavailableSlots;
    }
}