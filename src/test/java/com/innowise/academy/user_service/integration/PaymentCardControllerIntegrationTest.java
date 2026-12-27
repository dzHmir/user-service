package com.innowise.academy.user_service.integration;

import com.innowise.academy.user_service.dto.request.PaymentCardRequestDto;
import com.innowise.academy.user_service.dto.request.UserRequestDto;
import com.innowise.academy.user_service.dto.response.PaymentCardResponseDto;
import com.innowise.academy.user_service.dto.response.UserWithCardsResponseDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PaymentCardControllerIntegrationTest extends AbstractIntegrationTest {

    private static final String ADMIN = "ADMIN";
    private static final String USER = "USER";

    @Autowired
    private TestRestTemplate restTemplate;

    private Long createUser(String name, String surname, String email) {
        UserRequestDto userDto = new UserRequestDto(name, surname, LocalDate.of(1990, 1, 1), email);
        ResponseEntity<UserWithCardsResponseDto> response = restTemplate.postForEntity(
                "/api/users", userDto, UserWithCardsResponseDto.class);
        return response.getBody().id();
    }

    private ResponseEntity<PaymentCardResponseDto> createOwnCard(
            Long userId, String role, PaymentCardRequestDto cardDto) {
        return restTemplate.exchange(
                "/api/users/cards",
                HttpMethod.POST,
                authEntity(userId, role, cardDto),
                PaymentCardResponseDto.class);
    }

    @Test
    void shouldFilterCards_byOwnerNameAndSurname() {
        Long userId = createUser("Filter", "Target", "filter.cards@example.com");
        PaymentCardRequestDto cardDto = new PaymentCardRequestDto(
                "4000000000000010", "Filter Target", LocalDate.of(2030, 1, 1));
        createOwnCard(userId, USER, cardDto);

        ResponseEntity<String> byName = restTemplate.exchange(
                "/api/cards?name=Filter",
                HttpMethod.GET,
                authEntity(userId, ADMIN),
                String.class);
        ResponseEntity<String> bySurname = restTemplate.exchange(
                "/api/cards?surname=Target",
                HttpMethod.GET,
                authEntity(userId, ADMIN),
                String.class);

        assertEquals(HttpStatus.OK, byName.getStatusCode());
        assertEquals(HttpStatus.OK, bySurname.getStatusCode());
        assertEquals(true, byName.getBody().contains("4000000000000010"));
        assertEquals(true, bySurname.getBody().contains("4000000000000010"));
    }

    @Test
    void shouldCreateCard_forExistingUser() {
        Long userId = createUser("Ivan", "Petrov", "ivan.cards@example.com");

        PaymentCardRequestDto cardDto = new PaymentCardRequestDto(
                "4000000000000001", "Ivan Petrov", LocalDate.of(2030, 1, 1));

        ResponseEntity<PaymentCardResponseDto> response = createOwnCard(userId, USER, cardDto);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(userId, response.getBody().userId());
    }

    @Test
    void shouldReturnOwnCards_forCurrentUser() {
        Long userId = createUser("Own", "Cards", "own.cards@example.com");
        PaymentCardRequestDto cardDto = new PaymentCardRequestDto(
                "4000000000000011", "Own Cards", LocalDate.of(2030, 1, 1));
        createOwnCard(userId, USER, cardDto);

        ResponseEntity<PaymentCardResponseDto[]> response = restTemplate.exchange(
                "/api/users/cards",
                HttpMethod.GET,
                authEntity(userId, USER),
                PaymentCardResponseDto[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().length);
        assertEquals(userId, response.getBody()[0].userId());
    }

    @Test
    void shouldReturnNotFound_whenCreatingCardForMissingUser() {
        PaymentCardRequestDto cardDto = new PaymentCardRequestDto(
                "4000000000000001", "Ghost", LocalDate.of(2030, 1, 1));

        ResponseEntity<Object> response = restTemplate.exchange(
                "/api/users/cards",
                HttpMethod.POST,
                authEntity(999999L, USER, cardDto),
                Object.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void shouldReturnCard_whenCardExists() {
        Long userId = createUser("Anna", "Smith", "anna.cards@example.com");
        PaymentCardRequestDto cardDto = new PaymentCardRequestDto(
                "4000000000000002", "Anna Smith", LocalDate.of(2030, 1, 1));
        ResponseEntity<PaymentCardResponseDto> createResponse = createOwnCard(userId, USER, cardDto);
        Long cardId = createResponse.getBody().id();

        ResponseEntity<PaymentCardResponseDto> getResponse = restTemplate.exchange(
                "/api/cards/" + cardId,
                HttpMethod.GET,
                authEntity(userId, USER),
                PaymentCardResponseDto.class);

        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        assertEquals("4000000000000002", getResponse.getBody().number());
    }

    @Test
    void shouldReturnForbidden_whenUserRequestsAnotherUsersCard() {
        Long userId = createUser("Nina", "Protected", "nina.protected@example.com");
        PaymentCardRequestDto cardDto = new PaymentCardRequestDto(
                "4000000000000099", "Nina Protected", LocalDate.of(2030, 1, 1));
        ResponseEntity<PaymentCardResponseDto> createResponse = createOwnCard(userId, USER, cardDto);
        Long cardId = createResponse.getBody().id();
        Long otherUserId = userId + 1000;

        ResponseEntity<Object> getResponse = restTemplate.exchange(
                "/api/cards/" + cardId,
                HttpMethod.GET,
                authEntity(otherUserId, USER),
                Object.class);

        assertEquals(HttpStatus.FORBIDDEN, getResponse.getStatusCode());
    }

    @Test
    void shouldAllowAdmin_toAccessAnyUsersCard() {
        Long userId = createUser("Pavel", "AdminCase", "pavel.admin@example.com");
        PaymentCardRequestDto cardDto = new PaymentCardRequestDto(
                "4000000000000098", "Pavel AdminCase", LocalDate.of(2030, 1, 1));
        ResponseEntity<PaymentCardResponseDto> createResponse = createOwnCard(userId, USER, cardDto);
        Long cardId = createResponse.getBody().id();
        Long adminId = userId + 1000;

        ResponseEntity<PaymentCardResponseDto> getResponse = restTemplate.exchange(
                "/api/cards/" + cardId,
                HttpMethod.GET,
                authEntity(adminId, ADMIN),
                PaymentCardResponseDto.class);

        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
    }

    @Test
    void shouldUpdateCard() {
        Long userId = createUser("Oleg", "Card", "oleg.cards@example.com");
        PaymentCardRequestDto cardDto = new PaymentCardRequestDto(
                "4000000000000003", "Oleg Card", LocalDate.of(2030, 1, 1));
        ResponseEntity<PaymentCardResponseDto> createResponse = createOwnCard(userId, USER, cardDto);
        Long cardId = createResponse.getBody().id();

        PaymentCardRequestDto updateDto = new PaymentCardRequestDto(
                "4000000000009999", "Updated Holder", LocalDate.of(2031, 1, 1));
        restTemplate.exchange(
                "/api/cards/" + cardId,
                HttpMethod.PUT,
                authEntity(userId, USER, updateDto),
                PaymentCardResponseDto.class);

        ResponseEntity<PaymentCardResponseDto> getResponse = restTemplate.exchange(
                "/api/cards/" + cardId,
                HttpMethod.GET,
                authEntity(userId, USER),
                PaymentCardResponseDto.class);

        assertEquals("Updated Holder", getResponse.getBody().holder());
    }

    @Test
    void shouldDeactivateCard() {
        Long userId = createUser("Kate", "Card", "kate.cards@example.com");
        PaymentCardRequestDto cardDto = new PaymentCardRequestDto(
                "4000000000000004", "Kate Card", LocalDate.of(2030, 1, 1));
        ResponseEntity<PaymentCardResponseDto> createResponse = createOwnCard(userId, USER, cardDto);
        Long cardId = createResponse.getBody().id();

        restTemplate.exchange(
                "/api/cards/" + cardId + "/status?active=false",
                HttpMethod.PUT,
                authEntity(userId, USER),
                PaymentCardResponseDto.class);

        ResponseEntity<PaymentCardResponseDto> getResponse = restTemplate.exchange(
                "/api/cards/" + cardId,
                HttpMethod.GET,
                authEntity(userId, USER),
                PaymentCardResponseDto.class);

        assertEquals(false, getResponse.getBody().active());
    }

    @Test
    void shouldDeleteCard() {
        Long userId = createUser("Boris", "Card", "boris.cards@example.com");
        PaymentCardRequestDto cardDto = new PaymentCardRequestDto(
                "4000000000000005", "Boris Card", LocalDate.of(2030, 1, 1));
        ResponseEntity<PaymentCardResponseDto> createResponse = createOwnCard(userId, USER, cardDto);
        Long cardId = createResponse.getBody().id();

        restTemplate.exchange(
                "/api/cards/" + cardId,
                HttpMethod.DELETE,
                authEntity(userId, USER),
                Void.class);

        ResponseEntity<Object> getResponse = restTemplate.exchange(
                "/api/cards/" + cardId,
                HttpMethod.GET,
                authEntity(userId, ADMIN),
                Object.class);

        assertEquals(HttpStatus.NOT_FOUND, getResponse.getStatusCode());
    }

    @Test
    void shouldReturnConflict_whenExceedingMaxActiveCards() {
        Long userId = createUser("Limit", "Tester", "limit.tester@example.com");

        for (int i = 1; i <= 5; i++) {
            PaymentCardRequestDto cardDto = new PaymentCardRequestDto(
                    "400000000000000" + i, "Limit Tester", LocalDate.of(2030, 1, 1));
            ResponseEntity<PaymentCardResponseDto> response = createOwnCard(userId, USER, cardDto);
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
        }

        PaymentCardRequestDto sixthCardDto = new PaymentCardRequestDto(
                "4000000000000006", "Limit Tester", LocalDate.of(2030, 1, 1));
        ResponseEntity<Object> response = restTemplate.exchange(
                "/api/users/cards",
                HttpMethod.POST,
                authEntity(userId, USER, sixthCardDto),
                Object.class);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void shouldCascadeDeleteCards_whenUserIsDeleted() {
        Long userId = createUser("Cascade", "Test", "cascade.test@example.com");
        PaymentCardRequestDto cardDto = new PaymentCardRequestDto(
                "4000000000000007", "Cascade Test", LocalDate.of(2030, 1, 1));
        ResponseEntity<PaymentCardResponseDto> createResponse = createOwnCard(userId, USER, cardDto);
        Long cardId = createResponse.getBody().id();

        restTemplate.exchange(
                "/api/users/" + userId,
                HttpMethod.DELETE,
                authEntity(userId, USER),
                Void.class);

        ResponseEntity<Object> getCardResponse = restTemplate.exchange(
                "/api/cards/" + cardId,
                HttpMethod.GET,
                authEntity(userId, ADMIN),
                Object.class);

        assertEquals(HttpStatus.NOT_FOUND, getCardResponse.getStatusCode());
    }
}
