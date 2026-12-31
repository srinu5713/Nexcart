package com.nexcart.seller_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class SellerServiceApplication {

    public static void main(String[] args) {
        // The JDBC driver sends the JVM time zone to PostgreSQL 17, which rejects the old name "Asia/Calcutta".
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(SellerServiceApplication.class, args);
    }
}
