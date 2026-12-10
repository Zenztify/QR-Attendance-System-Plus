package Model;

import java.time.LocalDateTime;

public class AttendanceRecord {

    private int attendanceID;
    private String matricNo;
    private String sessionID;
    private String courseCode;
    private LocalDateTime scanTime;
    private String status;
    private String studentName;

    public AttendanceRecord() {}

    public String getCourseCode() {
        return courseCode;
    }
    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getStudentName() {return studentName;}
    public void setStudentName(String studentName) { this.studentName = studentName;}

    public int getAttendanceID() {
        return attendanceID;
    }
    public void setAttendanceID(int attendanceID) {
        this.attendanceID = attendanceID;
    }

    public String getMatricNo() {
        return matricNo;
    }
    public void setMatricNo(String matricNo) {
        this.matricNo = matricNo;
    }

    public String getSessionID() {
        return sessionID;
    }
    public void setSessionID(String sessionID) {
        this.sessionID = sessionID;
    }

    public LocalDateTime getScanTime() {
        return scanTime;
    }
    public void setScanTime(LocalDateTime scanTime) {
        this.scanTime = scanTime;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }

    public void updateStatus(String status) {
        this.status = status;
    }
}