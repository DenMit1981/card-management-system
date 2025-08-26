package com.example.bankcards.mapper;

import com.example.bankcards.dto.request.UserRegisterRequestDto;
import com.example.bankcards.dto.response.UserLoginResponseDto;
import com.example.bankcards.dto.response.UserRegisterResponseDto;
import com.example.bankcards.dto.response.UserResponseDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "password", expression = "java(password)")
    User toUser(UserRegisterRequestDto userRegisterRequestDto, String password, Role role);

    UserRegisterResponseDto toUserRegisterResponseDto(User user, String message);

    UserLoginResponseDto toUserLoginResponseDto(User user, String token);

    UserResponseDto toUserResponseDto(User user);

    default List<UserResponseDto> toDtos(List<User> users) {
        return users.stream()
                .map(this::toUserResponseDto)
                .collect(Collectors.toList());
    }
}
