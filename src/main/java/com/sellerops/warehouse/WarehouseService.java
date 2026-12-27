package com.sellerops.warehouse;

import com.sellerops.common.BusinessException;
import com.sellerops.common.NotFoundException;
import com.sellerops.stock.StockService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class WarehouseService {

    @PersistenceContext
    private EntityManager em;

    private final StockService stock;

    public WarehouseService(StockService stock) {
        this.stock = stock;
    }

    /** For filters and drop-down lists. A seller has only a few warehouses. */
    @Transactional(readOnly = true)
    public List<Warehouse> all() {
        return em.createQuery("select w from Warehouse w order by w.code", Warehouse.class).getResultList();
    }

    @Transactional(readOnly = true)
    public List<Warehouse> active() {
        return em.createQuery("select w from Warehouse w where w.active = true order by w.code", Warehouse.class)
                .getResultList();
    }

    @Transactional(readOnly = true)
    public WarehouseForm form(Long id) {
        Warehouse warehouse = NotFoundException.require(em.find(Warehouse.class, id), "Warehouse");
        WarehouseForm form = new WarehouseForm();
        form.setId(warehouse.getId());
        form.setCode(warehouse.getCode());
        form.setName(warehouse.getName());
        form.setActive(warehouse.isActive());
        return form;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Long create(WarehouseForm form) {
        String code = form.getCode().toUpperCase();
        checkCodeIsFree(code, null);
        Warehouse warehouse = new Warehouse(code, form.getName());
        em.persist(warehouse);
        stock.createLevelsForWarehouse(warehouse.getId());
        return warehouse.getId();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void update(Long id, WarehouseForm form) {
        Warehouse warehouse = NotFoundException.require(em.find(Warehouse.class, id), "Warehouse");
        String code = form.getCode().toUpperCase();
        checkCodeIsFree(code, id);
        warehouse.changeDetails(code, form.getName(), form.isActive());
    }

    private void checkCodeIsFree(String code, Long ownId) {
        boolean taken = em.createQuery("select w.id from Warehouse w where w.code = :code", Long.class)
                .setParameter("code", code)
                .getResultStream()
                .anyMatch(id -> !id.equals(ownId));
        if (taken) {
            throw new BusinessException("Another warehouse already uses the code " + code + ".");
        }
    }
}
