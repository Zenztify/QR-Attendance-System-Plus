package Model;

public class SystemUser {
    protected String name;
    protected String password;
    protected String email;
    private int userID;

    public SystemUser(){}

    public String getName() {
        return name;
    }
    public String getEmail() {
        return email;
    }
    public String getPassword() {
        return password;
    }
    public void setName(String name) {
        this.name = name;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public int getUserID() {return userID;}
    public void setUserID(int userID) {this.userID = userID;}
}
