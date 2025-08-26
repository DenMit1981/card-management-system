package com.example.bankcards.service;

import com.example.bankcards.dto.request.CardBlockRequestDto;
import com.example.bankcards.dto.request.CardTransferRequestDto;
import com.example.bankcards.dto.request.CreateCardRequestDto;
import com.example.bankcards.dto.response.CardBlockResponseDto;
import com.example.bankcards.dto.response.CardResponseDto;
import com.example.bankcards.dto.response.CardTransferResponseDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardTransfer;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.CardStatus;
import com.example.bankcards.entity.enums.Role;
import com.example.bankcards.exception.*;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.mapper.CardTransferMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.CardTransferRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.impl.CardServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CardServiceImplTest {

    @InjectMocks
    private CardServiceImpl cardService;

    @Mock
    private CardRepository cardRepository;

    @Mock
    private CardTransferRepository cardTransferRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CardMapper cardMapper;

    @Mock
    private CardTransferMapper cardTransferMapper;

    private User admin;
    private User user;
    private Card userCard;
    private Card userCard2;

    @BeforeEach
    void setup() {
        admin = new User();
        admin.setId(1L);
        admin.setEmail("admin@example.com");
        admin.setPassword("testpassword1");
        admin.setRole(Role.ROLE_ADMIN);
        userRepository.save(admin);

        user = new User();
        user.setId(2L);
        user.setEmail("user@example.com");
        user.setPassword("testpassword2");
        user.setRole(Role.ROLE_USER);

        userCard = new Card();
        userCard.setId(1L);
        userCard.setNumber("1234 5678 1234 5678");
        userCard.setStatus(CardStatus.ACTIVE);
        userCard.setBalance(BigDecimal.valueOf(1000));
        userCard.setExpirationDate(YearMonth.now().plusMonths(1));
        userCard.setOwner(user);

        userCard2 = new Card();
        userCard2.setId(2L);
        userCard2.setNumber("1234 5678 1234 5679");
        userCard2.setStatus(CardStatus.ACTIVE);
        userCard2.setBalance(BigDecimal.valueOf(2000));
        userCard2.setExpirationDate(YearMonth.now().plusMonths(1));
        userCard2.setOwner(user);
    }

    @Test
    void createCard_shouldCreateCard() {
        CreateCardRequestDto request = new CreateCardRequestDto();
        request.setOwnerId(2L);
        request.setNumber("1234 5678 1234 5678");
        request.setExpirationDate(YearMonth.now().plusMonths(1));
        request.setBalance(BigDecimal.valueOf(1200));

        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(cardMapper.toEntity(request)).thenReturn(userCard);
        when(cardRepository.save(userCard)).thenReturn(userCard);
        when(cardMapper.toResponseDto(userCard)).thenReturn(new CardResponseDto());

        CardResponseDto response = cardService.create(request, "admin@example.com");

        assertNotNull(response);
        verify(cardRepository).save(userCard);
    }

    @Test
    void createCard_shouldThrowIfAdminCreatesForSelf() {
        CreateCardRequestDto request = new CreateCardRequestDto();
        request.setOwnerId(1L); // same as admin
        request.setNumber("1234 5678 1234 5678");
        request.setExpirationDate(YearMonth.now().plusMonths(1));
        request.setBalance(BigDecimal.valueOf(1200));

        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));

        assertThrows(AccessDeniedException.class, () -> cardService.create(request, "admin@example.com"));
    }

    @Test
    void createCard_shouldThrowIfNumberAlreadyExists() {
        CreateCardRequestDto request = new CreateCardRequestDto();
        request.setOwnerId(2L);
        request.setNumber("1234 5678 1234 5678");
        request.setExpirationDate(YearMonth.now().plusMonths(1));
        request.setBalance(BigDecimal.valueOf(1200));

        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        when(cardRepository.existsByNumber(request.getNumber())).thenReturn(true);

        assertThrows(CardNumberAlreadyExistsException.class, () -> cardService.create(request, "admin@example.com"));
    }

    @Test
    void createCard_shouldThrowIfNegativeBalance() {
        CreateCardRequestDto request = new CreateCardRequestDto();
        request.setOwnerId(2L);
        request.setNumber("1234 5678 1234 5678");
        request.setExpirationDate(YearMonth.now().plusMonths(1));
        request.setBalance(BigDecimal.valueOf(-500));

        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));

        assertThrows(NegativeBalanceException.class, () -> cardService.create(request, "admin@example.com"));
    }

    @Test
    void blockCard_shouldThrowIfNoBlockRequest() {
        userCard.setStatus(CardStatus.ACTIVE);

        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(userCard));

        assertThrows(CardBlockException.class, () -> cardService.block(1L, "admin@example.com"));
    }

    @Test
    void blockCard_shouldThrowIfNotAdmin() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        assertThrows(AccessDeniedException.class, () -> cardService.block(1L, "user@example.com"));
    }

    @Test
    void blockCard_shouldThrowIfCardNotFound() {
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () -> cardService.block(1L, "admin@example.com"));
    }

    @Test
    void activateCard_shouldActivateCard() {
        userCard.setStatus(CardStatus.BLOCKED);

        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(userCard));

        cardService.activate(1L, "admin@example.com");

        assertEquals(CardStatus.ACTIVE, userCard.getStatus());
        verify(cardRepository).save(userCard);
    }

    @Test
    void activateCard_shouldThrowIfNotAdmin() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        assertThrows(AccessDeniedException.class, () -> cardService.activate(1L, "user@example.com"));
    }

    @Test
    void activateCard_shouldThrowIfCardNotFound() {
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () -> cardService.activate(1L, "admin@example.com"));
    }

    @Test
    void deleteCard_shouldDeleteCard() {
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(userCard));

        cardService.deleteById(1L, "admin@example.com");

        verify(cardRepository).deleteById(1L);
    }

    @Test
    void deleteCard_shouldThrowIfNotAdmin() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        assertThrows(AccessDeniedException.class, () -> cardService.deleteById(1L, "user@example.com"));
    }

    @Test
    void getById_shouldReturnCardResponseDto_whenCardExistsAndUserIsAdmin() {
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(userCard));
        when(cardMapper.toResponseDto(userCard)).thenReturn(new CardResponseDto());

        CardResponseDto result = cardService.getById(1L, "admin@example.com");

        assertEquals(new CardResponseDto(), result);
        verify(userRepository).findByEmail("admin@example.com");
        verify(cardRepository).findById(1L);
        verify(cardMapper).toResponseDto(userCard);
    }

    @Test
    void getById_shouldThrowCardNotFoundException_whenCardDoesNotExist() {
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        when(cardRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () ->
                cardService.getById(99L, "admin@example.com"));

        verify(userRepository).findByEmail("admin@example.com");
        verify(cardRepository).findById(99L);
    }

    @Test
    void getById_shouldThrowAccessDeniedException_whenUserIsNotAdmin() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        assertThrows(AccessDeniedException.class, () ->
                cardService.getById(1L, "user@example.com"));

        verify(userRepository).findByEmail("user@example.com");
        verify(cardRepository, never()).findById(anyLong());
    }

    @Test
    void getAllForAdmin_shouldReturnFilteredAndSortedCards() {
        String login = "admin@example.com";
        String searchField = "status";
        String parameter = "ACTIVE";
        String sortField = "balance";
        String sortDirection = "DESC";
        int pageSize = 10;
        int pageNumber = 0;

        Card card = new Card();
        card.setId(1L);
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(BigDecimal.TEN);

        Page<Card> page = new PageImpl<>(List.of(card));

        when(userRepository.findByEmail(login)).thenReturn(Optional.of(admin));
        when(cardRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
        when(cardMapper.toResponseDto(any())).thenReturn(new CardResponseDto());

        List<CardResponseDto> result = cardService.getAllForAdmin(login, searchField, parameter, sortField, sortDirection, pageSize, pageNumber);

        assertEquals(1, result.size());
        verify(cardRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void getAllForAdmin_shouldThrowAccessDeniedForNonAdmin() {
        String login = "user@example.com";

        when(userRepository.findByEmail(login)).thenReturn(Optional.of(user));

        assertThrows(AccessDeniedException.class, () ->
                cardService.getAllForAdmin(login, "status", "ACTIVE", "id", "ASC", 10, 0)
        );
    }

    @Test
    void getAllForUser_shouldReturnCardsForUser() {
        String login = "user@example.com";
        String searchField = "status";
        String parameter = "ACTIVE";
        String sortField = "balance";
        String sortDirection = "DESC";
        int pageSize = 10;
        int pageNumber = 0;

        Page<Card> page = new PageImpl<>(List.of(userCard));

        when(userRepository.findByEmail(login)).thenReturn(Optional.of(user));
        when(cardRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
        when(cardMapper.toResponseDto(any())).thenReturn(new CardResponseDto());

        List<CardResponseDto> result = cardService.getAllForUser(login, searchField, parameter, sortField, sortDirection, pageSize, pageNumber);

        assertEquals(1, result.size());
        verify(cardRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void requestBlock_shouldRequestBlockSuccessfully() {
        CardBlockRequestDto requestDto = new CardBlockRequestDto();
        requestDto.setCardId(1L);
        requestDto.setReason("Lost card");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(userCard));
        when(cardMapper.toBlockResponseDto(userCard, "Lost card")).thenReturn(new CardBlockResponseDto());

        userCard.setStatus(CardStatus.ACTIVE);
        userCard.setBlockRequested(false);

        CardBlockResponseDto response = cardService.requestBlock(requestDto, "user@example.com");

        assertNotNull(response);
        assertTrue(userCard.isBlockRequested());
        verify(cardRepository).save(userCard);
    }

    @Test
    void requestBlock_shouldThrowIfCardAlreadyBlocked() {
        CardBlockRequestDto requestDto = new CardBlockRequestDto();
        requestDto.setCardId(1L);
        requestDto.setReason("Lost card");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(userCard));

        userCard.setStatus(CardStatus.BLOCKED);

        CardBlockException ex = assertThrows(CardBlockException.class,
                () -> cardService.requestBlock(requestDto, "user@example.com"));
        assertEquals("Card is already blocked", ex.getMessage());
    }

    @Test
    void requestBlock_shouldThrowIfBlockAlreadyRequested() {
        CardBlockRequestDto requestDto = new CardBlockRequestDto();
        requestDto.setCardId(1L);
        requestDto.setReason("Lost card");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(userCard));

        userCard.setStatus(CardStatus.ACTIVE);
        userCard.setBlockRequested(true);

        CardBlockException ex = assertThrows(CardBlockException.class,
                () -> cardService.requestBlock(requestDto, "user@example.com"));
        assertEquals("Block request has already been submitted for this card", ex.getMessage());
    }

    @Test
    void requestBlock_shouldThrowIfUserNotFound() {
        CardBlockRequestDto requestDto = new CardBlockRequestDto();
        requestDto.setCardId(1L);
        requestDto.setReason("Lost card");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> cardService.requestBlock(requestDto, "user@example.com"));
    }

    @Test
    void requestBlock_shouldThrowIfCardNotFound() {
        CardBlockRequestDto requestDto = new CardBlockRequestDto();
        requestDto.setCardId(1L);
        requestDto.setReason("Lost card");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class,
                () -> cardService.requestBlock(requestDto, "user@example.com"));
    }

    @Test
    void transferBetweenOwnCards_shouldTransferSuccessfully() {
        CardTransferRequestDto request = new CardTransferRequestDto();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(new BigDecimal("100.00"));

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(userCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(userCard2));
        when(cardTransferRepository.save(any(CardTransfer.class))).thenAnswer(i -> {
            CardTransfer transfer = i.getArgument(0);
            transfer.setId(1L);
            transfer.setOperationDate(LocalDateTime.now());
            return transfer;
        });
        when(cardTransferMapper.toResponseDto(any())).thenReturn(new CardTransferResponseDto());

        CardTransferResponseDto response = cardService.transferBetweenOwnCards(request, "user@example.com");

        assertNotNull(response);
        assertEquals(new BigDecimal("900.00"), userCard.getBalance());
        assertEquals(new BigDecimal("2100.00"), userCard2.getBalance());

        verify(cardRepository).save(userCard);
        verify(cardRepository).save(userCard2);
        verify(cardTransferRepository).save(any(CardTransfer.class));
        verify(cardTransferMapper).toResponseDto(any(CardTransfer.class));
    }

    @Test
    void transferBetweenOwnCards_shouldThrowIfUserNotFound() {
        CardTransferRequestDto request = new CardTransferRequestDto();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(new BigDecimal("100.00"));

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> cardService.transferBetweenOwnCards(request, "user@example.com"));
    }

    @Test
    void transferBetweenOwnCards_shouldThrowIfFromCardNotFound() {
        CardTransferRequestDto request = new CardTransferRequestDto();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(new BigDecimal("100.00"));

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class,
                () -> cardService.transferBetweenOwnCards(request, "user@example.com"));
    }

    @Test
    void transferBetweenOwnCards_shouldThrowIfToCardNotFound() {
        CardTransferRequestDto request = new CardTransferRequestDto();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(new BigDecimal("100.00"));

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(userCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class,
                () -> cardService.transferBetweenOwnCards(request, "user@example.com"));
    }

    @Test
    void transferBetweenOwnCards_shouldThrowIfInsufficientFunds() {
        CardTransferRequestDto request = new CardTransferRequestDto();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(new BigDecimal("1000.00"));

        userCard.setId(1L);
        userCard.setOwner(user);
        userCard.setStatus(CardStatus.ACTIVE);
        userCard.setBalance(new BigDecimal("500.00"));

        userCard2.setId(2L);
        userCard2.setOwner(user);
        userCard2.setStatus(CardStatus.ACTIVE);
        userCard2.setBalance(new BigDecimal("200.00"));

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(userCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(userCard2));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () ->
                cardService.transferBetweenOwnCards(request, "user@example.com"));

        assertEquals("Insufficient funds on the sender's card", exception.getMessage());

        verify(cardRepository).findById(1L);
        verify(cardRepository).findById(2L);
        verify(userRepository, times(3)).findByEmail("user@example.com");
    }

    @Test
    void getCardBalance_shouldReturnBalance() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(userCard));
        BigDecimal balance = cardService.getBalance(1L, "user@example.com");
        assertEquals(BigDecimal.valueOf(1000), balance);
    }

    @Test
    void getCardBalance_shouldThrowIfNotOwner() {
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        assertThrows(AccessDeniedException.class, () ->
                cardService.getBalance(1L, "admin@example.com"));
    }
}
