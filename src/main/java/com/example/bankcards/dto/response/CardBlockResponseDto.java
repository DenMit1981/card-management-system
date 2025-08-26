package com.example.bankcards.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.Setter;

@Data
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CardBlockResponseDto {

    private Long cardId;

    private UserResponseDto owner;

    private String reason;
}
