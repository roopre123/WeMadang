package org.example.wemadang.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
public class Hasher {

    private final SecretKeySpec key;

    public Hasher(@Value("${channel.hash-secret}")  String secret) {

        if(secret == null || secret.isBlank() || secret.length() < 32){
            throw new IllegalStateException("channel.hash-secret이 없거나 너무 짧아요");
        }

        key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    public String hash(String id) {
        try{
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(key);
            byte[] result = mac.doFinal(id.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(result);

        }catch (GeneralSecurityException e){
            throw new IllegalStateException("채널 ID 해시 실패", e);
        }
    }
}
