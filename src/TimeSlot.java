public class TimeSlot {
    private String day;
    private int startHour;
    private int endHour;

    public TimeSlot(String day, int startHour, int endHour) {
        this.day = day;
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public boolean overlapsWith(TimeSlot other) {
        return false;
    }
}