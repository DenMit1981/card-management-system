package com.example.bankcards.service.impl;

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
import com.example.bankcards.service.CardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardServiceImpl implements CardService {

    private static final String USER_NOT_FOUND = "User with %s %s not found";

    private final CardRepository cardRepository;
    private final CardTransferRepository cardTransferRepository;
    private final UserRepository userRepository;
    private final CardMapper cardMapper;
    private final CardTransferMapper cardTransferMapper;

    @Override
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public CardResponseDto create(CreateCardRequestDto createCardRequestDto, String login) {
        validateCardCreationByAdmin(login, createCardRequestDto);

        User owner = getUserById(createCardRequestDto.getOwnerId());

        Card card = cardMapper.toEntity(createCardRequestDto);

        if (card.getExpirationDate().isBefore(YearMonth.now())) {
            card.setStatus(CardStatus.EXPIRED);
        }

        owner.addCard(card);

        CardResponseDto cardResponseDto = cardMapper.toResponseDto(cardRepository.save(card));

        log.info("New card has been created by admin successfully");

        return cardResponseDto;
    }

    @Override
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void block(Long cardId, String login) {
        checkAccess(Role.ROLE_ADMIN, login);

        Card card = getCardById(cardId);

        if (!card.isBlockRequested()) {
            throw new CardBlockException("Block request must be submitted by the user before admin can block the card");
        }

        card.setStatus(CardStatus.BLOCKED);
        card.setBlockRequested(false);

        cardRepository.save(card);

        log.info("Card with id {} has been blocked by admin", cardId);
    }

    @Override
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void activate(Long cardId, String login) {
        checkAccess(Role.ROLE_ADMIN, login);

        Card card = getCardById(cardId);

        card.setStatus(CardStatus.ACTIVE);

        cardRepository.save(card);

        log.info("Card with id {} has been activated by admin", cardId);
    }

    @Override
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void deleteById(Long cardId, String login) {
        checkAccess(Role.ROLE_ADMIN, login);

        cardRepository.findById(cardId);
        cardRepository.deleteById(cardId);

        log.info("Card with id {} has been deleted by admin", cardId);
    }

    @Override
    public CardResponseDto getById(Long cardId, String login) {
        checkAccess(Role.ROLE_ADMIN, login);

        return cardMapper.toResponseDto(getCardById(cardId));
    }

    @Override
    public List<CardResponseDto> getAllForAdmin(String login, String searchField, String parameter, String sortField, String sortDirection, int pageSize, int pageNumber) {
        checkAccess(Role.ROLE_ADMIN, login);

        Pageable pageable = PageRequest.of(pageNumber, pageSize, buildSort(sortField, sortDirection));

        Specification<Card> spec = buildSpecification(searchField, parameter);
        Page<Card> page = (spec == null)
                ? cardRepository.findAll(pageable)
                : cardRepository.findAll(spec, pageable);

        return page.stream()
                .map(cardMapper::toResponseDto)
                .toList();
    }

    @Override
    public List<CardResponseDto> getAllForUser(String login, String searchField, String parameter, String sortField, String sortDirection, int pageSize, int pageNumber) {
        checkAccess(Role.ROLE_USER, login);

        User user = getUserByLogin(login);

        Pageable pageable = PageRequest.of(pageNumber, pageSize, buildSort(sortField, sortDirection));

        Specification<Card> spec = buildSpecification(searchField, parameter);
        Specification<Card> userSpec = (root, query, cb) -> cb.equal(root.get("owner"), user);
        Specification<Card> finalSpec = (spec == null) ? userSpec : userSpec.and(spec);

        Page<Card> page = cardRepository.findAll(finalSpec, pageable);

        return page.stream()
                .map(cardMapper::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public CardBlockResponseDto requestBlock(CardBlockRequestDto requestDto, String login) {
        checkAccess(Role.ROLE_USER, login);

        Card card = getCardForCurrentUser(requestDto.getCardId(), login);

        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new CardBlockException("Card is already blocked");
        }

        if (card.isBlockRequested()) {
            throw new CardBlockException("Block request has already been submitted for this card");
        }

        card.setBlockRequested(true);
        cardRepository.save(card);

        log.info("User '{}' requested block for card with id {}. Reason: {}", login, card.getId(), requestDto.getReason());

        return cardMapper.toBlockResponseDto(card, requestDto.getReason());
    }

    @Override
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public CardTransferResponseDto transferBetweenOwnCards(CardTransferRequestDto request, String login) {
        checkAccess(Role.ROLE_USER, login);

        log.info("User '{}' initiated transfer between own cards: fromCardId={}, toCardId={}, amount={}",
                login, request.getFromCardId(), request.getToCardId(), request.getAmount());

        Card fromCard = getCardForCurrentUser(request.getFromCardId(), login);
        Card toCard = getCardForCurrentUser(request.getToCardId(), login);

        validateTransfer(fromCard, toCard, request.getAmount());

        fromCard.setBalance(fromCard.getBalance().subtract(request.getAmount()));
        toCard.setBalance(toCard.getBalance().add(request.getAmount()));

        log.debug("Transfer validated and balances updated: fromCard balance={}, toCard balance={}",
                fromCard.getBalance(), toCard.getBalance());

        CardTransfer transfer = new CardTransfer();
        transfer.setFromCard(fromCard);
        transfer.setToCard(toCard);
        transfer.setAmount(request.getAmount());
        transfer.setOperationDate(LocalDateTime.now());

        cardRepository.save(fromCard);
        cardRepository.save(toCard);

        CardTransfer savedTransfer = cardTransferRepository.save(transfer);

        log.info("Transfer completed successfully: transferId={}, operationDate={}",
                savedTransfer.getId(), savedTransfer.getOperationDate());

        return cardTransferMapper.toResponseDto(savedTransfer);
    }

    @Override
    public CardTransferResponseDto getTransferByIdForCurrentUser(Long transferId, String login) {
        checkAccess(Role.ROLE_USER, login);

        User user = getUserByLogin(login);

        CardTransfer transfer = cardTransferRepository.findById(transferId)
                .orElseThrow(CardTransferNotFoundException::new);

        if (!transfer.getFromCard().getOwner().getId().equals(user.getId()) &&
                !transfer.getToCard().getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Access denied to someone else's transfer");
        }

        return cardTransferMapper.toResponseDto(transfer);
    }

    @Override
    public BigDecimal getBalance(Long cardId, String login) {
        checkAccess(Role.ROLE_USER, login);

        return getCardForCurrentUser(cardId, login).getBalance();
    }

    private Card getCardById(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(CardNotFoundException::new);
    }

    private Card getCardForCurrentUser(Long cardId, String login) {
        User user = getUserByLogin(login);
        Card card = getCardById(cardId);

        if (!card.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Access denied to someone else's card");
        }

        return card;
    }

    private User getUserByLogin(String login) {
        return userRepository.findByEmail(login)
                .orElseThrow(() -> new UserNotFoundException(String.format(USER_NOT_FOUND, "login", login)));
    }

    private User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(String.format(USER_NOT_FOUND, "id", userId)));
    }

    private Sort buildSort(String field, String direction) {
        Sort.Direction dir = direction.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(dir, field);
    }

    private Specification<Card> buildSpecification(String field, String value) {
        if (field == null || field.equalsIgnoreCase("default") || value == null || value.isBlank()) {
            return null;
        }

        return switch (field) {
            case "id" -> (root, query, cb) -> cb.equal(root.get("id"), Long.valueOf(value));
            case "number" -> (root, query, cb) -> cb.like(cb.lower(root.get("number")), value.toLowerCase() + "%");
            case "status" -> (root, query, cb) -> cb.equal(root.get("status"), CardStatus.valueOf(value.toUpperCase()));
            case "expirationDate" -> {
                YearMonth ym = YearMonth.parse(value);
                yield (root, query, cb) -> cb.equal(root.get("expirationDate"), ym);
            }
            case "balance" -> (root, query, cb) -> cb.equal(root.get("balance"), new BigDecimal(value));
            case "owner" -> (root, query, cb) -> cb.like(cb.lower(root.get("owner").get("name")), value.toLowerCase() + "%");
            default -> (root, query, cb) -> cb.disjunction();
        };
    }

    private void validateCardCreationByAdmin(String login, CreateCardRequestDto requestDto) {
        User currentUser = getUserByLogin(login);

        checkAccess(Role.ROLE_ADMIN, login);

        if (currentUser.getId().equals(requestDto.getOwnerId())) {
            throw new AccessDeniedException("Admin cannot create a card for themselves");
        }

        if (cardRepository.existsByNumber(requestDto.getNumber())) {
            throw new CardNumberAlreadyExistsException("Card number already exists");
        }

        if (requestDto.getBalance() == null || requestDto.getBalance().compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegativeBalanceException();
        }
    }

    private void validateTransfer(Card fromCard, Card toCard, BigDecimal amount) {
        if (fromCard.getStatus() == CardStatus.BLOCKED || fromCard.getStatus() == CardStatus.EXPIRED) {
            throw new AccessDeniedException("Sender card is " + fromCard.getStatus().name().toLowerCase());
        }

        if (toCard.getStatus() == CardStatus.BLOCKED || toCard.getStatus() == CardStatus.EXPIRED) {
            throw new AccessDeniedException("Receiver card is " + toCard.getStatus().name().toLowerCase());
        }

        if (fromCard.getBalance().compareTo(amount) < 0) {
            throw new AccessDeniedException("Insufficient funds on the sender's card");
        }
    }

    private void checkAccess(Role expectedRole, String login) {
        User currentUser = getUserByLogin(login);
        Role actualRole = currentUser.getRole();

        if (!actualRole.equals(expectedRole)) {
            throw new AccessDeniedException("Access denied for role: " + actualRole);
        }
    }
}
