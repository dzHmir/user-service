package com.innowise.academy.user_service.controller;

import com.innowise.academy.user_service.dto.request.PaymentCardRequestDto;
import com.innowise.academy.user_service.dto.request.UserRequestDto;
import com.innowise.academy.user_service.dto.response.PaymentCardResponseDto;
import com.innowise.academy.user_service.dto.response.UserResponseDto;
import com.innowise.academy.user_service.dto.response.UserWithCardsResponseDto;
import com.innowise.academy.user_service.security.SecurityUtils;
import com.innowise.academy.user_service.service.PaymentCardService;
import com.innowise.academy.user_service.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

  private final UserService userService;
  private final PaymentCardService paymentCardService;
  private final SecurityUtils securityUtils;

  @GetMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
  public ResponseEntity<UserWithCardsResponseDto> findById(@PathVariable @Positive Long id) {
    UserWithCardsResponseDto userWithCardsResponseDto = userService.findByIdWithCards(id);
    return ResponseEntity.ok(userWithCardsResponseDto);
  }

  @GetMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<Page<UserResponseDto>> findAll(
      @RequestParam(required = false) String name,
      @RequestParam(required = false) String surname,
      Pageable pageable) {
    Page<UserResponseDto> users = userService.findAll(name, surname, pageable);
    return ResponseEntity.ok(users);
  }

  @PostMapping
  public ResponseEntity<UserResponseDto> create(@Valid @RequestBody UserRequestDto dto) {
    UserResponseDto createdUser = userService.create(dto);
    return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
  public ResponseEntity<UserResponseDto> update(
      @PathVariable Long id, @Valid @RequestBody UserRequestDto dto) {
    UserResponseDto updatedUser = userService.update(id, dto);
    return ResponseEntity.ok(updatedUser);
  }

  @PatchMapping("/{id}/status")
  @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
  public ResponseEntity<UserResponseDto> setActive(
      @PathVariable Long id, @RequestParam boolean active) {
    UserResponseDto updatedUser = userService.setActive(id, active);
    return ResponseEntity.ok(updatedUser);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    userService.delete(id);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/cards")
  @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
  public ResponseEntity<PaymentCardResponseDto> createCard(
      @Valid @RequestBody PaymentCardRequestDto dto) {
    Long callerId = securityUtils.getCurrentUserId();
    PaymentCardResponseDto createdCard = paymentCardService.create(callerId, dto);
    return ResponseEntity.status(HttpStatus.CREATED).body(createdCard);
  }

  @GetMapping("/cards")
  @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
  public ResponseEntity<List<PaymentCardResponseDto>> findOwnCards() {
    Long callerId = securityUtils.getCurrentUserId();
    List<PaymentCardResponseDto> cards = paymentCardService.findByUserId(callerId);
    return ResponseEntity.ok(cards);
  }
}
