package com.example.steganography.controller;


import com.example.steganography.service.SteganographyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.awt.image.BufferedImage;

@RestController
@RequestMapping("/api/steganography")
public class StegoController {

    @Autowired
    private SteganographyService steganographyService;

    // Embed message into cover image
    @PostMapping("/embed")
    public ResponseEntity<byte[]> embedMessage(
            @RequestParam("image")MultipartFile file,
            @RequestParam("message")String message
            ) throws Exception{
        BufferedImage coverImage = steganographyService.toBufferedImage(file.getInputStream());
        BufferedImage stegoImage = steganographyService.embedMessage(coverImage , message);
        byte[] stegoBytes = steganographyService.toByteArray(stegoImage);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION , "attachment; filename=stego.png")
                .contentType(MediaType.IMAGE_PNG)
                .body(stegoBytes);
    }

    // Extract message from stego image
    @PostMapping("/extract")
    public ResponseEntity<String> extractMessage(
            @RequestParam("image") MultipartFile file
    ) throws Exception{
        BufferedImage stegoImage = steganographyService.toBufferedImage(file.getInputStream());
        String message = steganographyService.extractMessage(stegoImage);

        return ResponseEntity.ok(message);
    }
}
