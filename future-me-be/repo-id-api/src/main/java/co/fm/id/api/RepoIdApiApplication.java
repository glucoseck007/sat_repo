package co.fm.id.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = {"co.fm.id.common.entity"})
@EnableJpaRepositories(basePackages = {"co.fm.id.common.repository"})
@ComponentScan(basePackages = {"co.fm"})
public class RepoIdApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(RepoIdApiApplication.class, args);
    }

}
