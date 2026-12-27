package BugTrackingSystem.BugTracker;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        System.out.println("Admin : " + encoder.encode("admin123"));
        System.out.println("Developer : " + encoder.encode("dev123"));
        System.out.println("Tester : " + encoder.encode("test123"));

    }

}