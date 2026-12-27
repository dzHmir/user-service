package com.innowise.academy.user_service.exception;

import org.springframework.security.access.AccessDeniedException;

public class UserAccessDeniedException extends AccessDeniedException {
  public UserAccessDeniedException(Long callerId, Long targetUserId) {
    super(ErrorCode.USER_ACCESS_DENIED.format(callerId, targetUserId));
  }
}
