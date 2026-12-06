package com.carbonledger.user;

import com.carbonledger.common.BadRequestException;
import com.carbonledger.common.ResourceNotFoundException;
import com.carbonledger.organization.OrganizationRepository;
import com.carbonledger.security.CurrentUserService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserAccountRepository userRepo;
    private final OrganizationRepository orgRepo;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUser;

    public record UserResponse(UUID id, String fullName, String email, String role, String roleLabel,
                               UUID organizationId, String organizationName, boolean active) {}
    public record CreateUserRequest(@NotBlank String fullName, @Email @NotBlank String email, @NotBlank String password,
                                    @NotNull com.carbonledger.common.Role role, UUID organizationId) {}

    @GetMapping("/organization/{orgId}")
    @Transactional(readOnly = true)
    public List<UserResponse> list(@PathVariable UUID orgId) {
        enforce(orgId);
        return userRepo.findByOrganizationIdOrderByFullNameAsc(orgId).stream().map(this::toDto).toList();
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<UserResponse> listAll() {
        if (!currentUser.isSuperAdmin()) {
            UUID orgId = currentUser.requireOrgId();
            return list(orgId);
        }
        return userRepo.findAll().stream().map(this::toDto).toList();
    }

    @PostMapping
    @Transactional
    public UserResponse create(@jakarta.validation.Valid @RequestBody CreateUserRequest req) {
        if (userRepo.existsByEmailIgnoreCase(req.email())) throw new BadRequestException("Email already in use");
        if (!currentUser.isSuperAdmin()) {
            UUID orgId = currentUser.requireOrgId();
            if (req.organizationId() == null || !req.organizationId().equals(orgId)) {
                throw new BadRequestException("Cannot create users outside your organization");
            }
            if (req.role() == com.carbonledger.common.Role.SUPER_ADMIN) throw new BadRequestException("Cannot create super admin");
        }
        UserAccount u = new UserAccount();
        u.setFullName(req.fullName());
        u.setEmail(req.email().toLowerCase());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setRole(req.role());
        if (req.organizationId() != null) {
            u.setOrganization(orgRepo.findById(req.organizationId()).orElseThrow(() -> new ResourceNotFoundException("Organization not found")));
        }
        userRepo.save(u);
        return toDto(u);
    }

    private void enforce(UUID orgId) {
        UUID cur = currentUser.requireOrgId();
        if (cur != null && !cur.equals(orgId)) throw new BadRequestException("Cross-organization access denied");
    }

    private UserResponse toDto(UserAccount u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole().name(), u.getRole().getLabel(),
                u.getOrganization() != null ? u.getOrganization().getId() : null,
                u.getOrganization() != null ? u.getOrganization().getName() : null,
                u.isActive());
    }
}
