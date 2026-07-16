package com.sportbike.marketplace.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class JwtService {
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String HEADER = base64Url("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));

    private final ObjectMapper objectMapper;
    private final byte[] secret;
    private final long expirationSeconds;

    public JwtService(ObjectMapper objectMapper,
                      @Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-minutes}") long expirationMinutes) {
        this.objectMapper = objectMapper;
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationSeconds = expirationMinutes * 60;
    }

    public String generateToken(UserPrincipal principal) {
        long now = Instant.now().getEpochSecond();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", principal.getUsername());
        payload.put("uid", principal.id().toString());
        payload.put("role", principal.role());
        payload.put("iat", now);
        payload.put("exp", now + expirationSeconds);
        try {
            String body = base64Url(objectMapper.writeValueAsBytes(payload));
            String unsigned = HEADER + "." + body;
            return unsigned + "." + base64Url(sign(unsigned.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Không thể tạo access token", ex);
        }
    }

    public String extractUsername(String token) {
        Object subject = parseAndValidate(token).get("sub");
        return subject == null ? null : subject.toString();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            Map<String, Object> payload = parseAndValidate(token);
            long exp = ((Number) payload.get("exp")).longValue();
            return userDetails.getUsername().equals(payload.get("sub"))
                    && exp > Instant.now().getEpochSecond() && userDetails.isEnabled();
        } catch (Exception ex) {
            return false;
        }
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    private Map<String, Object> parseAndValidate(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3 || !HEADER.equals(parts[0])) {
                throw new IllegalArgumentException("Token không hợp lệ");
            }
            String unsigned = parts[0] + "." + parts[1];
            byte[] expected = sign(unsigned.getBytes(StandardCharsets.UTF_8));
            byte[] actual = Base64.getUrlDecoder().decode(parts[2]);
            if (!MessageDigest.isEqual(expected, actual)) {
                throw new IllegalArgumentException("Chữ ký token không hợp lệ");
            }
            return objectMapper.readValue(Base64.getUrlDecoder().decode(parts[1]),
                    new TypeReference<>() { });
        } catch (Exception ex) {
            throw new IllegalArgumentException("Token không hợp lệ", ex);
        }
    }

    private byte[] sign(byte[] data) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(new SecretKeySpec(secret, HMAC_ALGORITHM));
        return mac.doFinal(data);
    }

    private static String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
