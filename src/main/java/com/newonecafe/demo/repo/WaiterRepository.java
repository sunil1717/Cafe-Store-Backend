package com.newonecafe.demo.repo;


import com.newonecafe.demo.model.Waiter;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


import java.util.List;
import java.util.Optional;

@Repository
public interface WaiterRepository  extends MongoRepository<Waiter,String> {

    Optional<Waiter> findByPhoneNumber(String phone);

    List<Waiter> findByIsAvailableTrueOrderByTodayServedOrdersAsc();

}
