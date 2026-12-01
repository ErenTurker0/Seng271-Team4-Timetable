public class Session {
    private String id;
    private Course course;
    private char kind;
    private int durationHours;
    private TimeSlot assignedSlot;
    private Room assignedRoom;
    private boolean isFixed;
    private TimeSlot fixedSlot;
    private Room requiredRoom;
    private boolean allowLabBeforeTheory;

    public Session(String id, char kind, int durationHours) {
        this.id = id;
        this.kind = kind;
        this.durationHours = durationHours;
        this.isFixed = false;
        this.allowLabBeforeTheory = false;
    }

    public Session(Course course, char kind, int durationHours) {
        this.course = course;
        this.id = course.getCode() + "-" + kind;
        this.kind = kind;
        this.durationHours = durationHours;
        this.isFixed = false;
        this.allowLabBeforeTheory = false;
    }

    public boolean isScheduled() {
        return assignedSlot != null && assignedRoom != null;
    }

    public void assign(TimeSlot slot, Room room) {
        this.assignedSlot = slot;
        this.assignedRoom = room;
    }

    public void unassign() {
        this.assignedSlot = null;
        this.assignedRoom = null;
    }

    public String getId() {
        return id;
    }

    public String getSessionId() {
        return id;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public char getKind() {
        return kind;
    }

    public char getType() {
        return kind;
    }

    public int getDurationHours() {
        return durationHours;
    }

    public TimeSlot getAssignedSlot() {
        return assignedSlot;
    }

    public Room getAssignedRoom() {
        return assignedRoom;
    }

    public boolean isFixed() {
        return isFixed;
    }

    public void setFixed(boolean fixed) {
        isFixed = fixed;
    }

    public TimeSlot getFixedSlot() {
        return fixedSlot;
    }

    public void setFixedSlot(TimeSlot fixedSlot) {
        this.fixedSlot = fixedSlot;
    }

    public Room getRequiredRoom() {
        return requiredRoom;
    }

    public void setRequiredRoom(Room requiredRoom) {
        this.requiredRoom = requiredRoom;
    }

    public boolean isAllowLabBeforeTheory() {
        return allowLabBeforeTheory;
    }

    public void setAllowLabBeforeTheory(boolean allowLabBeforeTheory) {
        this.allowLabBeforeTheory = allowLabBeforeTheory;
    }
}