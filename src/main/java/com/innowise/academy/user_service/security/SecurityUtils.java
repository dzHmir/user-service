package com.innowise.academy.user_service.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtils {
  public Long getCurrentUserId() {
    return Long.valueOf(currentJwt().getSubject());
  }

  public boolean isAdmin() {
    return "ADMIN".equals(currentJwt().getClaimAsString("role"));
  }

  private Jwt currentJwt() {
    return (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
  }
}
