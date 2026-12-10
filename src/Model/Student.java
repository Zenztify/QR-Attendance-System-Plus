package Model;

import java.util.ArrayList;

public class Student extends SystemUser{
    private String matricNo;
    private ArrayList<Course> coursesRegistered;

    public Student(){}

    public String getMatricNo() {
        return matricNo;
    }
    public ArrayList<Course> getCoursesRegistered() {
        return coursesRegistered;
    }
    public void setMatricNo(String matricNo) {
        this.matricNo = matricNo;
    }
    public void setCoursesRegistered(ArrayList<Course> coursesRegistered) {
        this.coursesRegistered = coursesRegistered;
    }
}
