package com.example.bankcards.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Setter;

import java.math.BigDecimal;

@Data
@Setter
public class CardTransferRequestDto {

    private static final String CARD_ID = "Enter card ID";
    private static final String AMOUNT = "Enter amount";

    @NotNull(message = CARD_ID)
    private Long fromCardId;

    @NotNull(message = CARD_ID)
    private Long toCardId;

    @NotNull(message = AMOUNT)
    @DecimalMin("0.01")
    private BigDecimal amount;
}
