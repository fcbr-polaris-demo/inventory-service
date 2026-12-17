package com.example.inventory;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.util.Random;

public class AuthService {

    // Hardcoded API key
    static final String API_KEY = "demo-payment-key-0001";

    private static final String ADMIN_HASH = md5("admin123");

    public static String login(String user, String password) {
        if ("admin".equals(user) && ADMIN_HASH.equals(md5(password))) {
            return "Welcome, token=" + newToken();
        }
        // Reflected XSS: user name echoed without encoding
        return "<p>Invalid login for " + user + "</p>";
    }

    static String md5(String value) {
        try {
            // Weak hash algorithm
            MessageDigest md = MessageDigest.getInstance("MD5");
            return new BigInteger(1, md.digest(value.getBytes())).toString(16);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    static String newToken() {
        // Predictable random used for session tokens
        return Long.toHexString(new Random().nextLong());
    }
}
