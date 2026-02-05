package com.newonecafe.demo.model;


import com.newonecafe.demo.subModel.MenuCategory;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "menu_item")
@Data
public class Menu {
    @Id
    private String id;

    private  String name;
    private  String imageUrl;
    private  double price;
    private  String description;

    private MenuCategory category;
    private boolean available = true;


    private  float rating;
    private  int totalUser;
    private int totalRating;


}
