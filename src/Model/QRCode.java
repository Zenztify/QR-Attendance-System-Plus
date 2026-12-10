package Model;

import java.time.LocalDateTime;

public class QRCode {
    private String qrID;
    private String sessionID;
    private LocalDateTime createdDateAndTime;
    private LocalDateTime expiryDateandTime;

    public QRCode(){}

    public String getQrID() {
        return qrID;
    }
    public LocalDateTime getCreatedDateAndTime() {
        return createdDateAndTime;
    }
    public LocalDateTime getExpiryDateandTime(){
        return expiryDateandTime;
    }
    public void setQrID(String qrID) {
        this.qrID = qrID;
    }
    public void setCreatedDateAndTime(LocalDateTime createdDateAndTime) {
        this.createdDateAndTime = createdDateAndTime;
    }
    public String getSessionID() {
        return sessionID;
    }

    public void setSessionID(String sessionID) {
        this.sessionID = sessionID;
    }

    public void setExpiryDateandTime(LocalDateTime expiryDateandTime) {
        this.expiryDateandTime = expiryDateandTime;
    }
    public boolean isExpired(LocalDateTime currentTime) {
        return currentTime.isAfter(expiryDateandTime);
    }


}
