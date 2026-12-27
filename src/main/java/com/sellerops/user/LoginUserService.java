package com.sellerops.user;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Spring Security calls this class during login. */
@Service
public class LoginUserService implements UserDetailsService {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        return em.createQuery("select u from AppUser u where u.email = :email", AppUser.class)
                .setParameter("email", email.trim().toLowerCase())
                .getResultStream()
                .findFirst()
                .map(LoginUser::new)
                .orElseThrow(() -> new UsernameNotFoundException("No user with this email"));
    }
}
