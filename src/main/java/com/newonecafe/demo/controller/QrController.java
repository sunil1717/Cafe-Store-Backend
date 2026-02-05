package com.newonecafe.demo.controller;


import com.newonecafe.demo.model.TableQR;
import com.newonecafe.demo.service.QRService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/table")
public class QrController {
    @Autowired
    private QRService service;

    @PostMapping("/generate/{tableNo}")
    public String generateQR(@PathVariable String tableNo) throws Exception {

        return service.generateAndUploadQR(tableNo);
    }
    @GetMapping("/all")
    public List<TableQR> getAll(){
        return service.getAll();
    }
    @DeleteMapping("/delete/{id}")
    public void deleteById(@PathVariable String id){
        service.deleteById(id);
    }
}
