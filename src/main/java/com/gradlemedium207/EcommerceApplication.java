package com.gradlemedium207;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
    "com.gradlemedium207",
    "com.gradlemedium207.common",
    "com.gradlemedium207.usermanagement",
    "com.gradlemedium207.productcatalog",
    "com.gradlemedium207.orderprocessing",
    "com.gradlemedium207.paymentgateway"
})
public class EcommerceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceApplication.class, args);
    }
}