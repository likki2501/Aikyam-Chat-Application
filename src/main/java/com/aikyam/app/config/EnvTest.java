package com.aikyam.app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class EnvTest {

    @Value("${DATABASE_URL}")
    private String dbUrl;

    @PostConstruct
    public void test() {
        System.out.println("DB URL = " + dbUrl);
    }
}

