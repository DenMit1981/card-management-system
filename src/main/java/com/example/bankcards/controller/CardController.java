package com.example.bankcards.controller;

import com.example.bankcards.dto.request.CardBlockRequestDto;
import com.example.bankcards.dto.request.CardTransferRequestDto;
import com.example.bankcards.dto.request.CreateCardRequestDto;
import com.example.bankcards.dto.response.CardBlockResponseDto;
import com.example.bankcards.dto.response.CardResponseDto;
import com.example.bankcards.dto.response.CardTransferResponseDto;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/cards")
@Tag(name = "Card controller")
public class CardController {

    private final CardService cardService;

    @PostMapping("/add")
    @Operation(summary = "Admin: Create new card")
    @ResponseStatus(HttpStatus.CREATED)
    public CardResponseDto create(@RequestBody @Valid CreateCardRequestDto request, Principal principal) {
        return cardService.create(request, principal.getName());
    }

    @PutMapping("/{cardId}/block")
    @Operation(summary = "Admin: Block card")
    @ResponseStatus(HttpStatus.OK)
    public void block(@PathVariable Long cardId, Principal principal) {
        cardService.block(cardId, principal.getName());
    }

    @PutMapping("/{cardId}/activate")
    @Operation(summary = "Admin: Activate card")
    @ResponseStatus(HttpStatus.OK)
    public void activate(@PathVariable Long cardId, Principal principal) {
        cardService.activate(cardId, principal.getName());
    }

    @DeleteMapping("/{cardId}")
    @Operation(summary = "Admin: Delete card")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long cardId, Principal principal) {
        cardService.deleteById(cardId, principal.getName());
    }

    @GetMapping("/{cardId}")
    @Operation(summary = "Admin: Get card by id")
    @ResponseStatus(HttpStatus.OK)
    public CardResponseDto getById(@PathVariable Long cardId, Principal principal) {
        return cardService.getById(cardId, principal.getName());
    }

    @GetMapping("/all")
    @Operation(summary = "Admin: Get all cards (filtered, paginated, sorted)")
    @ResponseStatus(HttpStatus.OK)
    public List<CardResponseDto> getAllCards(Principal principal,
                                             @RequestParam(value = "searchField", required = false) String searchField,
                                             @RequestParam(value = "parameter", required = false) String parameter,
                                             @RequestParam(value = "sortField", defaultValue = "id") String sortField,
                                             @RequestParam(value = "sortDirection", defaultValue = "asc") String sortDirection,
                                             @RequestParam(value = "pageSize", defaultValue = "25") int pageSize,
                                             @RequestParam(value = "pageNumber", defaultValue = "0") int pageNumber) {
        return cardService.getAllForAdmin(principal.getName(), searchField, parameter, sortField, sortDirection, pageSize, pageNumber);
    }

    @GetMapping("/my")
    @Operation(summary = "User: Get user cards (filtered, paginated, sorted)")
    @ResponseStatus(HttpStatus.OK)
    public List<CardResponseDto> getUserCards(@RequestParam(value = "searchField", required = false) String searchField,
                                              @RequestParam(value = "parameter", required = false) String parameter,
                                              @RequestParam(value = "sortField", defaultValue = "id") String sortField,
                                              @RequestParam(value = "sortDirection", defaultValue = "asc") String sortDirection,
                                              @RequestParam(value = "pageSize", defaultValue = "25") int pageSize,
                                              @RequestParam(value = "pageNumber", defaultValue = "0") int pageNumber,
                                              Principal principal) {
        return cardService.getAllForUser(principal.getName(), searchField, parameter, sortField, sortDirection, pageSize, pageNumber);
    }

    @PostMapping("/block-request")
    @Operation(summary = "User: Request card block")
    @ResponseStatus(HttpStatus.OK)
    public CardBlockResponseDto requestBlock(@RequestBody CardBlockRequestDto requestDto, Principal principal) {
        return cardService.requestBlock(requestDto, principal.getName());
    }

    @PostMapping("/transfer")
    @Operation(summary = "User: Transfer between own cards")
    @ResponseStatus(HttpStatus.OK)
    public CardTransferResponseDto transfer(@RequestBody @Valid CardTransferRequestDto request, Principal principal) {
        return cardService.transferBetweenOwnCards(request, principal.getName());
    }

    @GetMapping("/{cardId}/balance")
    @Operation(summary = "User: Get card balance")
    @ResponseStatus(HttpStatus.OK)
    public BigDecimal getBalance(@PathVariable Long cardId, Principal principal) {
        return cardService.getBalance(cardId, principal.getName());
    }

    @GetMapping("/transfer/{transferId}")
    @Operation(summary = "User: Get transfer by id")
    @ResponseStatus(HttpStatus.OK)
    public CardTransferResponseDto getTransferByIdForCurrentUser(@PathVariable Long transferId, Principal principal) {
        return cardService.getTransferByIdForCurrentUser(transferId, principal.getName());
    }
}
