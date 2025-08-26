package com.example.bankcards.mapper;

import com.example.bankcards.dto.request.CreateCardRequestDto;
import com.example.bankcards.dto.response.CardBlockResponseDto;
import com.example.bankcards.dto.response.CardResponseDto;
import com.example.bankcards.entity.Card;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Set;

@Mapper(componentModel = "spring")
public interface CardMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "status", constant = "ACTIVE")
    Card toEntity(CreateCardRequestDto request);

    @Mapping(target = "number", expression = "java(com.example.bankcards.util.CardNumberMaskUtil.mask(card.getNumber()))")
    CardResponseDto toResponseDto(Card card);

    @Mapping(target = "cardId", source = "card.id")
    CardBlockResponseDto toBlockResponseDto(Card card, String reason);

    Set<CardResponseDto> toResponseDtos(Set<Card> cards);
}
