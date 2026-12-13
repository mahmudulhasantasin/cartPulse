package com.cartpulse.security;
import com.cartpulse.model.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
@Component
public class JwtTokenProvider {
    private static final String HMAC_ALG = "HmacSHA256";
    private static final Base64.Encoder ENC = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DEC = Base64.getUrlDecoder();
    private final byte[] secretBytes;
    private final long expirationSeconds;
    public JwtTokenProvider(@Value("${app.jwt.secret:cartpulse-dev-secret-key-change-in-production-2026}") String secret, @Value("${app.jwt.expiration-seconds:86400}") long expirationSeconds) {
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationSeconds = expirationSeconds;
    }
    public String generateToken(Long userId, String email, Role role) {
        long now = Instant.now().getEpochSecond();
        String header = ENC.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payloadJson = String.format("{\"sub\":\"%s\",\"uid\":%d,\"role\":\"%s\",\"iat\":%d,\"exp\":%d}", escapeJson(email), userId, role.name(), now, now + expirationSeconds);
        String payload = ENC.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
        String input = header + "." + payload;
        return input + "." + sign(input);
    }
    public String validateAndGetSubject(String token) {
        if (token == null || token.isBlank()) return null;
        String[] parts = token.split("\\.");
        if (parts.length != 3) return null;
        String input = parts[0] + "." + parts[1];
        if (!MessageDigest.isEqual(sign(input).getBytes(StandardCharsets.UTF_8), parts[2].getBytes(StandardCharsets.UTF_8))) return null;
        String payload = new String(DEC.decode(parts[1]), StandardCharsets.UTF_8);
        if (Instant.now().getEpochSecond() > extractLong(payload, "exp")) return null;
        return extractString(payload, "sub");
    }
    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALG);
            mac.init(new SecretKeySpec(secretBytes, HMAC_ALG));
            return ENC.encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to sign JWT", ex);
        }
    }
    private static String extractString(String json, String key) {
        String marker = "\"" + key + "\":\"";
        int start = json.indexOf(marker);
        if (start < 0) return null;
        int vs = start + marker.length();
        int ve = json.indexOf('"', vs);
        return ve > vs ? json.substring(vs, ve) : null;
    }
    private static long extractLong(String json, String key) {
        String marker = "\"" + key + "\":";
        int start = json.indexOf(marker);
        if (start < 0) return 0L;
        int vs = start + marker.length();
        int ve = vs;
        while (ve < json.length() && Character.isDigit(json.charAt(ve))) ve++;
        return ve > vs ? Long.parseLong(json.substring(vs, ve)) : 0L;
    }
    private static String escapeJson(String s) { return s.replace("\\", "\\\\").replace("\"", "\\\""); }
}
