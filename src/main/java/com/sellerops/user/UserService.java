package com.sellerops.user;

import com.sellerops.audit.AuditService;
import com.sellerops.common.BusinessException;
import com.sellerops.common.NotFoundException;
import com.sellerops.common.PageResult;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Objects;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@PreAuthorize("hasRole('ADMIN')")
public class UserService {

    @PersistenceContext
    private EntityManager em;

    private final PasswordEncoder passwordEncoder;
    private final AuditService audit;
    private final CurrentUser currentUser;
    private final SessionRegistry sessions;

    public UserService(PasswordEncoder passwordEncoder, AuditService audit, CurrentUser currentUser,
                       SessionRegistry sessions) {
        this.passwordEncoder = passwordEncoder;
        this.audit = audit;
        this.currentUser = currentUser;
        this.sessions = sessions;
    }

    @Transactional(readOnly = true)
    public PageResult<AppUser> list(int page) {
        return PageResult.of(
                em.createQuery("select u from AppUser u order by u.fullName, u.id", AppUser.class),
                em.createQuery("select count(u) from AppUser u", Long.class),
                page);
    }

    @Transactional(readOnly = true)
    public UserForm form(Long id) {
        AppUser user = NotFoundException.require(em.find(AppUser.class, id), "User");
        UserForm form = new UserForm();
        form.setId(user.getId());
        form.setEmail(user.getEmail());
        form.setFullName(user.getFullName());
        form.setRole(user.getRole());
        form.setActive(user.isActive());
        return form;
    }

    public void create(UserForm form) {
        String email = form.getEmail().trim().toLowerCase();
        checkEmailIsFree(email, null);
        if (form.getPassword() == null || form.getPassword().isBlank()) {
            throw new BusinessException("Enter a password for the new user.");
        }
        AppUser user = new AppUser(email, passwordEncoder.encode(form.getPassword()),
                form.getFullName().trim(), form.getRole());
        em.persist(user);
        audit.record("USER_CREATED", "User", user.getId(), email + " as " + form.getRole());
    }

    public void update(Long id, UserForm form) {
        AppUser user = NotFoundException.require(em.find(AppUser.class, id), "User");
        String email = form.getEmail().trim().toLowerCase();
        checkEmailIsFree(email, id);
        boolean self = Objects.equals(id, currentUser.get().getId());
        if (self && (!form.isActive() || form.getRole() != Role.ADMIN)) {
            throw new BusinessException("You can't deactivate yourself or remove your own administrator role.");
        }
        user.changeDetails(email, form.getFullName().trim(), form.getRole(), form.isActive());
        boolean passwordChanged = form.getPassword() != null && !form.getPassword().isBlank();
        if (passwordChanged) {
            user.changePassword(passwordEncoder.encode(form.getPassword()));
        }
        audit.record("USER_CHANGED", "User", id, email + ", role " + form.getRole()
                + (form.isActive() ? ", active" : ", inactive") + (passwordChanged ? ", new password" : ""));
        if (!self) {
            endSessions(id);
        }
    }

    private void checkEmailIsFree(String email, Long ownId) {
        boolean taken = em.createQuery("select u.id from AppUser u where u.email = :email", Long.class)
                .setParameter("email", email)
                .getResultStream()
                .anyMatch(id -> !id.equals(ownId));
        if (taken) {
            throw new BusinessException("Another user already has the email " + email + ".");
        }
    }

    /** The user must log in again, so a changed role takes effect at once. */
    private void endSessions(Long userId) {
        for (Object principal : sessions.getAllPrincipals()) {
            if (principal instanceof LoginUser user && user.getId().equals(userId)) {
                sessions.getAllSessions(principal, false).forEach(SessionInformation::expireNow);
            }
        }
    }
}
