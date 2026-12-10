package Model;

public class Administrator extends SystemUser {
    private String adminID;

    public Administrator(){}

    public String getAdminID() {
        return adminID;
    }
    public void setAdminID(String adminID){
        this.adminID = adminID;
    }
}
