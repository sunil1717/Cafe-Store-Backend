package com.newonecafe.demo.scheduler;


import com.newonecafe.demo.model.Waiter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WaiterScheduler {

    private final MongoTemplate mongoTemplate;
    @Scheduled(cron = "0 0 0 * * ?", zone = "Asia/Kolkata")
    public void resetTodayServedOrders() {

        mongoTemplate.updateMulti(
                new Query(),
                new Update().set("todayServedOrders", 0),
                Waiter.class
        );

        System.out.println("✅ todayServedOrders reset to 0");
    }
}
