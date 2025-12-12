package com.madda.admin.service;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.madda.admin.dto.AuthResponse;
import com.madda.admin.dto.LoginRequest;
import com.madda.admin.dto.RefreshTokenRequest;
import com.madda.admin.dto.UpdateUserStatusRequest;
import com.madda.admin.dto.UserSummaryDto;
import com.madda.admin.exception.AdminUserNotFoundException;
import com.madda.admin.feign.UserClient;
import com.madda.admin.mapper.AdminUserMapper;
import com.madda.admin.model.AdminUser;
import com.madda.admin.repository.AdminUserRepository;
import com.madda.admin.util.JwtTokenProvider;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private AdminUserRepository adminUserRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private AdminUserMapper adminUserMapper;

    @Autowired
    private UserClient userClient;

    @Override
    public AuthResponse loginAdmin(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = tokenProvider.generateToken(authentication);
        String refreshToken = UUID.randomUUID().toString();

        AdminUser adminUser = adminUserRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new AdminUserNotFoundException("Admin user not found with email: " + loginRequest.getEmail()));
        adminUser.setRefreshToken(refreshToken);
        adminUserRepository.save(adminUser);

        return new AuthResponse(jwt, refreshToken, adminUserMapper.toDto(adminUser));
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest refreshTokenRequest) {
        AdminUser adminUser = adminUserRepository.findByRefreshToken(refreshTokenRequest.getRefreshToken())
                .orElseThrow(() -> new AdminUserNotFoundException("Admin user not found with refresh token: " + refreshTokenRequest.getRefreshToken()));

        Authentication authentication = new UsernamePasswordAuthenticationToken(adminUser.getEmail(), null,
                java.util.Collections.singleton(new org.springframework.security.core.authority.SimpleGrantedAuthority(adminUser.getRole().toString())));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = tokenProvider.generateToken(authentication);
        String refreshToken = UUID.randomUUID().toString();
        adminUser.setRefreshToken(refreshToken);
        adminUserRepository.save(adminUser);

        return new AuthResponse(jwt, refreshToken, adminUserMapper.toDto(adminUser));
    }

    @Override
    public Page<UserSummaryDto> getUsers(String role, String status, String verificationStatus, int page, int size) {
        return userClient.getUsers(role, status, verificationStatus, page, size);
    }

    @Override
    public UserSummaryDto getUserById(String id) {
        return userClient.getUserById(id);
    }

    @Override
    public void approveVerification(String id) {
        userClient.approveVerification(id);
    }

    @Override
    public void rejectVerification(String id, String reason) {
        userClient.rejectVerification(id, reason);
    }

    @Override
    public void updateUserStatus(String id, UpdateUserStatusRequest request) {
        userClient.updateUserStatus(id, request);
    }
}
