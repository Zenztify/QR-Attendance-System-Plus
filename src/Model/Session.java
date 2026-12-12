package Model;

public class Session {

    public static String currentUserName;
    public static String currentMatricNo;
    public static String currentLecturerID;
    public static String currentAdminID;
    public static String currentRole;

    public static void clear() {
        currentUserName = null;
        currentMatricNo = null;
        currentLecturerID = null;
        currentAdminID = null;
        currentRole = null;
    }
}