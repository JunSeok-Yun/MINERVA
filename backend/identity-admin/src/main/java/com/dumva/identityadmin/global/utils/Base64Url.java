package com.dumva.identityadmin.global.utils;

import java.math.BigInteger;
import java.util.Base64;

public class Base64Url {
    public static String encodeBigInt(BigInteger value) {
        byte[] bytes = value.toByteArray();
        // BigInteger.toByteArray()가 앞에 0x00 바이트를 붙일 수 있으므로
        if (bytes[0] == 0) {
            byte[] tmp = new byte[bytes.length - 1];
            System.arraycopy(bytes, 1, tmp, 0, tmp.length);
            bytes = tmp;
        }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
