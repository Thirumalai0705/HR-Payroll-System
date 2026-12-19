import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.io.Console;

public class GeneratePasswordHash {
    public static void main(String[] args) {
        Console console = System.console();

        if (console == null) {
            System.out.println("Please run this from PowerShell.");
            return;
        }

        char[] password = console.readPassword("Enter new admin password: ");

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode(new String(password));

        System.out.println("BCrypt Hash: " + hash);

        java.util.Arrays.fill(password, ' ');
    }
}