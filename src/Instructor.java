import java.util.ArrayList;
import java.util.List;

public class Instructor {
    private String id;
    private String name;
    private List<TimeSlot> unavailableSlots;
    private List<TimeSlot> preferredSlots;

    public Instructor(String id, String name) {
        this.id = id;
        this.name = name;
        this.unavailableSlots = new ArrayList<>();
        this.preferredSlots = new ArrayList<>();
    }

    public boolean isAvailable(TimeSlot slot) {
        for (TimeSlot blocked : unavailableSlots) {
            if (blocked.overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }

    public boolean prefers(TimeSlot slot) {
        if (preferredSlots.isEmpty()) {
            return true;
        }
        for (TimeSlot preferred : preferredSlots) {
            if (preferred.overlapsWith(slot)) {
                return true;
            }
        }
        return false;
    }

    public void addUnavailableSlot(TimeSlot slot) {
        if (slot != null) {
            unavailableSlots.add(slot);
        }
    }

    public void addPreferredSlot(TimeSlot slot) {
        if (slot != null) {
            preferredSlots.add(slot);
        }
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<TimeSlot> getUnavailableSlots() {
        return unavailableSlots;
    }

    public List<TimeSlot> getPreferredSlots() {
        return preferredSlots;
    }
}