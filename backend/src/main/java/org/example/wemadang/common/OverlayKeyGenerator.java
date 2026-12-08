package org.example.wemadang.common;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HexFormat;

public class OverlayKeyGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    // 생성자 생성 방지
    private OverlayKeyGenerator() {}

    public static String key(){
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}
