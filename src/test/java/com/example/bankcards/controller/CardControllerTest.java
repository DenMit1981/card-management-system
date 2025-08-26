package com.example.bankcards.controller;

import com.example.bankcards.dto.request.CardBlockRequestDto;
import com.example.bankcards.dto.request.CardTransferRequestDto;
import com.example.bankcards.dto.request.CreateCardRequestDto;
import com.example.bankcards.dto.response.CardBlockResponseDto;
import com.example.bankcards.dto.response.CardResponseDto;
import com.example.bankcards.dto.response.CardTransferResponseDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.Role;
import com.example.bankcards.security.model.CustomUserDetails;
import com.example.bankcards.service.CardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
public class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CardService cardService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String login = "admin@example.com";

    @BeforeEach
    void setupSecurityContext() {
        User user = new User();
        user.setId(1L);
        user.setEmail(login);
        user.setPassword("testpassword");
        user.setRole(Role.ROLE_ADMIN);

        CustomUserDetails customUserDetails = new CustomUserDetails(user);
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(customUserDetails, null, customUserDetails.getAuthorities());

        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    void testCreateCard() throws Exception {
        CreateCardRequestDto request = new CreateCardRequestDto();
        request.setOwnerId(1L);
        request.setNumber("1234 5678 1234 5678");
        request.setExpirationDate(YearMonth.now().plusMonths(1));
        request.setBalance(BigDecimal.valueOf(1200));

        CardResponseDto response = new CardResponseDto();
        response.setId(1L);
        response.setNumber("**** **** **** 5678");

        when(cardService.create(any(CreateCardRequestDto.class), eq(login))).thenReturn(response);

        mockMvc.perform(post("/api/v1/cards/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void testBlockCard() throws Exception {
        mockMvc.perform(put("/api/v1/cards/1/block"))
                .andExpect(status().isOk());

        verify(cardService).block(1L, login);
    }

    @Test
    void testActivateCard() throws Exception {
        mockMvc.perform(put("/api/v1/cards/1/activate"))
                .andExpect(status().isOk());

        verify(cardService).activate(1L, login);
    }

    @Test
    void testDeleteCard() throws Exception {
        mockMvc.perform(delete("/api/v1/cards/1"))
                .andExpect(status().isNoContent());

        verify(cardService).deleteById(1L, login);
    }

    @Test
    void testGetAllCards() throws Exception {
        when(cardService.getAllForAdmin(eq(login), any(), any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1/cards/all"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetUserCards() throws Exception {
        when(cardService.getAllForUser(eq(login), any(), any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1/cards/my"))
                .andExpect(status().isOk());
    }

    @Test
    void testRequestBlock() throws Exception {
        CardBlockRequestDto requestDto = new CardBlockRequestDto();
        requestDto.setCardId(1L);
        requestDto.setReason("Lost");

        CardBlockResponseDto responseDto = new CardBlockResponseDto();
        responseDto.setCardId(1L);
        responseDto.setReason("Lost");

        when(cardService.requestBlock(any(CardBlockRequestDto.class), eq(login))).thenReturn(responseDto);

        mockMvc.perform(post("/api/v1/cards/block-request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cardId").value(1L))
                .andExpect(jsonPath("$.reason").value("Lost"));
    }

    @Test
    void testTransferBetweenOwnCards() throws Exception {
        CardTransferRequestDto request = new CardTransferRequestDto();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(100));

        CardTransferResponseDto responseDto = new CardTransferResponseDto();
        responseDto.setAmount(BigDecimal.valueOf(100));

        when(cardService.transferBetweenOwnCards(any(CardTransferRequestDto.class), eq(login))).thenReturn(responseDto);

        mockMvc.perform(post("/api/v1/cards/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(100));
    }

    @Test
    void testGetCardBalance() throws Exception {
        when(cardService.getBalance(1L, login)).thenReturn(BigDecimal.valueOf(123.45));

        mockMvc.perform(get("/api/v1/cards/1/balance"))
                .andExpect(status().isOk())
                .andExpect(content().string("123.45"));
    }

    @Test
    void testGetTransferById() throws Exception {
        CardTransferResponseDto dto = new CardTransferResponseDto();
        dto.setAmount(BigDecimal.valueOf(50));

        when(cardService.getTransferByIdForCurrentUser(1L, login)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/cards/transfer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(50));
    }

    @Test
    void testGetById() throws Exception {
        CardResponseDto dto = new CardResponseDto();
        dto.setId(1L);
        dto.setNumber("**** **** **** 5678");

        when(cardService.getById(1L, login)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/cards/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.number").value("**** **** **** 5678"));
    }
}

