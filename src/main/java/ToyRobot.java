import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "api")
public class ToyRobot {

    public static void main(String[] args) {
        SpringApplication.run(ToyRobot.class, args);
    }
}
