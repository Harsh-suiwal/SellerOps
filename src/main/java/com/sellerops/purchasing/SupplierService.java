package com.sellerops.purchasing;

import com.sellerops.common.BusinessException;
import com.sellerops.common.NotFoundException;
import com.sellerops.common.PageResult;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@PreAuthorize("hasAnyRole('ADMIN', 'PURCHASING')")
public class SupplierService {

    @PersistenceContext
    private EntityManager em;

    @Transactional(readOnly = true)
    public PageResult<Supplier> search(String text, int page) {
        String where = " where s.name like :text or s.email like :text";
        return PageResult.of(
                em.createQuery("select s from Supplier s" + where + " order by s.name, s.id", Supplier.class)
                        .setParameter("text", "%" + text + "%"),
                em.createQuery("select count(s) from Supplier s" + where, Long.class)
                        .setParameter("text", "%" + text + "%"),
                page);
    }

    @Transactional(readOnly = true)
    public List<Supplier> active() {
        return em.createQuery("select s from Supplier s where s.active = true order by s.name", Supplier.class)
                .getResultList();
    }

    @Transactional(readOnly = true)
    public SupplierForm form(Long id) {
        Supplier supplier = NotFoundException.require(em.find(Supplier.class, id), "Supplier");
        SupplierForm form = new SupplierForm();
        form.setId(supplier.getId());
        form.setName(supplier.getName());
        form.setEmail(supplier.getEmail());
        form.setPhone(supplier.getPhone());
        form.setActive(supplier.isActive());
        return form;
    }

    public void create(SupplierForm form) {
        em.persist(new Supplier(form.getName(), form.getEmail(), form.getPhone()));
    }

    public void update(Long id, SupplierForm form) {
        NotFoundException.require(em.find(Supplier.class, id), "Supplier")
                .changeDetails(form.getName(), form.getEmail(), form.getPhone(), form.isActive());
    }

    public void delete(Long id) {
        Supplier supplier = NotFoundException.require(em.find(Supplier.class, id), "Supplier");
        long orders = em.createQuery("select count(o) from PurchaseOrder o where o.supplier.id = :id", Long.class)
                .setParameter("id", id).getSingleResult();
        if (orders > 0) {
            throw new BusinessException("This supplier has purchase orders, so it can't be deleted. "
                    + "Make it inactive instead.");
        }
        em.remove(supplier);
    }
}
