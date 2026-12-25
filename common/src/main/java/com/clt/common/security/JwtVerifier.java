package com.clt.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;

import java.nio.file.Path;
import java.security.PublicKey;

/** Verifies RS256 access tokens. Needs only the PUBLIC key, so any service can hold it safely. */
public class JwtVerifier {

    private final JwtParser parser;

    public JwtVerifier(PublicKey publicKey, String issuer) {
        this.parser = Jwts.parser().verifyWith(publicKey).requireIssuer(issuer).clockSkewSeconds(30).build();
    }

    public static JwtVerifier fromPem(Path publicKeyPem, String issuer) {
        return new JwtVerifier(PemKeys.publicKey(publicKeyPem), issuer);
    }

    /** @throws JwtException if the token is malformed, expired, wrongly signed or from another issuer */
    public Claims verify(String token) {
        return parser.parseSignedClaims(token).getPayload();
    }
}
