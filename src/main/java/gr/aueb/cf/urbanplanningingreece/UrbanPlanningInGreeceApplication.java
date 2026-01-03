package gr.aueb.cf.urbanplanningingreece;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class UrbanPlanningInGreeceApplication {

	public static void main(String[] args) {
		SpringApplication.run(UrbanPlanningInGreeceApplication.class, args);
	}

}


