import java.util.ArrayList;
import java.util.List;

public class Course {
    private String code;
    private String title;
    private int yearGroup;
    private Instructor instructor;
    private int theoryHours;
    private int labHours;
    private int studentCount;
    private List<Session> sessions;

    public Course(String code, String title, int yearGroup, Instructor instructor, int theoryHours, int labHours, int studentCount) {
        this.code = code;
        this.title = title;
        this.yearGroup = yearGroup;
        this.instructor = instructor;
        this.theoryHours = theoryHours;
        this.labHours = labHours;
        this.studentCount = studentCount;
        this.sessions = new ArrayList<>();

        if (theoryHours > 0) {
            this.sessions.add(new Session(this, 'T', theoryHours));
        }
        if (labHours > 0) {
            this.sessions.add(new Session(this, 'L', labHours));
        }
    }

    public List<Session> getSessions() {
        return sessions;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public int getYearGroup() {
        return yearGroup;
    }

    public int getYear() {
        return yearGroup;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public int getTheoryHours() {
        return theoryHours;
    }

    public int getLabHours() {
        return labHours;
    }

    public int getStudentCount() {
        return studentCount;
    }
}