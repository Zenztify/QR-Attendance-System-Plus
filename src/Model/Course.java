package Model;

public class Course {
    private String courseCode;
    private String courseName;
    private Lecturer lecturer;

    public Course(){}
    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getCourseName() {
        return courseName;
    }

    public Lecturer getLecturer() {return lecturer;}

    public void setLecturer(Lecturer lecturer) {this.lecturer = lecturer;}
}
