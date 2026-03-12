package co.fm.tms.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EntityScan(basePackages = {"co.fm.tms.common.entity"})
@EnableMongoRepositories(basePackages = "co.fm.tms.common.repository")
@ComponentScan(basePackages = {"co.fm"})
public class RepoTmsApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(RepoTmsApiApplication.class, args);
    }

}
