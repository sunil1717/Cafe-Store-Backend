package com.newonecafe.demo.service;

import com.newonecafe.demo.model.Order;
import com.newonecafe.demo.model.TableQR;
import com.newonecafe.demo.model.Waiter;
import com.newonecafe.demo.repo.OrderRepository;
import com.newonecafe.demo.repo.WaiterRepository;
import com.newonecafe.demo.subModel.MenuItems;
import com.newonecafe.demo.subModel.orderStatus;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final WaiterRepository waiterRepository;
    private  final  NotificationService notificationService;
    private final WaiterService waiterService;
    private final MenuService menuService;
    private final QRService tableRepo;

    public Map<String,Object> placeOrder(
            Order order,
            double latitude,
            double longitude
    ) {



        // Location verification
        if (!LocationUtil.isWithinCafe(latitude, longitude)) {
            throw new RuntimeException("You are too far from the cafe");
        }

        TableQR table = tableRepo.getById(order.getTableId());
        order.setTableNo(table.getTableNo());

        // Find available waiter (least served today)
        List<Waiter> waiters =
                waiterRepository.findByIsAvailableTrueOrderByTodayServedOrdersAsc();

        if (waiters.isEmpty()) {
            throw new RuntimeException("No waiter available right now plz Wait ...");
        }

        Waiter assignedWaiter = waiters.get(0);

        //  Calculate total amount
        double total = 0;
        for (MenuItems item : order.getItems()) {
            total += item.getMenu().getPrice() * item.getQuantity();
        }

        // Prepare order
        order.setTotalAmount(total);
        order.setWaiterId(assignedWaiter.getId());
        order.setStatus(orderStatus.CREATED);
        order.setCreatedAt(LocalDateTime.now());

        // Update waiter count
        assignedWaiter.setTodayServedOrders(
                assignedWaiter.getTodayServedOrders() + 1
        );
        assignedWaiter.setAvailable(false);

        waiterRepository.save(assignedWaiter);

        notificationService.notifyWaiter(assignedWaiter.getId(),order,tableRepo.getById(order.getTableId()).getTableNo(),"New Order Assigned");
        notificationService.notifyKitchen(order,assignedWaiter.getName(),"new Order Placed");

        //  Save order
        Order ord= orderRepository.save(order);
        return Map.of("order",ord,"msg","Order placed Successfully");
    }

    public String orderReady(String id){
        Order order = orderRepository.findById(id).orElseThrow( ()-> new RuntimeException("Wrong Order Id "));
        order.setReady(true);
        Order ord=orderRepository.save(order);
        notificationService.notifyWaiter(ord.getWaiterId(),ord,tableRepo.getById(ord.getTableId()).getTableNo(),"Order is Ready");
        return "Successfully Notify to Waiter";
    }
    public String orderServed(String id){
        Order order=orderRepository.findById(id).orElseThrow( ()-> new RuntimeException("Wrong Order Id "));
        order.setStatus(orderStatus.SERVED);
        Waiter waiter=waiterRepository.findById(order.getWaiterId())
                        .orElseThrow(()->new RuntimeException("Sorry Wrong Waiter id"));
        waiter.setAvailable(true);
        waiterRepository.save(waiter);
        orderRepository.save(order);
        return "Order Served";

    }
    public List<Order> getByReady (boolean type){
       return orderRepository.findByReady(type);
    }

    public List<Order> getByWaiterId (String id){
        return orderRepository.findByWaiterId(id);
    }

    public List<Order> getTodayOrderByWaiterIdAndStatus(String id){

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);

        return orderRepository.findTodayOrdersByWaiterIdAndStatus(
                id,
                orderStatus.SERVED,
                startOfDay,
                endOfDay
        );
    }


    // 🔹 Get today's orders by contact number
    public List<Order> getTodayOrdersByContact(String contactInfo) {
        try {
            LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
            LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);

            return orderRepository.findTodayOrdersByContact(
                    contactInfo,
                    startOfDay,
                    endOfDay
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch orders by contact number");
        }
    }

    // 🔹 Get today's order by order ID
    public Optional<Order> getTodayOrderById(String orderId) {
        try {
            LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
            LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);

            return orderRepository.findTodayOrderById(
                    orderId,
                    startOfDay,
                    endOfDay
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch order by ID");
        }
    }

    //get today order by waiter id and ready type
    public List<Order> getTodayOrderByWaiterIdAndReady(String waiterId,boolean type) {
        try {
            LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
            LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);

            return orderRepository.findTodayOrdersByWaiterIdAndReady(
                    waiterId,
                    type,
                    startOfDay,
                    endOfDay
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch order by ID");
        }
    }
    //get today order by waiter id and ready type and Status
    public List<Order> getTodayOrderByWaiterIdAndReadyAndStatus(String waiterId,boolean type) {
        try {
            LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
            LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);

            return orderRepository.findTodayOrdersByWaiterIdAndStatusAndReadyTrue(
                    waiterId,
                    type,
                    orderStatus.CREATED,
                    startOfDay,
                    endOfDay
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch order by ID");
        }
    }

    //get today order by waiter id and ready type
    public List<Order> getTodayOrderByReady(boolean type) {
        try {
            LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
            LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);

            return orderRepository.findTodayOrdersByReady(

                    type,
                    startOfDay,
                    endOfDay
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch order by ID");
        }
    }

    public void rateWaiterByOrder(String orderId, int rating) {
        try {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            if (order.getStatus() != orderStatus.SERVED) {
                throw new RuntimeException("Order not served yet");
            }

            if (order.isWaiterRated()) {
                throw new RuntimeException("Waiter already rated");
            }

            waiterService.rateWaiter(order.getWaiterId(), rating);

            order.setWaiterRated(true);
            orderRepository.save(order);

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
    public void rateMenuByOrder(String orderId, int rating) {
        try {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            if (order.getStatus() != orderStatus.SERVED) {
                throw new RuntimeException("Order not served yet");
            }

            if (order.isMenuRated()) {
                throw new RuntimeException("Menu already rated");
            }

            for (MenuItems item : order.getItems()) {

                menuService.rateMenu(item.getMenu().getId(), rating);
            }

            order.setMenuRated(true);
            orderRepository.save(order);

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
    public List<Order> getByCustomDateRange(String from ,String to){
        LocalDateTime start = LocalDate.parse(from).atStartOfDay();
        LocalDateTime end = LocalDate.parse(to).atTime(23, 59, 59);
        return orderRepository.findByCreatedAtBetween(start,end);
    }
    public List<Order> getByCustomDateRangeAndWaiterId(String from ,String to,String id){
        LocalDateTime start = LocalDate.parse(from).atStartOfDay();
        LocalDateTime end = LocalDate.parse(to).atTime(23, 59, 59);
        return orderRepository.findByCreatedAtBetweenAndWaiterId(start,end,id);
    }

    public  List<Order> getAllOrders() {
         return orderRepository.findAll();
    }
}
