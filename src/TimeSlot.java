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
        if (other == null || !this.day.equalsIgnoreCase(other.day)) {
            return false;
        }
        return this.startHour < other.endHour && other.startHour < this.endHour;
    }

    public boolean isValidWorkingHours() {
        boolean validDay = day.equalsIgnoreCase("Monday")
                || day.equalsIgnoreCase("Tuesday")
                || day.equalsIgnoreCase("Wednesday")
                || day.equalsIgnoreCase("Thursday")
                || day.equalsIgnoreCase("Friday");
        return validDay && startHour >= 9 && endHour <= 17 && startHour < endHour;
    }

    public String getDay() {
        return day;
    }

    public int getStartHour() {
        return startHour;
    }

    public int getEndHour() {
        return endHour;
    }

    @Override
    public String toString() {
        return String.format("%s %02d:00-%02d:00", day, startHour, endHour);
    }
}