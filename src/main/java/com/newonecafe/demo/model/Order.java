package com.newonecafe.demo.model;

import com.newonecafe.demo.subModel.MenuItems;
import com.newonecafe.demo.subModel.orderStatus;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "order")
@CompoundIndex(name = "createdAt_waiter_idx", def = "{'createdAt': 1, 'waiterId': 1}")
@Data
public class Order {
    @Id
    private  String id;

    private int personCount;
    private String contactInfo;

    private List<MenuItems> items;

    private double totalAmount;

    private String tableId;
    private String tableNo;

    private String waiterId;

    private boolean ready=false;

    private orderStatus status;

    private boolean waiterRated = false;
    private boolean menuRated = false;

    private LocalDateTime createdAt;


}
