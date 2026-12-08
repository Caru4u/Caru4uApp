package Caru4u.Order_Servivce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class OrderServivceApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrderServivceApplication.class, args);
	}

}
