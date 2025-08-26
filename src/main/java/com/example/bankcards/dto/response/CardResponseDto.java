package com.example.bankcards.dto.response;

import com.example.bankcards.entity.enums.CardStatus;
import com.example.bankcards.util.YearMonthDeserializer;
import com.example.bankcards.util.YearMonthSerializer;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Data;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.YearMonth;

@Data
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CardResponseDto {

    private Long id;

    private String number;

    private UserResponseDto owner;

    @JsonSerialize(using = YearMonthSerializer.class)
    @JsonDeserialize(using = YearMonthDeserializer.class)
    private YearMonth expirationDate;

    private CardStatus status;

    private BigDecimal balance;

    private boolean blockRequested;
}
