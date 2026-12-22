package com.radiofind.track.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Clock;
import java.time.Duration;
import java.util.Date;
import java.util.Optional;

@Service
public class AudioStreamTokens {

  private static final Duration TTL = Duration.ofHours(6);

  private static final String SCOPE_CLAIM = "scope";

  private static final String AUDIO_SCOPE = "track-audio";

  private static final String DOWNLOAD_CLAIM = "download";

  private final Key key;

  private final Clock clock;

  public AudioStreamTokens(@Value("${jwt.secret}") String secret, Clock clock) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.clock = clock;
  }

  public String issue(long trackId, boolean downloadable) {
    return Jwts.builder()
        .setSubject(String.valueOf(trackId))
        .claim(SCOPE_CLAIM, AUDIO_SCOPE)
        .claim(DOWNLOAD_CLAIM, downloadable)
        .setExpiration(Date.from(clock.instant().plus(TTL)))
        .signWith(key, SignatureAlgorithm.HS256)
        .compact();
  }

  public boolean grants(String token, long trackId) {
    return audioClaimsOf(token, trackId).isPresent();
  }

  public boolean grantsDownload(String token, long trackId) {
    return audioClaimsOf(token, trackId)
        .map(claims -> Boolean.TRUE.equals(claims.get(DOWNLOAD_CLAIM, Boolean.class)))
        .orElse(false);
  }

  private Optional<Claims> audioClaimsOf(String token, long trackId) {
    Claims claims;

    try {
      claims = Jwts.parserBuilder()
          .setSigningKey(key)
          .setClock(() -> Date.from(clock.instant()))
          .build()
          .parseClaimsJws(token)
          .getBody();
    } catch (JwtException | IllegalArgumentException _) {
      return Optional.empty();
    }

    return Optional.of(claims)
        .filter(body -> AUDIO_SCOPE.equals(body.get(SCOPE_CLAIM)))
        .filter(body -> String.valueOf(trackId).equals(body.getSubject()));
  }
}
