package com.example.demo.controller;


import com.example.demo.model.User;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class Usercontroller {
     List<User> list = new ArrayList<>();



     @GetMapping("/all")
      public List<User> getuser(){
         list.add(new User("subhendu",4));
         return list;
      }

    @PostMapping("/add")
    public void postuser(@RequestBody User usr){
        list.add(usr);
    }
    @GetMapping("/one/{id}")
    public User deluser(@PathVariable int id){
       return list.stream().filter(x->x.getId()==id).findFirst().orElse(null);
    }


}
