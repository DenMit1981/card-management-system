package com.example.bankcards.service.impl;

import com.example.bankcards.dto.request.UserLoginRequestDto;
import com.example.bankcards.dto.request.UserRegisterRequestDto;
import com.example.bankcards.dto.response.UserLoginResponseDto;
import com.example.bankcards.dto.response.UserRegisterResponseDto;
import com.example.bankcards.dto.response.UserResponseDto;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.Role;
import com.example.bankcards.exception.PasswordMismatchException;
import com.example.bankcards.exception.UserIsPresentException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.jwt.JwtTokenProvider;
import com.example.bankcards.service.UserService;
import com.example.bankcards.util.PasswordEncryptor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private static final String USER_IS_PRESENT = "User with login %s is already present";
    private static final String USER_NOT_FOUND = "User with %s %s not found";
    private static final String USER_HAS_ANOTHER_PASSWORD = "User with login %s has another password. " +
            "Go to register or enter valid credentials";
    private static final String SUCCESSFUL_REGISTRATION = "User %s has been successfully registered";
    private static final String PASSWORDS_DO_NOT_MATCH = "Passwords don't match";

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncryptor passwordEncryptor;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional
    public UserRegisterResponseDto registration(UserRegisterRequestDto userRegisterRequestDto) {
        validateUserBeforeSave(userRegisterRequestDto);

        String password = passwordEncryptor.encode(userRegisterRequestDto.getPassword());
        User user = userMapper.toUser(userRegisterRequestDto, password, Role.ROLE_USER);

        userRepository.save(user);

        log.info("New user : {}", user);

        return userMapper.toUserRegisterResponseDto(user, String.format(SUCCESSFUL_REGISTRATION, user.getName()));
    }

    @Override
    @Transactional
    public UserLoginResponseDto authentication(UserLoginRequestDto userLoginRequestDto) {
        User user = findByLoginAndPassword(userLoginRequestDto.getLogin(), userLoginRequestDto.getPassword());
        String token = jwtTokenProvider.createToken(user.getEmail(), user.getRole(), String.valueOf(user.getId()));

        return userMapper.toUserLoginResponseDto(user, token);
    }

    @Override
    public UserResponseDto getById(Long userId) {
        return userMapper.toUserResponseDto(findById(userId));
    }

    @Override
    public List<UserResponseDto> getAllForAdmin(String searchField, String parameter, String sortField, String sortDirection, int pageSize, int pageNumber) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize, buildSort(sortField, sortDirection));

        Specification<User> spec = buildUserSpecification(searchField, parameter);

        Page<User> page = (spec == null)
                ? userRepository.findAll(pageable)
                : userRepository.findAll(spec, pageable);

        return page.stream()
                .map(userMapper::toUserResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public UserResponseDto changeUserRole(Long userId, Role newRole) {
        User user = findById(userId);

        user.setRole(newRole);
        userRepository.save(user);

        return userMapper.toUserResponseDto(user);
    }

    @Override
    @Transactional
    public void deleteById(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(String.format(USER_NOT_FOUND, "id", userId));
        }
        userRepository.deleteById(userId);
    }

    private User findById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(String.format(USER_NOT_FOUND, "id", userId)));
    }

    private User findByLoginAndPassword(String login, String password) {
        User user = findByLogin(login);

        if (!passwordEncryptor.matches(password, user.getPassword())) {
            throw new UserNotFoundException(String.format(USER_HAS_ANOTHER_PASSWORD, login));
        }

        return user;
    }

    private User findByLogin(String login) {
        return userRepository.findByEmail(login)
                .orElseThrow(() -> new UserNotFoundException(String.format(USER_NOT_FOUND, "login", login)));
    }

    private Specification<User> buildUserSpecification(String field, String value) {
        if (field == null || field.equalsIgnoreCase("default") || value == null || value.isBlank()) {
            return null;
        }

        return switch (field) {
            case "id" -> (root, query, cb) -> cb.equal(root.get("id"), Long.valueOf(value));
            case "name" -> (root, query, cb) -> cb.like(cb.lower(root.get("name")), value.toLowerCase() + "%");
            case "email" -> (root, query, cb) -> cb.like(cb.lower(root.get("email")), value.toLowerCase() + "%");
            case "role" -> (root, query, cb) -> cb.equal(root.get("role"), Role.valueOf(value.toUpperCase()));
            default -> (root, query, cb) -> cb.disjunction();
        };
    }

    private Sort buildSort(String field, String direction) {
        Sort.Direction dir = direction.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(dir, field);
    }

    private void validateUserBeforeSave(UserRegisterRequestDto userDto) {
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new UserIsPresentException(String.format(USER_IS_PRESENT, userDto.getEmail()));
        }
        if (!userDto.getPassword().equals(userDto.getConfirmPassword())) {
            throw new PasswordMismatchException(PASSWORDS_DO_NOT_MATCH);
        }
    }
}
