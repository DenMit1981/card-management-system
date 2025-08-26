package com.example.bankcards.service;

import com.example.bankcards.dto.request.UserLoginRequestDto;
import com.example.bankcards.dto.request.UserRegisterRequestDto;
import com.example.bankcards.dto.response.UserLoginResponseDto;
import com.example.bankcards.dto.response.UserRegisterResponseDto;
import com.example.bankcards.dto.response.UserResponseDto;
import com.example.bankcards.entity.enums.Role;

import java.util.List;

public interface UserService {

    UserRegisterResponseDto registration(UserRegisterRequestDto userRegisterRequestDto);

    UserLoginResponseDto authentication(UserLoginRequestDto userDto);

    UserResponseDto getById(Long userid);


    List<UserResponseDto> getAllForAdmin(String searchField, String parameter, String sortField, String sortDirection, int pageSize, int pageNumber);

    UserResponseDto changeUserRole(Long userId, Role newRole);

    void deleteById(Long userId);
}
