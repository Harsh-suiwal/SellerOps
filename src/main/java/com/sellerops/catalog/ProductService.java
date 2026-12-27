package com.sellerops.catalog;

import com.sellerops.audit.AuditService;
import com.sellerops.common.BusinessException;
import com.sellerops.common.NotFoundException;
import com.sellerops.common.PageResult;
import com.sellerops.stock.StockService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductService {

    @PersistenceContext
    private EntityManager em;

    private final StockService stock;
    private final AuditService audit;

    public ProductService(StockService stock, AuditService audit) {
        this.stock = stock;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public PageResult<ProductRow> search(String text, int page) {
        String where = " where p.sku like :text or p.name like :text";
        String like = "%" + text + "%";
        return PageResult.of(
                em.createQuery("select new com.sellerops.catalog.ProductRow(p.id, p.sku, p.name, p.sellingPrice, "
                                + "p.reorderLevel, p.active, "
                                + "(select coalesce(sum(b.onHand), 0) from StockBatch b where b.product = p), "
                                + "(select coalesce(sum(b.reserved), 0) from StockBatch b where b.product = p)) "
                                + "from Product p" + where + " order by p.name, p.id", ProductRow.class)
                        .setParameter("text", like),
                em.createQuery("select count(p) from Product p" + where, Long.class).setParameter("text", like),
                page);
    }

    @Transactional(readOnly = true)
    public Product get(Long id) {
        return NotFoundException.require(em.find(Product.class, id), "Product");
    }

    /** Active products for order forms, with the units that can be sold in each warehouse. */
    @Transactional(readOnly = true)
    public List<ProductOption> options() {
        Map<Long, String> sellable = stock.sellableByProduct();
        return em.createQuery("select p from Product p where p.active = true order by p.name", Product.class)
                .getResultStream()
                .map(p -> new ProductOption(p.getId(), p.getSku(), p.getName(), p.getSellingPrice(),
                        sellable.getOrDefault(p.getId(), "")))
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductForm form(Long id) {
        Product product = get(id);
        ProductForm form = new ProductForm();
        form.setId(product.getId());
        form.setVersion(product.getVersion());
        form.setSku(product.getSku());
        form.setName(product.getName());
        form.setSellingPrice(product.getSellingPrice());
        form.setReorderLevel(product.getReorderLevel());
        form.setActive(product.isActive());
        return form;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Long create(ProductForm form) {
        String sku = form.getSku().toUpperCase();
        checkSkuIsFree(sku, null);
        Product product = new Product(sku, form.getName(), form.getSellingPrice(), form.getReorderLevel());
        em.persist(product);
        stock.createLevelsForProduct(product.getId());
        return product.getId();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void update(Long id, ProductForm form) {
        Product product = get(id);
        if (form.getVersion() == null || form.getVersion() != product.getVersion()) {
            throw new BusinessException("Someone else changed this product. Open it again and repeat your change.");
        }
        String sku = form.getSku().toUpperCase();
        checkSkuIsFree(sku, id);
        if (product.getSellingPrice().compareTo(form.getSellingPrice()) != 0) {
            audit.record("PRICE_CHANGED", "Product", id,
                    sku + ": " + product.getSellingPrice() + " to " + form.getSellingPrice());
        }
        product.changeDetails(sku, form.getName(), form.getSellingPrice(), form.getReorderLevel(), form.isActive());
    }

    /** Only a product that was never bought, stocked or sold can be deleted. */
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        Product product = get(id);
        long uses = em.createQuery("select (select count(l) from PurchaseOrderLine l where l.product.id = :id) "
                        + "+ (select count(b) from StockBatch b where b.product.id = :id) "
                        + "+ (select count(s) from SalesOrderLine s where s.product.id = :id)", Long.class)
                .setParameter("id", id)
                .getSingleResult();
        if (uses > 0) {
            throw new BusinessException("This product has history, so it can't be deleted. Make it inactive instead.");
        }
        stock.deleteLevelsForProduct(id);
        em.remove(product);
        audit.record("PRODUCT_DELETED", "Product", id, product.getSku() + " " + product.getName());
    }

    private void checkSkuIsFree(String sku, Long ownId) {
        boolean taken = em.createQuery("select p.id from Product p where p.sku = :sku", Long.class)
                .setParameter("sku", sku)
                .getResultStream()
                .anyMatch(id -> !id.equals(ownId));
        if (taken) {
            throw new BusinessException("Another product already uses the SKU " + sku + ".");
        }
    }
}
