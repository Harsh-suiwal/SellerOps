package com.sellerops.audit;

import com.sellerops.common.IndiaTime;
import com.sellerops.common.PageResult;
import com.sellerops.user.CurrentUser;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private static final int MAX_DETAIL = 500;

    @PersistenceContext
    private EntityManager em;

    private final CurrentUser currentUser;
    private final IndiaTime time;

    public AuditService(CurrentUser currentUser, IndiaTime time) {
        this.currentUser = currentUser;
        this.time = time;
    }

    /** MANDATORY: the entry is saved in the same transaction as the change it describes. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(String action, String entityType, Long entityId, String detail) {
        String text = detail.length() > MAX_DETAIL ? detail.substring(0, MAX_DETAIL) : detail;
        em.persist(new AuditLog(currentUser.reference(), action, entityType, entityId, text, time.now()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public PageResult<AuditRow> search(String action, int page) {
        String where = " where (:action is null or a.action = :action)";
        return PageResult.of(
                em.createQuery("select new com.sellerops.audit.AuditRow(a.createdAt, u.fullName, a.action, "
                                + "a.entityType, a.entityId, a.detail) from AuditLog a left join a.actor u"
                                + where + " order by a.id desc", AuditRow.class)
                        .setParameter("action", action),
                em.createQuery("select count(a) from AuditLog a" + where, Long.class)
                        .setParameter("action", action),
                page);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<String> actions() {
        return em.createQuery("select distinct a.action from AuditLog a order by a.action", String.class)
                .getResultList();
    }
}
