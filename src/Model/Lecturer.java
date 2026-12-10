package Model;

import java.util.ArrayList;

public class Lecturer extends SystemUser{
    private String lecturerID;
    private ArrayList<Course> coursesTaught;

    public Lecturer(){}

    public String getLecturerID() {
        return lecturerID;
    }
    public ArrayList<Course> getCoursesTaught() {
        return coursesTaught;
    }
    public void setLecturerID(String lecturerID) {
        this.lecturerID = lecturerID;
    }
    public void setCoursesTaught(ArrayList<Course> coursesTaught) {
        this.coursesTaught = coursesTaught;
    }
}
