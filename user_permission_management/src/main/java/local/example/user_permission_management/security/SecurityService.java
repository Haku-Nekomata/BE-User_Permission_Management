package local.example.user_permission_management.security;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Service;
import local.example.user_permission_management.service.dto.response.UserLoginResponse;
import com.nimbusds.jose.util.Base64;

@Service
public class SecurityService {
    private final JwtEncoder jwtEncoder;
    public static final MacAlgorithm JWT_ALGORITHM = MacAlgorithm.HS512;
    @Value("${user_permission_management.jwt.base64-secret}")
    public String jwtKey;
    @Value("${user_permission_management.jwt.access-token-validity-in-seconds}")
    public long accessTokenExpirationTime;
    @Value("${user_permission_management.jwt.refresh-token-validity-in-seconds}")
    public long refreshTokenExpirationTime;

    public SecurityService(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    public String createAccessToken(UserLoginResponse.UserInfo res) {
        Instant now = Instant.now();
        Instant validity = now.plus(accessTokenExpirationTime, ChronoUnit.SECONDS);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(res.getEmail())
                .issuedAt(now)
                .expiresAt(validity)
                .claim("id", res.getId())
                .claim("userName", res.getUserName())
                .claim("roleId", res.getRoleId())
                .claim("roleName", res.getRoleName() != null ? res.getRoleName() : "")
                .build();
        JwsHeader jwsHeader = JwsHeader.with(JWT_ALGORITHM).build();
        return this.jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();
    }

    // public String createRefreshToken(UserLoginResponse.UserInfo res) {
    // Instant now = Instant.now();
    // Instant validity = now.plus(refreshTokenExpirationTime,
    // ChronoUnit.SECONDS);
    // JwtClaimsSet claims = JwtClaimsSet.builder()
    // .subject(res.getEmail())
    // .issuedAt(now)
    // .expiresAt(validity)
    // .claim("id", res.getId())
    // .build();
    // JwsHeader jwsHeader = JwsHeader.with(JWT_ALGORITHM).build();
    // return this.jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader,
    // claims)).getTokenValue();
    // }

    public static Optional<String> getCurrentUserLogin() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return Optional.ofNullable(extractPrincipal(securityContext.getAuthentication()));
    }

    public static Optional<String> getCurrentUserName() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        Authentication authentication = securityContext.getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return Optional.ofNullable(jwt.getClaim("userName"));
        }
        return Optional.empty();
    }

    public static Optional<Long> getCurrentUserId() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        Authentication authentication = securityContext.getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return Optional.ofNullable(jwt.getClaim("id"));
        }
        return Optional.empty();
    }

    private static String extractPrincipal(Authentication authentication) {
        if (authentication == null) {
            return null;
        } else if (authentication.getPrincipal() instanceof UserDetails springSecurityUsers) {
            return springSecurityUsers.getUsername();
        } else if (authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt.getSubject();
        } else if (authentication.getPrincipal() instanceof String s) {
            return s;
        }
        return null;
    }

    public Jwt checkValidToken(String token) {
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withSecretKey(
                this.getSecretKey()).macAlgorithm(JWT_ALGORITHM).build();
        try {
            return jwtDecoder.decode(token);
        } catch (Exception e) {
            System.out.println(">>> JWT error: " + e.getMessage());
            throw e;
        }
    }

    private SecretKey getSecretKey() {
        byte[] keyBytes = Base64.from(jwtKey).decode();
        return new SecretKeySpec(keyBytes, 0, keyBytes.length, JWT_ALGORITHM.getName());
    }
}
