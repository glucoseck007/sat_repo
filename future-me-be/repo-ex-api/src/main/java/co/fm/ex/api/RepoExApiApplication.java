package co.fm.ex.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EntityScan(basePackages = {"co.fm.ex.common.entity"})
@EnableJpaRepositories(basePackages = {"co.fm.ex.common.repository"})
@EnableMongoRepositories(basePackages = "co.fm.ex.common.repository")
@ComponentScan(basePackages = {"co.fm"})
public class RepoExApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(RepoExApiApplication.class, args);
    }

}
