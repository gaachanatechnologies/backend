package com.madda.user.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.madda.user.dto.AuthResponse;
import com.madda.user.dto.LoginRequest;
import com.madda.user.dto.RefreshTokenRequest;
import com.madda.user.dto.RegisterRequest;
import com.madda.user.dto.UpdateUserRequest;
import com.madda.user.dto.UserDto;
import com.madda.user.dto.VerificationRequest;
import com.madda.user.exception.EmailAlreadyExistsException;
import com.madda.user.exception.UserNotFoundException;
import com.madda.user.mapper.UserMapper;
import com.madda.user.model.User;
import com.madda.user.model.VerificationStatus;
import com.madda.user.repository.UserRepository;
import com.madda.user.util.JwtTokenProvider;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private UserMapper userMapper;

    @Override
    public UserDto registerUser(RegisterRequest registerRequest) {
        if (userRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException("Email address already in use.");
        }

        User user = new User();
        user.setEmail(registerRequest.getEmail());
        user.setPasswordHash(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRole(registerRequest.getRole());
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());
        user.setCompanyName(registerRequest.getCompanyName());
        user.setPhoneNumber(registerRequest.getPhoneNumber());
        user.setAddress(registerRequest.getAddress());

        user = userRepository.save(user);

        return userMapper.toDto(user);
    }

    @Override
    public AuthResponse loginUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = tokenProvider.generateToken(authentication);
        String refreshToken = UUID.randomUUID().toString();

        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + loginRequest.getEmail()));
        user.setRefreshToken(refreshToken);
        userRepository.save(user);

        return new AuthResponse(jwt, refreshToken, userMapper.toDto(user));
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest refreshTokenRequest) {
        User user = userRepository.findByRefreshToken(refreshTokenRequest.getRefreshToken())
                .orElseThrow(() -> new UserNotFoundException("User not found with refresh token: " + refreshTokenRequest.getRefreshToken()));

        Authentication authentication = new UsernamePasswordAuthenticationToken(user.getEmail(), null,
                java.util.Collections.singleton(new org.springframework.security.core.authority.SimpleGrantedAuthority(user.getRole().toString())));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = tokenProvider.generateToken(authentication);
        String refreshToken = UUID.randomUUID().toString();
        user.setRefreshToken(refreshToken);
        userRepository.save(user);

        return new AuthResponse(jwt, refreshToken, userMapper.toDto(user));
    }

    @Override
    public UserDto getMyProfile() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        return userMapper.toDto(user);
    }

    @Override
    public UserDto updateUser(UpdateUserRequest updateUserRequest) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        user.setFirstName(updateUserRequest.getFirstName());
        user.setLastName(updateUserRequest.getLastName());
        user.setCompanyName(updateUserRequest.getCompanyName());
        user.setPhoneNumber(updateUserRequest.getPhoneNumber());
        user.setAddress(updateUserRequest.getAddress());

        user = userRepository.save(user);

        return userMapper.toDto(user);
    }

    @Override
    public void requestVerification(VerificationRequest verificationRequest) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        if (user.getVerificationStatus() == VerificationStatus.PENDING || user.getVerificationStatus() == VerificationStatus.VERIFIED) {
            throw new IllegalStateException("Verification already requested or user is already verified.");
        }

        user.setDocuments(verificationRequest.getDocuments());
        user.setVerificationStatus(VerificationStatus.PENDING);
        userRepository.save(user);
    }

    @Override
    public void approveVerification(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        user.setVerificationStatus(VerificationStatus.VERIFIED);
        userRepository.save(user);
    }

    @Override
    public void rejectVerification(String userId, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        user.setVerificationStatus(VerificationStatus.UNVERIFIED);
        userRepository.save(user);
    }
}
