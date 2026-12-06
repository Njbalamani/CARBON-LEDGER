package com.carbonledger.security;

import com.carbonledger.common.BadRequestException;
import com.carbonledger.common.Role;
import com.carbonledger.organization.Organization;
import com.carbonledger.organization.OrganizationRepository;
import com.carbonledger.user.UserAccount;
import com.carbonledger.user.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserAccountRepository userRepo;
    private final OrganizationRepository orgRepo;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest req) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        UserAccount user = userRepo.findByEmailIgnoreCase(req.email()).orElseThrow();
        return toResponse(user);
    }

    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest req) {
        if (userRepo.existsByEmailIgnoreCase(req.email())) throw new BadRequestException("Email already in use");
        Organization org = null;
        if (req.role() != Role.SUPER_ADMIN) {
            if (req.organizationId() == null) throw new BadRequestException("organizationId required for non-super-admin users");
            org = orgRepo.findById(req.organizationId()).orElseThrow(() -> new BadRequestException("Organization not found"));
        }
        UserAccount user = new UserAccount();
        user.setFullName(req.fullName());
        user.setEmail(req.email().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(req.role());
        user.setOrganization(org);
        userRepo.save(user);
        return toResponse(user);
    }

    public AuthDtos.MeResponse me(String email) {
        UserAccount u = userRepo.findByEmailIgnoreCase(email).orElseThrow();
        return new AuthDtos.MeResponse(u.getId(), u.getEmail(), u.getFullName(), u.getRole().name(), u.getRole().getLabel(),
                u.getOrganization() != null ? u.getOrganization().getId() : null,
                u.getOrganization() != null ? u.getOrganization().getName() : null);
    }

    private AuthDtos.AuthResponse toResponse(UserAccount user) {
        String token = jwtService.generate(user.getEmail(), Map.of("role", user.getRole().name(),
                "orgId", user.getOrganization() != null ? user.getOrganization().getId().toString() : ""));
        return new AuthDtos.AuthResponse(token, user.getEmail(), user.getFullName(), user.getRole().name(), user.getRole().getLabel(),
                user.getOrganization() != null ? user.getOrganization().getId() : null,
                user.getOrganization() != null ? user.getOrganization().getName() : null);
    }
}
