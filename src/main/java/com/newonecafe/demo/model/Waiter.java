package com.newonecafe.demo.model;


import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "waiter")
@Data
public class Waiter {
    @Id
    private String id;

    private String name;
    private String profilePic;

    @Indexed(unique = true)
    private String phoneNumber;
    private String password;




    private boolean isAvailable = false;
    private  int todayServedOrders;

    private  double rating;
    private  int totalUser;
    private  int totalRating;

}
