package com.example.steganography.service;


import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.BitSet;
import java.util.Map;

@Service
public class SteganographyService {

    // Embed text message into image using LSB
    public BufferedImage embedMessage(BufferedImage coverImage , String message){
        byte[] messageBytes = message.getBytes();
        int messageLength = messageBytes.length;

        // First store message length in 32 bits (enough for large strings)
        int totalBits = 32 + (messageLength * 8);
        int bitIndex = 0;

        for (int y = 0 ; y < coverImage.getHeight() ; y ++){
            for (int x = 0 ; x < coverImage.getWidth() ; x ++){
                int rgb = coverImage.getRGB(x , y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                // Store message length bits first

                //For R channel
                if (bitIndex < 32) {
                    int bit = (messageLength >> (31 - bitIndex)) & 1;
                    r = (r & 0xFE) | bit;
                    bitIndex++;
                }

                else {
                    int msgBitIndex = bitIndex - 32;
                    int byteIndex = msgBitIndex / 8;
                    int bitPos = 7 - (msgBitIndex % 8);

                    if (byteIndex < messageBytes.length) {
                        int bit = (messageBytes[byteIndex] >> bitPos) & 1;
                        r = (r & 0xFE) | bit;
                        bitIndex++;
                    }
                }

                if(bitIndex >= totalBits){
                    coverImage.setRGB(x , y , (r << 16) | (g << 8) | b);
                    return coverImage;
                }

                //Repeat for channel G
                if (bitIndex < 32) {
                    int bit = (messageLength >> (31 - bitIndex)) & 1;
                    g = (g & 0xFE) | bit;
                    bitIndex++;
                }

                else {
                    int msgBitIndex = bitIndex - 32;
                    int byteIndex = msgBitIndex / 8;
                    int bitPos = 7 - (msgBitIndex % 8);

                    if (byteIndex < messageBytes.length) {
                        int bit = (messageBytes[byteIndex] >> bitPos) & 1;
                        g = (g & 0xFE) | bit;
                        bitIndex++;
                    }
                }

                if(bitIndex >= totalBits){
                    coverImage.setRGB(x , y , (r << 16) | (g << 8) | b);
                    return coverImage;
                }


                //Repeat for B channel
                if (bitIndex < 32) {
                    int bit = (messageLength >> (31 - bitIndex)) & 1;
                    b = (b & 0xFE) | bit;
                    bitIndex++;
                }

                else {
                    int msgBitIndex = bitIndex - 32;
                    int byteIndex = msgBitIndex / 8;
                    int bitPos = 7 - (msgBitIndex % 8);

                    if (byteIndex < messageBytes.length) {
                        int bit = (messageBytes[byteIndex] >> bitPos) & 1;
                        b = (b & 0xFE) | bit;
                        bitIndex++;
                    }
                }

                coverImage.setRGB(x , y , (r << 16) | (g << 8) | b);
                if(bitIndex >= totalBits){
                    return coverImage;
                }
            }
        }
        return coverImage;
    }

    // Extract text message from stego-image
    public String extractMessage(BufferedImage stegoImage){
        int messageLength = 0;
        int bitIndex = 0;

        // First read 32 bits for length
        outerLength :
        for (int y = 0 ; y < stegoImage.getHeight() ; y ++){
            for (int x = 0; x < stegoImage.getWidth() ; x ++){
                int rgb = stegoImage.getRGB(x , y);
                int[] channels = {(rgb >> 16) & 1 , (rgb >> 8) & 1 , rgb & 1};

                for (int bit : channels) {
                    messageLength = (messageLength << 1) | bit;
                    bitIndex++;
                    if (bitIndex == 32) break outerLength;
                }
            }
        }

        //Now read message bits
        byte[] messageBytes = new byte[messageLength];
        int byteIndex = 0;
        int currentByte = 0;
        int bitCount = 0;

        bitIndex = 0;

        outerMessage :
        for (int y = 0 ; y < stegoImage.getHeight() ; y ++){
            for (int x = 0 ; x < stegoImage.getWidth() ; x ++){
                int rgb = stegoImage.getRGB(x, y);
                int[] channels = {(rgb >> 16) & 1, (rgb >> 8) & 1, rgb & 1};

                for (int bit : channels){
                    //Skip first 32 bits
                    if (bitIndex < 32){
                        bitIndex ++;
                        continue ;
                    }
                    currentByte = (currentByte << 1) | bit;
                    bitCount ++;

                    if (bitCount == 8){
                        messageBytes[byteIndex] = (byte) currentByte;
                        currentByte = 0;
                        bitCount = 0;
                        byteIndex ++;
                        if (byteIndex == messageLength) break outerMessage;
                    }
                    bitIndex ++;
                }
            }
        }
        return new String(messageBytes);
    }

    // Convert MultipartFile to BufferedImage
    public BufferedImage toBufferedImage(InputStream input) throws Exception{
        return ImageIO.read(input);
    }

    // Convert BufferedImage to byte array (PNG)
    public byte[] toByteArray(BufferedImage image) throws Exception{
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image , "png" , baos);
        return baos.toByteArray();
    }

}
