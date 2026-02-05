package com.newonecafe.demo.repo;


import com.newonecafe.demo.model.Order;
import com.newonecafe.demo.subModel.orderStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends MongoRepository<Order,String> {

    @Query("{ 'contactInfo': ?0, 'createdAt': { $gte: ?1, $lte: ?2 } }")
    List<Order> findTodayOrdersByContact(
            String contactInfo,
            LocalDateTime startOfDay,
            LocalDateTime endOfDay
    );
    @Query("{ '_id': ?0, 'createdAt': { $gte: ?1, $lte: ?2 } }")
    Optional<Order> findTodayOrderById(
            String orderId,
            LocalDateTime startOfDay,
            LocalDateTime endOfDay
    );

    List<Order> findByReady(boolean type);

    List<Order> findByWaiterId(String id);
    List<Order> findByCreatedAtBetween(
            LocalDateTime from,
            LocalDateTime to
    );

    List<Order> findByCreatedAtBetweenAndWaiterId(
            LocalDateTime from,
            LocalDateTime to,
            String waiterId
    );

    List<Order> findByWaiterIdAndReadyTrue(String id);


    @Query("{ 'waiterId': ?0,'ready': ?1, 'createdAt': { $gte: ?2, $lte: ?3 } }")
    List<Order> findTodayOrdersByWaiterIdAndReady(
            String waiterId,
            boolean ready,
            LocalDateTime startOfDay,
            LocalDateTime endOfDay
    );

    @Query("{ 'ready': ?0, 'createdAt': { $gte: ?1, $lte: ?2 } }")
    List<Order> findTodayOrdersByReady(boolean ready, LocalDateTime startOfDay, LocalDateTime endOfDay);


    @Query("{ 'waiterId': ?0,'status': ?1, 'createdAt': { $gte: ?2, $lte: ?3 } }")
    List<Order> findTodayOrdersByWaiterIdAndStatus(String waiterId, orderStatus status, LocalDateTime startOfDay, LocalDateTime endOfDay);

    @Query("""
{
  'waiterId': ?0,
  'ready': ?1
  'status': ?2,
  'createdAt': { $gte: ?3, $lte: ?4 }
}
""")
    List<Order> findTodayOrdersByWaiterIdAndStatusAndReadyTrue(
            String waiterId,
            boolean ready,
            orderStatus status,
            LocalDateTime startOfDay,
            LocalDateTime endOfDay
    );

}
