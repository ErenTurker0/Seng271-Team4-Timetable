import java.util.ArrayList;
import java.util.List;

public class DataManager {
    private List<Course> courses;
    private List<Room> rooms;
    private List<Instructor> instructors;

    public DataManager() {
        this.courses = new ArrayList<>();
        this.rooms = new ArrayList<>();
        this.instructors = new ArrayList<>();
    }

    public void loadAllData(String dataDir) {
    }
}
