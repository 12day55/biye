package edu.nuc.powerimsback;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("edu.nuc.powerimsback.mapper")
public class PowerImsBackApplication {

    public static void main(String[] args) {
        SpringApplication.run(PowerImsBackApplication.class, args);
    }
}
