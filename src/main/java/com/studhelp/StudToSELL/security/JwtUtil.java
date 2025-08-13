package com.studhelp.StudToSELL.security;

import com.studhelp.StudToSELL.config.JwtConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtUtil {

    @Autowired
    private JwtConfig jwtConfig;

    public String generateAccessToken(UserDetails userDetails) {
        return generateToken(userDetails.getUsername(), jwtConfig.getExpiration(), "access");
    }

    public String generateRefreshToken(UserDetails userDetails) {
        return generateToken(userDetails.getUsername(), jwtConfig.getRefreshExpiration(), "refresh");
    }

    private String generateToken(String username, long expiration, String type) {
        long now = System.currentTimeMillis();
        long exp = now + expiration;

        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes());

        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(String.format(
                        "{\"sub\":\"%s\",\"iat\":%d,\"exp\":%d,\"type\":\"%s\"}",
                        username, now / 1000, exp / 1000, type
                ).getBytes());

        String signature = sign(header + "." + payload);

        return header + "." + payload + "." + signature;
    }

    public String extractUsername(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) return null;

        try {
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]));
            // Parse simple du JSON pour extraire "sub"
            int start = payload.indexOf("\"sub\":\"") + 7;
            int end = payload.indexOf("\"", start);
            return payload.substring(start, end);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            String username = extractUsername(token);
            return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isTokenExpired(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) return true;

        try {
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]));
            int start = payload.indexOf("\"exp\":") + 6;
            int end = payload.indexOf(",", start);
            if (end == -1) end = payload.indexOf("}", start);

            long exp = Long.parseLong(payload.substring(start, end)) * 1000;
            return new Date(exp).before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    public boolean isRefreshToken(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) return false;

        try {
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]));
            return payload.contains("\"type\":\"refresh\"");
        } catch (Exception e) {
            return false;
        }
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(
                    jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKey);

            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la signature JWT", e);
        }
    }
}