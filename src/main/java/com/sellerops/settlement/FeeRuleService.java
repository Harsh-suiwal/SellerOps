package com.sellerops.settlement;

import com.sellerops.audit.AuditService;
import com.sellerops.common.BusinessException;
import com.sellerops.common.NotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@PreAuthorize("hasRole('ADMIN')")
public class FeeRuleService {

    private static final LocalDate OPEN_END = LocalDate.of(9999, 12, 31);

    @PersistenceContext
    private EntityManager em;

    private final AuditService audit;

    public FeeRuleService(AuditService audit) {
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<FeeRule> all() {
        return em.createQuery("select r from FeeRule r order by r.channel, r.validFrom desc", FeeRule.class)
                .getResultList();
    }

    @Transactional(readOnly = true)
    public FeeRuleForm form(Long id) {
        FeeRule rule = NotFoundException.require(em.find(FeeRule.class, id), "Fee rule");
        FeeRuleForm form = new FeeRuleForm();
        form.setId(rule.getId());
        form.setChannel(rule.getChannel());
        form.setCommissionPercent(rule.getCommissionPercent());
        form.setFixedFee(rule.getFixedFee());
        form.setValidFrom(rule.getValidFrom());
        form.setValidTo(rule.getValidTo());
        return form;
    }

    public void create(FeeRuleForm form) {
        checkDates(form, null);
        FeeRule rule = new FeeRule(form.getChannel(), form.getCommissionPercent(), form.getFixedFee(),
                form.getValidFrom(), form.getValidTo());
        em.persist(rule);
        audit.record("FEE_RULE_ADDED", "FeeRule", rule.getId(), describe(rule));
    }

    public void update(Long id, FeeRuleForm form) {
        FeeRule rule = NotFoundException.require(em.find(FeeRule.class, id), "Fee rule");
        checkDates(form, id);
        String before = describe(rule);
        rule.change(form.getChannel(), form.getCommissionPercent(), form.getFixedFee(), form.getValidFrom(),
                form.getValidTo());
        audit.record("FEE_RULE_CHANGED", "FeeRule", id, before + " to " + describe(rule));
    }

    public void delete(Long id) {
        FeeRule rule = NotFoundException.require(em.find(FeeRule.class, id), "Fee rule");
        em.remove(rule);
        audit.record("FEE_RULE_DELETED", "FeeRule", id, describe(rule));
    }

    /** Two rules of one channel must not cover the same day. */
    private void checkDates(FeeRuleForm form, Long ownId) {
        if (form.getValidTo() != null && form.getValidTo().isBefore(form.getValidFrom())) {
            throw new BusinessException("The last day can't be before the first day.");
        }
        long overlaps = em.createQuery("select count(r) from FeeRule r where r.channel = :channel "
                        + "and r.id <> :ownId and r.validFrom <= :to and (r.validTo is null or r.validTo >= :from)",
                        Long.class)
                .setParameter("channel", form.getChannel())
                .setParameter("ownId", ownId == null ? 0L : ownId)
                .setParameter("from", form.getValidFrom())
                .setParameter("to", form.getValidTo() == null ? OPEN_END : form.getValidTo())
                .getSingleResult();
        if (overlaps > 0) {
            throw new BusinessException("Another rule of this channel already covers some of these days. "
                    + "Set an end date on it first.");
        }
    }

    private static String describe(FeeRule rule) {
        return rule.getChannel() + " " + rule.getCommissionPercent() + "% + " + rule.getFixedFee() + " from "
                + rule.getValidFrom() + (rule.getValidTo() == null ? "" : " to " + rule.getValidTo());
    }
}
