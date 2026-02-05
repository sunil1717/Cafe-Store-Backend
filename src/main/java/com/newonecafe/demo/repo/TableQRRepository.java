package com.newonecafe.demo.repo;


import com.newonecafe.demo.model.TableQR;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TableQRRepository extends MongoRepository<TableQR,String> {
}
