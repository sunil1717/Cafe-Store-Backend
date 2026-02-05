package com.newonecafe.demo.service;



import com.newonecafe.demo.model.Order;
import com.newonecafe.demo.subModel.NotificationFormate;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class NotificationService {
    private final SimpMessagingTemplate messagingTemplate;

    public void notifyWaiter(String waiterId, Order order,String tableNo,String msg) {

        NotificationFormate noti = new NotificationFormate();
        noti.setOrder(order);
        noti.setTableNo(tableNo);
        noti.setMsg(msg);
        messagingTemplate.convertAndSend(
                "/topic/waiter/" + waiterId,
                noti

        );
    }

    public void notifyKitchen(Order order , String waiterName,String msg){
        NotificationFormate ns = new NotificationFormate();
        ns.setOrder(order);
        ns.setWaiterName(waiterName);
        ns.setMsg(msg);

        messagingTemplate.convertAndSend(
                "/topic/kitchen" ,ns
        );

    }

}
