package com.sellerops.user;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Tells services who is logged in. */
@Component
public class CurrentUser {

    @PersistenceContext
    private EntityManager em;

    public LoginUser get() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser user) {
            return user;
        }
        throw new IllegalStateException("Nobody is logged in");
    }

    /** A reference for foreign keys. It does not run a query. */
    public AppUser reference() {
        return em.getReference(AppUser.class, get().getId());
    }

    /** Only administrators and finance users may see unit costs and profit. */
    public boolean canSeeCosts() {
        Role role = get().getRole();
        return role == Role.ADMIN || role == Role.FINANCE;
    }
}
