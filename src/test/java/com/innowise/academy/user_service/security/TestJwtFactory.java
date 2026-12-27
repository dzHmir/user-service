package com.innowise.academy.user_service.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

public final class TestJwtFactory {

  private TestJwtFactory() {}

  public static String token(Long userId, String role) {
    Instant now = Instant.now();
    JWTClaimsSet claims =
        new JWTClaimsSet.Builder()
            .subject(String.valueOf(userId))
            .claim("role", role)
            .issueTime(Date.from(now))
            .expirationTime(Date.from(now.plus(Duration.ofMinutes(15))))
            .build();

    SignedJWT signedJwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims);
    try {
      signedJwt.sign(new RSASSASigner(TestJwtConfig.privateKey()));
    } catch (com.nimbusds.jose.JOSEException e) {
      throw new IllegalStateException("Failed to sign test JWT", e);
    }
    return signedJwt.serialize();
  }
}
