package com.example.bankcards.service;

import com.example.bankcards.dto.request.CardBlockRequestDto;
import com.example.bankcards.dto.request.CardTransferRequestDto;
import com.example.bankcards.dto.request.CreateCardRequestDto;
import com.example.bankcards.dto.response.CardBlockResponseDto;
import com.example.bankcards.dto.response.CardResponseDto;
import com.example.bankcards.dto.response.CardTransferResponseDto;

import java.math.BigDecimal;
import java.util.List;

public interface CardService {

    CardResponseDto create(CreateCardRequestDto createCardRequestDto, String login);

    void block(Long cardId, String login);

    void activate(Long cardId, String login);

    void deleteById(Long cardId, String login);

    CardResponseDto getById(Long cardId, String login);

    List<CardResponseDto> getAllForAdmin(String login, String searchField, String parameter, String sortField, String sortDirection, int pageSize, int pageNumber);

    List<CardResponseDto> getAllForUser(String login, String searchField, String parameter, String sortField, String sortDirection, int pageSize, int pageNumber);

    CardBlockResponseDto requestBlock(CardBlockRequestDto requestDto, String login);

    CardTransferResponseDto transferBetweenOwnCards(CardTransferRequestDto request, String login);

    CardTransferResponseDto getTransferByIdForCurrentUser(Long transferId, String login);

    BigDecimal getBalance(Long cardId, String login);
}
