package com.newonecafe.demo.model;


import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "table_qr")
@Data
public class TableQR {

    @Id
    private String id;
    private String tableNo;
    private String qrUrl;
}
