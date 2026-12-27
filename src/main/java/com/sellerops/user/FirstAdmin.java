package com.sellerops.user;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Creates the first administrator from APP_ADMIN_EMAIL and APP_ADMIN_PASSWORD when there are no users. */
@Component
public class FirstAdmin {

    @PersistenceContext
    private EntityManager em;

    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public FirstAdmin(PasswordEncoder passwordEncoder,
                      @Value("${app.admin.email}") String email,
                      @Value("${app.admin.password}") String password) {
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
    }

    @EventListener(ContextRefreshedEvent.class)
    @Order(2)
    @Transactional
    public void createIfNeeded() {
        if (email.isBlank() || password.isBlank()) {
            return;
        }
        long users = em.createQuery("select count(u) from AppUser u", Long.class).getSingleResult();
        if (users == 0) {
            em.persist(new AppUser(email.trim().toLowerCase(), passwordEncoder.encode(password),
                    "Administrator", Role.ADMIN));
        }
    }
}
