package Controller;

import Model.Administrator;
import Model.Lecturer;
import Model.Student;
import Model.SystemUser;

public class LoginController {

    public SystemUser login(String username, String password) {

        if (username.equals("admin") && password.equals("1234")) {
            Administrator admin = new Administrator();
            admin.setName("Administrator");
            return admin;
        }

        if (username.equals("lecturer") && password.equals("1234")) {
            Lecturer lecturer = new Lecturer();
            lecturer.setName("Dr Sa'adah");
            return lecturer;
        }

        if (username.equals("aisha") && password.equals("1234")) {
            Student student = new Student();
            student.setName("Aisha Bah");
            student.setMatricNo("S003");
            return student;
        }

        if (username.equals("haiqal") && password.equals("1234")) {
            Student student = new Student();
            student.setName("Norhaiqal Md Zin");
            student.setMatricNo("S004");
            return student;
        }

        if (username.equals("wangtao") && password.equals("1234")) {
            Student student = new Student();
            student.setName("Wang Tao");
            student.setMatricNo("S001");
            return student;
        }

        if (username.equals("yanning") && password.equals("1234")) {
            Student student = new Student();
            student.setName("Yan Ning");
            student.setMatricNo("S002");
            return student;
        }

        return null;
    }
}