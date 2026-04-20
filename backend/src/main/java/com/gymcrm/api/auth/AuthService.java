package com.gymcrm.api.auth;

import com.gymcrm.api.auth.domain.RefreshTokenSession;
import com.gymcrm.api.auth.domain.RefreshTokenSessionRepository;
import com.gymcrm.api.staff.application.StaffResult;
import com.gymcrm.api.staff.domain.Staff;
import com.gymcrm.api.staff.domain.StaffRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final StaffRepository staffRepository;
    private final RefreshTokenSessionRepository refreshTokenSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtDecoder jwtDecoder;
    private final JwtEncoder jwtEncoder;
    private final AuthProperties authProperties;

    public AuthService(
            StaffRepository staffRepository,
            RefreshTokenSessionRepository refreshTokenSessionRepository,
            PasswordEncoder passwordEncoder,
            @Qualifier("refreshTokenJwtDecoder")
            JwtDecoder jwtDecoder,
            JwtEncoder jwtEncoder,
            AuthProperties authProperties
    ) {
        this.staffRepository = staffRepository;
        this.refreshTokenSessionRepository = refreshTokenSessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtDecoder = jwtDecoder;
        this.jwtEncoder = jwtEncoder;
        this.authProperties = authProperties;
    }

    public LoginResponse login(LoginRequest request) {
        Staff staff = staffRepository.findByTenantIdAndEmail(request.tenantId(), request.email())
                .orElseThrow(() -> new IllegalArgumentException("로그인 정보가 올바르지 않습니다."));

        if (!passwordEncoder.matches(request.password(), staff.getPasswordHash())) {
            throw new IllegalArgumentException("로그인 정보가 올바르지 않습니다.");
        }

        return issueTokenPair(staff);
    }

    public LoginResponse refresh(RefreshTokenRequest request) {
        Jwt jwt = decodeRefreshToken(request.refreshToken());
        String tenantId = jwt.getClaimAsString("tenantId");
        String email = jwt.getSubject();
        String tokenId = jwt.getId();
        RefreshTokenSession session = refreshTokenSessionRepository.findByTokenId(tokenId)
                .orElseThrow(() -> new IllegalArgumentException("리프레시 토큰을 찾을 수 없습니다."));

        validateRefreshSession(session, tenantId, email);
        Staff staff = staffRepository.findByTenantIdAndEmail(tenantId, email)
                .orElseThrow(() -> new IllegalArgumentException("리프레시 대상 staff를 찾을 수 없습니다."));

        return issueTokenPair(staff, session);
    }

    public void logout(RefreshTokenRequest request) {
        Jwt jwt = decodeRefreshToken(request.refreshToken());
        refreshTokenSessionRepository.findByTokenId(jwt.getId())
                .filter(session -> !session.isRevoked())
                .ifPresent(session -> {
                    session.revoke(null);
                    refreshTokenSessionRepository.save(session);
                });
    }

    private LoginResponse issueTokenPair(Staff staff) {
        return issueTokenPair(staff, null);
    }

    private LoginResponse issueTokenPair(Staff staff, RefreshTokenSession previousSession) {
        Instant now = Instant.now();
        String accessTokenId = UUID.randomUUID().toString();
        String refreshTokenId = UUID.randomUUID().toString();
        String accessToken = issueToken(
                staff,
                "access",
                accessTokenId,
                now.plusSeconds(authProperties.accessTokenTtlSeconds())
        );
        String refreshToken = issueToken(
                staff,
                "refresh",
                refreshTokenId,
                now.plusSeconds(authProperties.refreshTokenTtlSeconds())
        );
        refreshTokenSessionRepository.save(new RefreshTokenSession(
                staff.getTenantId(),
                staff.getEmail(),
                refreshTokenId,
                now.plusSeconds(authProperties.refreshTokenTtlSeconds())
        ));
        if (previousSession != null) {
            previousSession.revoke(refreshTokenId);
            refreshTokenSessionRepository.save(previousSession);
        }
        return new LoginResponse(
                accessToken,
                authProperties.accessTokenTtlSeconds(),
                refreshToken,
                authProperties.refreshTokenTtlSeconds(),
                staff.getTenantId(),
                StaffResult.from(staff)
        );
    }

    private Jwt decodeRefreshToken(String refreshToken) {
        try {
            return jwtDecoder.decode(refreshToken);
        } catch (JwtException exception) {
            throw new IllegalArgumentException("리프레시 토큰이 올바르지 않습니다.");
        }
    }

    private void validateRefreshSession(RefreshTokenSession session, String tenantId, String email) {
        if (!session.getTenantId().equals(tenantId) || !session.getEmail().equals(email)) {
            throw new IllegalArgumentException("리프레시 토큰이 올바르지 않습니다.");
        }
        if (session.isRevoked()) {
            throw new IllegalArgumentException("이미 만료된 리프레시 토큰입니다.");
        }
        if (session.isExpired(Instant.now())) {
            throw new IllegalArgumentException("만료된 리프레시 토큰입니다.");
        }
    }

    private String issueToken(Staff staff, String tokenType, String tokenId, Instant expiresAt) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("gym-crm")
                .issuedAt(Instant.now())
                .expiresAt(expiresAt)
                .subject(staff.getEmail())
                .id(tokenId)
                .claim("tenantId", staff.getTenantId())
                .claim("role", staff.getRole().name())
                .claim("name", staff.getName())
                .claim("tokenType", tokenType)
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
