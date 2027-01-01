package com.example.javaproject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
public class JavaprojectApplication extends SpringBootServletInitializer {

//    @Override
//    protected SpringApplicationBuilder configure(
//            SpringApplicationBuilder application) {
//        return application.sources(JavaprojectApplication.class);
//    }

    public static void main(String[] args) {
        SpringApplication.run(JavaprojectApplication.class, args);
//       ConfigurableApplicationContext context = SpringApplication.run(JavaprojectApplication.class, args);
//       ConfigurableEnvironment env = context.getEnvironment();
//       System.out.println(env.getActiveProfiles()[0]);
//       System.out.println(env.getProperty("server.port"));

    }

    @Bean
    public PlatformTransactionManager getTransactionManager(MongoDatabaseFactory dbFactory) {
        return new MongoTransactionManager(dbFactory);
    }
}