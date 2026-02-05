package com.newonecafe.demo.subModel;

import com.newonecafe.demo.model.Order;
import lombok.Data;

@Data
public class NotificationFormate {
    private Order order;
    private  String waiterName;
    private String tableNo;
    private String msg;

}
