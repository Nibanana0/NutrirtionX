package org.fcy;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("org.fcy.mapper")
public class NutritionXApplication {

    public static void main(String[] args) {
        SpringApplication.run(NutritionXApplication.class, args);
    }

}
