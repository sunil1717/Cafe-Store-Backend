package com.newonecafe.demo.controller;

import com.newonecafe.demo.model.Order;
import com.newonecafe.demo.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;


    @PostMapping("/place")
    public ResponseEntity<?> placeOrder(
            @RequestBody Order order,
            @RequestParam double latitude,
            @RequestParam double longitude
    ) {
        try {
            return ResponseEntity.ok(
                    orderService.placeOrder(order, latitude, longitude)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", e.getMessage())
            );
        }
    }
    @PostMapping("/ready/{id}")
    public ResponseEntity<?> orderReady(@PathVariable String id){
        try {
            return ResponseEntity.ok(orderService.orderReady(id));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(
                    Map.of("error", e.getMessage())
            );
        }
    }
    @PostMapping("/served/{id}")
    public ResponseEntity<?> orderServed(@PathVariable String id){
        try {
            return ResponseEntity.ok(orderService.orderServed(id));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(
                    Map.of("error", e.getMessage())
            );
        }
    }
    @GetMapping("/by-ready")
    public ResponseEntity<?> getOrderByReady(@RequestBody boolean type){
        try {
            return ResponseEntity.ok(orderService.getByReady(type));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(
                    Map.of("error",e.getMessage())
            );
        }

    }
    @GetMapping("/waiter-id/{id}")
    public ResponseEntity<?> getOrderByWaiterId(@PathVariable String id){
        try {
            return ResponseEntity.ok(orderService.getByWaiterId(id));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(
                    Map.of("error",e.getMessage())
            );
        }

    }



    //  Get today's order by contactInfo
    @GetMapping("/today/contact/{contactInfo}")
    public ResponseEntity<?> getTodayOrdersByContact(
            @PathVariable String contactInfo
    ) {
        try {
            List<Order> orders =
                    orderService.getTodayOrdersByContact(contactInfo);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //  Get today's order by order ID
    @GetMapping("/today/{orderId}")
    public ResponseEntity<?> getTodayOrderById(
            @PathVariable String orderId
    ) {
        try {
            return orderService.getTodayOrderById(orderId)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    //  Get today's order by waiter ID and ready type
    @GetMapping("/today/by-waiter/{waiterId}")
    public ResponseEntity<?> getTodayOrderByWaiterIdAndReady(
            @PathVariable String waiterId,
            @RequestParam boolean readyType
    ) {
        try {
            return ResponseEntity.ok(orderService.getTodayOrderByWaiterIdAndReady(waiterId,readyType));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    //  Get today's order by waiter ID and ready type and status created
    @GetMapping("/today/by-waiter-status/{waiterId}")
    public ResponseEntity<?> getTodayOrderByWaiterIdAndReadyAndStatus(
            @PathVariable String waiterId,
            @RequestParam boolean type

    ) {
        try {
            return ResponseEntity.ok(orderService.getTodayOrderByWaiterIdAndReadyAndStatus(waiterId,type));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    //  Get today's order by  ready type
    @GetMapping("/today/by-ready")
    public ResponseEntity<?> getTodayOrderByReady(

            @RequestParam boolean readyType
    ) {
        try {
            return ResponseEntity.ok(orderService.getTodayOrderByReady(readyType));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/rate/waiter/{orderId}")
    public ResponseEntity<?> rateWaiter(
            @PathVariable String orderId,
            @RequestParam int rating
    ) {
        try {
            orderService.rateWaiterByOrder(orderId, rating);
            return ResponseEntity.ok("Waiter rated successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @PostMapping("/rate/menu/{orderId}")
    public ResponseEntity<?> rateMenu(
            @PathVariable String orderId,
            @RequestParam int rating
    ) {
        try {
            orderService.rateMenuByOrder(orderId, rating);
            return ResponseEntity.ok("Menu rated successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/by-date")
    public ResponseEntity<List<Order>> getOrdersByDate(
            @RequestParam String from,
            @RequestParam String to
    ) {
        return ResponseEntity.ok(
                orderService.getByCustomDateRange(from, to)
        );
    }

    @GetMapping("/by-date-waiter")
    public ResponseEntity<List<Order>> getOrdersByDateAndWaiter(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam String waiterId
    ) {
      return ResponseEntity.ok(orderService.getByCustomDateRangeAndWaiterId(from, to, waiterId));
    }

    @GetMapping("/all")
    public ResponseEntity<List<Order>> getAllOrders(

    ) {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/waiter-served/{id}")
    public ResponseEntity<List<Order>> getTodayOrderByWaiterIdAndStatus(@PathVariable String id

    ) {
        return ResponseEntity.ok(orderService.getTodayOrderByWaiterIdAndStatus(id));
    }



}
