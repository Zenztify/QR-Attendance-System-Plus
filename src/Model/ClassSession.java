package Model;

import java.time.LocalDateTime;

public class ClassSession {
    private String sessionID;
    private LocalDateTime sessionDateTime;

    public ClassSession(){}

    public String getSessionID() {
        return sessionID;
    }

    public LocalDateTime getSessionDateTime() {
        return sessionDateTime;
    }

    public void setSessionID(String sessionID) {
        this.sessionID = sessionID;
    }

    public void setSessionDateTime(LocalDateTime sessionDateTime) {
        this.sessionDateTime = sessionDateTime;
    }
    public void rescheduleSession(LocalDateTime newTime){}
}
