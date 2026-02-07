package com.newonecafe.demo.service;


import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.newonecafe.demo.model.TableQR;
import com.newonecafe.demo.repo.TableQRRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

@Service
public class QRService {
    @Autowired
    private Cloudinary cloudinary;

    @Autowired
    private TableQRRepository repo;



    public byte[] generateQRCodeImage(String text) throws Exception {

        QRCodeWriter qrCodeWriter = new QRCodeWriter();

        BitMatrix bitMatrix = qrCodeWriter.encode(
                text,
                BarcodeFormat.QR_CODE,
                300,
                300
        );

        ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);

        return pngOutputStream.toByteArray(); // QR in memory
    }







    public String uploadToCloudinary(byte[] imageBytes) throws Exception {

        Map uploadResult = cloudinary.uploader().upload(
                imageBytes,
                ObjectUtils.emptyMap()
        );

        return uploadResult.get("secure_url").toString();
    }



    public String generateAndUploadQR(String tableNo) throws Exception {



        TableQR qr = new TableQR();
        qr.setTableNo(tableNo);
        TableQR savedQr=  repo.save(qr);

        String url = "https://cafestore-frontend.vercel.app/" + savedQr.getId();

        // 1. Generate QR in memory
        byte[] qrImage = generateQRCodeImage(url);

        // 2. Upload to Cloudinary
        String cloudUrl = uploadToCloudinary(qrImage);
        savedQr.setQrUrl(cloudUrl);
        repo.save(savedQr);

        return cloudUrl;

    }
    public TableQR getById(String id){
        return repo.findById(id).orElseThrow(()->new RuntimeException("table not available"));
    }
    public void deleteById(String id){
        repo.deleteById(id);
    }
    public List<TableQR> getAll(){
        return repo.findAll();
    }
}
