package demo.dividend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Starts the embedded Tomcat. Replaces web.xml, the Spring XML files and the separate Tomcat install. */
@SpringBootApplication
public class DividendTrackerApplication {
    public static void main(String[] args) {
        SpringApplication.run(DividendTrackerApplication.class, args);
    }
}
