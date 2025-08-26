package com.example.bankcards.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Setter;

@Data
@Setter
public class CardBlockRequestDto {

    private static final String CARD_ID = "Enter card ID";

    @NotNull(message = CARD_ID)
    private Long cardId;

    private String reason;
}

