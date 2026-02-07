package com.newonecafe.demo.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MongoForceConfig {
    @Bean
    public MongoClient mongoClient(){
        return MongoClients.create(
                "mongodb+srv://oysunil2664_db_user:LDTr7H1NHmYu8kLy@cluster0.05hkxer.mongodb.net/cafe?appName=Cluster0"
        );
    }
}
