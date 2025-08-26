package com.example.bankcards.mapper;

import com.example.bankcards.dto.response.CardTransferResponseDto;
import com.example.bankcards.entity.CardTransfer;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CardTransferMapper {

    CardTransferResponseDto toResponseDto(CardTransfer transfer);
}
