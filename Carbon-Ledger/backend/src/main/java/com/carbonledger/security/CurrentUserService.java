package com.carbonledger.security;

import com.carbonledger.common.Role;
import com.carbonledger.organization.Organization;
import com.carbonledger.user.UserAccount;
import com.carbonledger.user.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CurrentUserService {
    private final UserAccountRepository userRepo;

    public UserAccount requireCurrent() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) throw new IllegalStateException("Unauthenticated");
        return userRepo.findByEmailIgnoreCase(auth.getName()).orElseThrow(() -> new IllegalStateException("User not found"));
    }

    public UUID requireOrgId() {
        UserAccount u = requireCurrent();
        if (u.getRole() == Role.SUPER_ADMIN) return null;
        Organization org = u.getOrganization();
        if (org == null) throw new IllegalStateException("No organization bound to user");
        return org.getId();
    }

    public boolean isSuperAdmin() { return requireCurrent().getRole() == Role.SUPER_ADMIN; }
}
