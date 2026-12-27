package com.innowise.academy.user_service.exception;

import org.springframework.security.access.AccessDeniedException;

public class CardAccessDeniedException extends AccessDeniedException {

  public CardAccessDeniedException(Long callerId, Long cardId) {
    super(ErrorCode.CARD_ACCESS_DENIED.format(callerId, cardId));
  }
}
