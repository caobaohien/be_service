package com.clt.identity.service;

import com.clt.identity.config.JwtProperties;
import com.clt.identity.entity.AppUser;
import com.clt.common.security.PemKeys;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.security.PrivateKey;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/** Signs short-lived access tokens (RS256). Single responsibility: token creation. */
@Component
public class AccessTokenIssuer {

    private final JwtProperties props;
    private final Clock clock;
    private final PrivateKey privateKey;

    public AccessTokenIssuer(JwtProperties props, Clock clock) {
        this.props = props;
        this.clock = clock;
        this.privateKey = PemKeys.privateKey(Path.of(props.privateKeyPath()));
    }

    public long ttlSeconds() {
        return props.accessTtl().toSeconds();
    }

    public String issue(AppUser user) {
        Instant now = clock.instant();
        return Jwts.builder()
                .issuer(props.issuer())
                .subject(user.getId().toString())
                .id(UUID.randomUUID().toString())
                .claim("firstName", user.getFirstName())
                .claim("lastName", user.getLastName())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(props.accessTtl())))
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }
}
