public class Session {
    private String id;
    private char kind;
    private int durationHours;
    private TimeSlot assignedSlot;
    private Room assignedRoom;
    private boolean isFixed;

    public Session(String id, char kind, int durationHours) {
        this.id = id;
        this.kind = kind;
        this.durationHours = durationHours;
        this.isFixed = false;
    }

    public boolean isScheduled() {
        return assignedSlot != null && assignedRoom != null;
    }

    public void assign(TimeSlot slot, Room room) {
        this.assignedSlot = slot;
        this.assignedRoom = room;
    }
}
