package com.example.bankcards.dto.request;

import com.example.bankcards.util.YearMonthDeserializer;
import com.example.bankcards.util.YearMonthSerializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.YearMonth;

@Data
@Setter
public class CreateCardRequestDto {

    private static final String CARD_NUMBER = "Enter card number";
    private static final String OWNER = "Enter owner ID";
    private static final String BALANCE = "Enter balance";

    @NotBlank(message = CARD_NUMBER)
    private String number;

    @NotNull(message = OWNER)
    private Long ownerId;

    @JsonSerialize(using = YearMonthSerializer.class)
    @JsonDeserialize(using = YearMonthDeserializer.class)
    private YearMonth expirationDate;

    @NotNull(message = BALANCE)
    @DecimalMin("0.00")
    private BigDecimal balance;
}
