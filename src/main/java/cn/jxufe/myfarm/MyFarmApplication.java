package cn.jxufe.myfarm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan("cn.jxufe")
@EntityScan({"cn.jxufe.bean", "cn.jxufe.entity"})
@EnableJpaRepositories("cn.jxufe.dao")
public class MyFarmApplication {

    public static void main(String[] args) {
        SpringApplication.run(MyFarmApplication.class, args);
    }

}
