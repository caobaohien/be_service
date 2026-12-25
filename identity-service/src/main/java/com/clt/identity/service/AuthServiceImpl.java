package com.clt.identity.service;

import com.clt.identity.entity.AppUser;
import com.clt.identity.exception.AppException;
import com.clt.identity.repository.AppUserRepository;
import io.grpc.Status;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Locale;

@Service
@Validated
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final AccessTokenIssuer accessTokens;
    private final RefreshTokenService refreshTokens;
    /** Compared against when the email is unknown so response time does not reveal which emails exist. */
    private final String dummyHash;

    public AuthServiceImpl(AppUserRepository users, PasswordEncoder encoder,
                           AccessTokenIssuer accessTokens, RefreshTokenService refreshTokens) {
        this.users = users;
        this.encoder = encoder;
        this.accessTokens = accessTokens;
        this.refreshTokens = refreshTokens;
        this.dummyHash = encoder.encode("timing-attack-guard");
    }

    @Override
    @Transactional
    public AppUser register(RegisterCommand c) {
        String email = normalize(c.email());
        if (users.existsByEmail(email)) {
            throw new AppException(Status.Code.ALREADY_EXISTS, "Email already registered");
        }
        try {
            return users.saveAndFlush(AppUser.builder()
                    .email(email)
                    .passwordHash(encoder.encode(c.password()))
                    .firstName(c.firstName().trim())
                    .lastName(c.lastName().trim())
                    .build());
        } catch (DataIntegrityViolationException e) {
            throw new AppException(Status.Code.ALREADY_EXISTS, "Email already registered");
        }
    }

    @Override
    @Transactional
    public AuthResult login(LoginCommand c) {
        AppUser user = users.findByEmail(normalize(c.email())).orElse(null);
        boolean ok = encoder.matches(c.password(), user == null ? dummyHash : user.getPasswordHash());
        if (user == null || !ok) {
            throw AppException.unauthenticated("Invalid email or password");
        }
        // No "remember me" -> no refresh token -> the user must log in again after the access token expires.
        String refresh = c.rememberMe() ? refreshTokens.issue(user, c.deviceInfo()) : null;
        return result(user, refresh);
    }

    @Override
    public AuthResult refresh(String refreshToken) {
        RefreshTokenService.Rotation r = refreshTokens.rotate(refreshToken);
        return result(r.user(), r.newToken());
    }

    @Override
    public void logout(String refreshToken) {
        refreshTokens.revoke(refreshToken);
    }

    private AuthResult result(AppUser user, String refreshToken) {
        return new AuthResult(accessTokens.issue(user), accessTokens.ttlSeconds(),
                refreshToken, refreshToken == null ? 0 : refreshTokens.ttlSeconds(), user);
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
