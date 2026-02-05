package com.newonecafe.demo.repo;


import com.newonecafe.demo.model.Menu;
import com.newonecafe.demo.subModel.MenuCategory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuRepository extends MongoRepository<Menu,String> {
    List<Menu> findByAvailableTrue();

    List<Menu> findByCategoryAndAvailableTrue(MenuCategory category);

}
