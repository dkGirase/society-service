package com.digitalsociety.society.security;

import com.digitalsociety.society.enums.Role;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service("authorizationService")
public class AuthorizationService {

    public SocietyUserPrincipal getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof SocietyUserPrincipal) {
            return (SocietyUserPrincipal) auth.getPrincipal();
        }
        throw new org.springframework.security.access.AccessDeniedException("Not authenticated");
    }

    public boolean isSuperAdmin() {
        return getCurrentUser().getRole() == Role.SUPER_ADMIN;
    }

    public boolean isSocietyAdmin() {
        return getCurrentUser().getRole() == Role.SOCIETY_ADMIN;
    }

    public boolean canUpdateSociety(Long societyId) {
        SocietyUserPrincipal user = getCurrentUser();
        if (user.getRole() == Role.SUPER_ADMIN) return true;
        if (user.getRole() == Role.SOCIETY_ADMIN) {
            // Society admin can only update their own society
            return societyId.equals(user.getSocietyId());
        }
        return false;
    }

    public boolean canReadSociety(Long societyId) {
        SocietyUserPrincipal user = getCurrentUser();
        if (user.getRole() == Role.SUPER_ADMIN) return true;
        // All other roles can only read their own society
        return societyId.equals(user.getSocietyId());
    }

    public boolean canDeleteSociety(Long societyId) {
        SocietyUserPrincipal user = getCurrentUser();
        return user.getRole() == Role.SUPER_ADMIN;
    }

    // ── Flat authorization methods ──────────────────────────────────────

    public boolean canCreateFlat(Long societyId) {
        SocietyUserPrincipal user = getCurrentUser();
        if (user.getRole() == Role.SUPER_ADMIN) return true;
        if (user.getRole() == Role.SOCIETY_ADMIN) return societyId.equals(user.getSocietyId());
        return false;
    }

    public boolean canUpdateFlat(Long societyId) {
        SocietyUserPrincipal user = getCurrentUser();
        if (user.getRole() == Role.SUPER_ADMIN) return true;
        if (user.getRole() == Role.SOCIETY_ADMIN) return societyId.equals(user.getSocietyId());
        return false;
    }

    public boolean canDeleteFlat(Long societyId) {
        SocietyUserPrincipal user = getCurrentUser();
        if (user.getRole() == Role.SUPER_ADMIN) return true;
        if (user.getRole() == Role.SOCIETY_ADMIN) return societyId.equals(user.getSocietyId());
        return false;
    }

    public boolean canReadFlats(Long societyId) {
        SocietyUserPrincipal user = getCurrentUser();
        if (user.getRole() == Role.SUPER_ADMIN) return true;
        // SOCIETY_ADMIN, OWNER, TENANT, SECURITY_GUARD — all scoped to their own society
        return societyId.equals(user.getSocietyId());
    }

    // ── Parking authorization methods ────────────────────────────────────

    public boolean canCreateParking(Long societyId) {
        SocietyUserPrincipal user = getCurrentUser();
        if (user.getRole() == Role.SUPER_ADMIN) return true;
        if (user.getRole() == Role.SOCIETY_ADMIN) return societyId.equals(user.getSocietyId());
        return false;  // OWNER, TENANT, SECURITY_GUARD cannot create
    }

    public boolean canUpdateParking(Long societyId) {
        SocietyUserPrincipal user = getCurrentUser();
        if (user.getRole() == Role.SUPER_ADMIN) return true;
        if (user.getRole() == Role.SOCIETY_ADMIN) return societyId.equals(user.getSocietyId());
        return false;
    }

    public boolean canDeleteParking(Long societyId) {
        SocietyUserPrincipal user = getCurrentUser();
        if (user.getRole() == Role.SUPER_ADMIN) return true;
        if (user.getRole() == Role.SOCIETY_ADMIN) return societyId.equals(user.getSocietyId());
        return false;
    }

    public boolean canReadParkingInSociety(Long societyId) {
        SocietyUserPrincipal user = getCurrentUser();
        if (user.getRole() == Role.SUPER_ADMIN) return true;
        // SOCIETY_ADMIN, SECURITY_GUARD, OWNER, TENANT — all scoped to own society
        return societyId.equals(user.getSocietyId());
    }
}