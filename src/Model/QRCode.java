package Model;

import java.time.LocalDateTime;

public class QRCode {
    private String qrID;
    private String sessionID;
    private String token;
    private boolean active = true;
    private LocalDateTime createdDateAndTime;
    private LocalDateTime expiryDateandTime;

    public QRCode() {}

    public String getQrID() {
        return qrID;
    }

    public void setQrID(String qrID) {
        this.qrID = qrID;
    }

    public String getSessionID() {
        return sessionID;
    }

    public void setSessionID(String sessionID) {
        this.sessionID = sessionID;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedDateAndTime() {
        return createdDateAndTime;
    }

    public void setCreatedDateAndTime(LocalDateTime createdDateAndTime) {
        this.createdDateAndTime = createdDateAndTime;
    }

    public LocalDateTime getExpiryDateandTime() {
        return expiryDateandTime;
    }

    public void setExpiryDateandTime(LocalDateTime expiryDateandTime) {
        this.expiryDateandTime = expiryDateandTime;
    }

    public boolean isExpired(LocalDateTime currentTime) {
        return expiryDateandTime != null && currentTime.isAfter(expiryDateandTime);
    }
}
