package si.skinstructor.booking; //mora biti isto ime kot je PATH

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication // pove da je to začetna točka aplikacije, tu more bit controller...
public class BookingApplication { // isti ime kot je datoteka

    public static void main(String[] args) {
        SpringApplication.run(BookingApplication.class, args);
    }
}