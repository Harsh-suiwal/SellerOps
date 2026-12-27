package com.sellerops.seed;

import com.sellerops.catalog.ProductForm;
import com.sellerops.catalog.ProductService;
import com.sellerops.common.IndiaTime;
import com.sellerops.order.Channel;
import com.sellerops.order.OrderForm;
import com.sellerops.order.OrderService;
import com.sellerops.order.OrderView;
import com.sellerops.purchasing.PurchaseForm;
import com.sellerops.purchasing.PurchaseService;
import com.sellerops.purchasing.PurchaseView;
import com.sellerops.purchasing.ReceiveForm;
import com.sellerops.purchasing.SupplierForm;
import com.sellerops.purchasing.SupplierService;
import com.sellerops.returns.Disposition;
import com.sellerops.returns.InspectForm;
import com.sellerops.returns.ReturnForm;
import com.sellerops.returns.ReturnService;
import com.sellerops.returns.ReturnView;
import com.sellerops.settlement.FeeRuleForm;
import com.sellerops.settlement.FeeRuleService;
import com.sellerops.settlement.SettlementService;
import com.sellerops.user.AppUser;
import com.sellerops.user.LoginUser;
import com.sellerops.user.Role;
import com.sellerops.warehouse.WarehouseForm;
import com.sellerops.warehouse.WarehouseService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Made-up data for a local computer. It runs only with app.seed=true and only in an empty
 * database. Everything is created through the normal services, in one transaction. Afterwards
 * the dates are moved into the past, so that the charts and reports have something to show.
 */
@Component
public class DemoData {

    private static final Logger log = LoggerFactory.getLogger(DemoData.class);
    private static final String PASSWORD = "Demo@1234";

    /** SKU, name, selling price, reorder level, unit cost. */
    private static final String[][] PRODUCTS = {
        {"SNK-001", "Roasted Makhana 100 g", "250.00", "40", "165.00"},
        {"SNK-002", "Peanut Chikki Box", "100.00", "40", "58.00"},
        {"SNK-003", "Multigrain Khakhra", "85.00", "230", "49.50"},
        {"SNK-004", "Baked Ragi Chips", "60.00", "80", "34.00"},
        {"BEV-001", "Cold Brew Coffee 250 ml", "149.00", "50", "92.00"},
        {"BEV-002", "Tender Coconut Water", "55.00", "100", "33.00"},
        {"BEV-003", "Masala Chaas 200 ml", "25.00", "150", "14.00"},
        {"BEV-004", "Kokum Sharbat 500 ml", "180.00", "30", "112.00"},
        {"DRY-001", "Almond Butter 340 g", "425.00", "20", "290.00"},
        {"DRY-002", "Wild Honey 250 g", "299.00", "25", "188.00"},
        {"DRY-003", "Idli Rava 500 g", "70.00", "60", "46.00"},
        {"DRY-004", "Cold Pressed Groundnut Oil 1 L", "360.00", "25", "262.00"},
        {"FRS-001", "Paneer 200 g", "95.00", "60", "68.00"},
        {"FRS-002", "Greek Yoghurt 150 g", "65.00", "80", "41.00"},
        {"FRS-003", "Dosa Batter 1 kg", "110.00", "230", "71.00"},
        {"FRS-004", "Whole Wheat Bread", "50.00", "70", "31.00"},
        {"CAR-001", "Neem Face Wash 100 ml", "210.00", "20", "118.00"},
        {"CAR-002", "Coconut Hair Oil 200 ml", "165.00", "20", "97.00"},
        {"CAR-003", "Bamboo Toothbrush Pack", "120.00", "25", "62.00"},
        {"CAR-004", "Lavender Hand Cream", "240.00", "15", "139.00"},
    };

    @PersistenceContext
    private EntityManager em;

    private final boolean enabled;
    private final TransactionTemplate transaction;
    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;
    private final IndiaTime time;
    private final WarehouseService warehouses;
    private final SupplierService suppliers;
    private final ProductService products;
    private final PurchaseService purchases;
    private final OrderService orders;
    private final ReturnService returns;
    private final FeeRuleService feeRules;
    private final SettlementService settlements;

    /** The same numbers every time. */
    private final Random random = new Random(7);
    private final List<Long> productIds = new ArrayList<>();

    public DemoData(@Value("${app.seed}") boolean enabled, PlatformTransactionManager transactionManager,
                    JdbcTemplate jdbc, PasswordEncoder passwordEncoder, IndiaTime time, WarehouseService warehouses,
                    SupplierService suppliers, ProductService products, PurchaseService purchases, OrderService orders,
                    ReturnService returns, FeeRuleService feeRules, SettlementService settlements) {
        this.enabled = enabled;
        this.transaction = new TransactionTemplate(transactionManager);
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
        this.time = time;
        this.warehouses = warehouses;
        this.suppliers = suppliers;
        this.products = products;
        this.purchases = purchases;
        this.orders = orders;
        this.returns = returns;
        this.feeRules = feeRules;
        this.settlements = settlements;
    }

    @EventListener(ContextRefreshedEvent.class)
    @Order(1)
    public void addToEmptyDatabase() {
        if (!enabled || jdbc.queryForObject("select count(*) from app_user", Long.class) > 0) {
            return;
        }
        log.info("Adding demo data. This takes a few seconds.");
        try {
            transaction.executeWithoutResult(status -> addAll());
            log.info("Demo data is ready.");
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private void addAll() {
        AppUser admin = user("admin@sellerops.test", "Asha Admin", Role.ADMIN);
        user("purchasing@sellerops.test", "Pranav Purchasing", Role.PURCHASING);
        user("warehouse@sellerops.test", "Wasim Warehouse", Role.WAREHOUSE);
        user("finance@sellerops.test", "Farah Finance", Role.FINANCE);
        LoginUser login = new LoginUser(admin);
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(login, null, login.getAuthorities()));

        Long delhi = warehouse("DEL-1", "Delhi Dark Store");
        Long sonipat = warehouse("SNP-1", "Sonipat Hub");
        Long farm = supplier("Green Leaf Foods", "orders@greenleaf.test", "+91 90000 00001");
        Long dairy = supplier("Morning Dairy Co", "sales@morningdairy.test", "+91 90000 00002");
        Long care = supplier("Pure Care Traders", "hello@purecare.test", "+91 90000 00003");
        for (String[] row : PRODUCTS) {
            productIds.add(product(row));
        }
        addFeeRules();
        addPurchases(delhi, sonipat, farm, dairy, care);
        addExpiredStock(delhi, admin.getId());
        addOrders(delhi, sonipat);
        addSettlements();
    }

    // ---------------------------------------------------------------- master data

    private AppUser user(String email, String name, Role role) {
        AppUser user = new AppUser(email, passwordEncoder.encode(PASSWORD), name, role);
        em.persist(user);
        return user;
    }

    private Long warehouse(String code, String name) {
        WarehouseForm form = new WarehouseForm();
        form.setCode(code);
        form.setName(name);
        return warehouses.create(form);
    }

    private Long supplier(String name, String email, String phone) {
        SupplierForm form = new SupplierForm();
        form.setName(name);
        form.setEmail(email);
        form.setPhone(phone);
        suppliers.create(form);
        return suppliers.active().stream().filter(s -> s.getName().equals(name)).findFirst().orElseThrow().getId();
    }

    private Long product(String[] row) {
        ProductForm form = new ProductForm();
        form.setSku(row[0]);
        form.setName(row[1]);
        form.setSellingPrice(new BigDecimal(row[2]));
        form.setReorderLevel(Integer.valueOf(row[3]));
        return products.create(form);
    }

    /** OTHER has no rule on purpose, and the BLINKIT rule doesn't cover the oldest order. */
    private void addFeeRules() {
        feeRule(Channel.BLINKIT, "15.00", "0.00", 38);
        feeRule(Channel.ZEPTO, "12.50", "5.00", 200);
        feeRule(Channel.INSTAMART, "14.00", "3.00", 200);
    }

    private void feeRule(Channel channel, String percent, String fixedFee, int startedDaysAgo) {
        FeeRuleForm form = new FeeRuleForm();
        form.setChannel(channel);
        form.setCommissionPercent(new BigDecimal(percent));
        form.setFixedFee(new BigDecimal(fixedFee));
        form.setValidFrom(time.today().minusDays(startedDaysAgo));
        feeRules.create(form);
    }

    // ---------------------------------------------------------------- purchasing and stock

    private void addPurchases(Long delhi, Long sonipat, Long farm, Long dairy, Long care) {
        LocalDate today = time.today();
        Long first = purchase(farm, delhi, 0, 20, 150);
        purchases.approve(first);
        receive(first, "A", today.plusDays(12), 40);
        receive(first, "B", today.plusDays(95), 110);
        moveBack("purchase_order", "created_at", first, 52);

        Long second = purchase(dairy, sonipat, 0, 16, 90);
        purchases.approve(second);
        receive(second, "C", today.plusDays(26), 30);
        receive(second, "D", today.plusDays(140), 60);
        moveBack("purchase_order", "created_at", second, 50);
        jdbc.update("update goods_receipt set received_at = ?", daysAgo(48));
        jdbc.update("update stock_movement set created_at = ?", daysAgo(48));

        Long partly = purchase(farm, delhi, 4, 8, 60);
        purchases.approve(partly);
        receive(partly, "E", today.plusDays(5), 25);
        moveBack("purchase_order", "created_at", partly, 6);

        Long approved = purchase(care, sonipat, 16, 20, 40);
        purchases.approve(approved);
        moveBack("purchase_order", "created_at", approved, 3);
        purchase(dairy, delhi, 12, 16, 80);
        Long cancelled = purchase(care, delhi, 18, 20, 25);
        purchases.cancel(cancelled);
    }

    private Long purchase(Long supplierId, Long warehouseId, int fromProduct, int toProduct, int quantity) {
        PurchaseForm form = new PurchaseForm();
        form.setSupplierId(supplierId);
        form.setWarehouseId(warehouseId);
        for (int i = fromProduct; i < toProduct; i++) {
            PurchaseForm.Line line = new PurchaseForm.Line();
            line.setProductId(productIds.get(i));
            line.setQuantity(quantity);
            line.setUnitCost(new BigDecimal(PRODUCTS[i][4]));
            form.getLines().add(line);
        }
        return purchases.create(form);
    }

    private void receive(Long orderId, String batchPrefix, LocalDate expiryDate, int quantity) {
        em.flush();
        ReceiveForm form = new ReceiveForm();
        int row = 0;
        for (PurchaseView.Line orderLine : purchases.view(orderId).lines()) {
            ReceiveForm.Line line = new ReceiveForm.Line();
            line.setLineId(orderLine.id());
            line.setBatchNo(batchPrefix + "-" + orderLine.sku());
            line.setExpiryDate(expiryDate.plusDays(row++ % 5));
            line.setQuantity(quantity);
            form.getLines().add(line);
        }
        purchases.receive(orderId, form);
        em.flush();
    }

    /** Goods can't be received after they expire, so these rows are inserted directly with their movement. */
    private void addExpiredStock(Long warehouseId, Long actorId) {
        int[] expiredProducts = {12, 13, 15};
        for (int i = 0; i < expiredProducts.length; i++) {
            Long productId = productIds.get(expiredProducts[i]);
            String batchNo = "OLD-" + PRODUCTS[expiredProducts[i]][0];
            int quantity = 6 + 4 * i;
            jdbc.update("insert into stock_batch (product_id, warehouse_id, batch_no, expiry_date, unit_cost, on_hand, "
                    + "reserved) values (?, ?, ?, ?, ?, ?, 0)", productId, warehouseId, batchNo,
                    time.today().minusDays(i * 2L), new BigDecimal(PRODUCTS[expiredProducts[i]][4]), quantity);
            jdbc.update("insert into stock_movement (batch_id, movement_type, quantity, reference_type, reason, "
                    + "actor_id, created_at) select id, 'RECEIPT', on_hand, 'OPENING', 'Opening stock', ?, ? "
                    + "from stock_batch where batch_no = ?", actorId, daysAgo(40), batchNo);
        }
    }

    // ---------------------------------------------------------------- orders and returns

    private void addOrders(Long delhi, Long sonipat) {
        // These two orders and the first return match docs/samples/settlement-blinkit.csv.
        Long sample = delivered(Channel.BLINKIT, "BLK-1001", delhi, 6, new int[][] {{0, 2}});
        delivered(Channel.BLINKIT, "BLK-1002", delhi, 5, new int[][] {{1, 3}});
        Long firstReturn = startReturn(sample, 2, "Customer ordered by mistake");
        finishReturn(firstReturn, Disposition.RESTOCK, 3);

        // Older than the BLINKIT fee rule, so its payout has no rule to compare with.
        delivered(Channel.BLINKIT, "BLK-1003", delhi, 41, new int[][] {{4, 1}});

        Channel[] channels = {Channel.BLINKIT, Channel.ZEPTO, Channel.INSTAMART};
        String[] prefixes = {"BLK-", "ZEP-", "INS-"};
        int[] nextNumbers = {1004, 2001, 3001};
        for (int day = 33; day >= 1; day--) {
            int count = 2 + random.nextInt(3);
            for (int i = 0; i < count; i++) {
                int c = random.nextInt(channels.length);
                int first = random.nextInt(16);
                int second = (first + 1 + random.nextInt(15)) % 16;
                delivered(channels[c], prefixes[c] + nextNumbers[c]++, random.nextInt(3) == 0 ? sonipat : delhi, day,
                        new int[][] {{first, 1 + random.nextInt(3)}, {second, 1 + random.nextInt(2)}});
            }
        }
        Long other = delivered(Channel.OTHER, "WEB-4001", delhi, 9, new int[][] {{8, 1}, {9, 1}});

        Long damaged = orders.findId(Channel.ZEPTO, "ZEP-2004").orElseThrow();
        finishReturn(startReturn(damaged, 1, "Pack was leaking"), Disposition.DAMAGED, 2);
        returns.reject(startReturn(other, 1, "Seal was already opened"));
        startReturn(orders.findId(Channel.INSTAMART, "INS-3003").orElseThrow(), 1, "Wrong flavour sent");

        // Work that is still open, for the order page and the dashboard.
        for (int i = 0; i < 9; i++) {
            Long id = place(channels[i % 3], prefixes[i % 3] + nextNumbers[i % 3]++, delhi,
                    new int[][] {{i, 1 + i % 3}, {i + 5, 2}});
            if (i >= 4) {
                orders.pack(id);
            }
            if (i >= 7) {
                orders.ship(id);
            }
            em.flush();
            jdbc.update("update sales_order set placed_at = ? where id = ?",
                    Timestamp.from(time.now().minus(Duration.ofHours(10 - i))), id);
        }
        Long cancelled = place(Channel.ZEPTO, "ZEP-" + nextNumbers[1], sonipat, new int[][] {{2, 2}});
        orders.cancel(cancelled);
        em.flush();
        em.clear();
    }

    /** Each item is {position in PRODUCTS, quantity}. */
    private Long place(Channel channel, String orderNo, Long warehouseId, int[][] items) {
        OrderForm form = new OrderForm();
        form.setChannel(channel);
        form.setExternalOrderNo(orderNo);
        form.setWarehouseId(warehouseId);
        for (int[] item : items) {
            OrderForm.Line line = new OrderForm.Line();
            line.setProductId(productIds.get(item[0]));
            line.setQuantity(item[1]);
            form.getLines().add(line);
        }
        Long id = orders.place(form);
        em.flush();
        return id;
    }

    /** Takes an order through every step and then moves its dates into the past. */
    private Long delivered(Channel channel, String orderNo, Long warehouseId, int daysAgo, int[][] items) {
        Long id = place(channel, orderNo, warehouseId, items);
        orders.pack(id);
        orders.ship(id);
        orders.deliver(id);
        em.flush();
        Instant placed = time.now().minus(Duration.ofDays(daysAgo)).minus(Duration.ofHours(4));
        jdbc.update("update sales_order set placed_at = ?, shipped_at = ?, delivered_at = ? where id = ?",
                Timestamp.from(placed), Timestamp.from(placed.plus(Duration.ofHours(1))),
                Timestamp.from(placed.plus(Duration.ofHours(3))), id);
        jdbc.update("update stock_movement set created_at = ? where reference_type = 'SALES_ORDER' "
                + "and reference_id = ?", Timestamp.from(placed.plus(Duration.ofHours(1))), id);
        em.clear();
        return id;
    }

    private Long startReturn(Long orderId, int quantity, String reason) {
        OrderView order = orders.view(orderId);
        ReturnForm form = new ReturnForm();
        form.setOrderId(orderId);
        form.setReason(reason);
        ReturnForm.Line line = new ReturnForm.Line();
        line.setAllocationId(order.lines().getFirst().allocations().getFirst().id());
        line.setQuantity(quantity);
        form.getLines().add(line);
        Long id = returns.create(form);
        em.flush();
        return id;
    }

    private void finishReturn(Long returnId, Disposition result, int daysAgo) {
        returns.receive(returnId);
        ReturnView view = returns.view(returnId);
        InspectForm form = new InspectForm();
        for (ReturnView.Line returned : view.lines()) {
            InspectForm.Line line = new InspectForm.Line();
            line.setLineId(returned.id());
            line.setDisposition(result);
            form.getLines().add(line);
        }
        returns.complete(returnId, form);
        em.flush();
        jdbc.update("update return_request set created_at = ?, completed_at = ? where id = ?",
                daysAgo(daysAgo + 1), daysAgo(daysAgo), returnId);
        jdbc.update("update stock_movement set created_at = ? where reference_type = 'RETURN' and reference_id = ?",
                daysAgo(daysAgo), returnId);
        em.clear();
    }

    // ---------------------------------------------------------------- settlements

    /** The BLINKIT file shows every match result. BLK-1001 and BLK-1002 are left for the sample file. */
    private void addSettlements() {
        StringBuilder blinkit = new StringBuilder("external_order_no,return_no,line_type,gross,fees,net\n");
        blinkit.append(saleRow("BLK-1003", new BigDecimal("149.00"), "15", "0", BigDecimal.ZERO));
        List<Map<String, Object>> sales = grossOf(Channel.BLINKIT, "BLK-1003");
        for (int i = 0; i < sales.size(); i++) {
            BigDecimal shortBy = i % 9 == 4 ? new BigDecimal("12.50") : BigDecimal.ZERO;
            String row = saleRow((String) sales.get(i).get("no"), (BigDecimal) sales.get(i).get("gross"),
                    "15", "0", shortBy);
            blinkit.append(row);
            if (i == 2) {
                blinkit.append(row);
            }
        }
        blinkit.append("BLK-9999,,SALE,220.00,33.00,187.00\n");
        settlements.importFile(Channel.BLINKIT, "blinkit-payout-demo.csv", bytes(blinkit));

        StringBuilder zepto = new StringBuilder("external_order_no,return_no,line_type,gross,fees,net\n");
        // The first three orders are left out, so the missing payouts page has something to show.
        grossOf(Channel.ZEPTO, "").stream().skip(3).forEach(sale -> zepto.append(
                saleRow((String) sale.get("no"), (BigDecimal) sale.get("gross"), "12.5", "5", BigDecimal.ZERO)));
        settlements.importFile(Channel.ZEPTO, "zepto-payout-demo.csv", bytes(zepto));
        em.flush();
        jdbc.update("update settlement_file set created_at = ?", daysAgo(1));
    }

    private List<Map<String, Object>> grossOf(Channel channel, String after) {
        return jdbc.queryForList("select o.external_order_no as no, sum(l.quantity * l.unit_price) as gross "
                + "from sales_order o join sales_order_line l on l.order_id = o.id where o.channel = ? "
                + "and o.status = 'DELIVERED' and o.external_order_no > ? group by o.id, o.external_order_no "
                + "order by o.id", channel.name(), after);
    }

    private static String saleRow(String orderNo, BigDecimal gross, String percent, String fixedFee,
                                  BigDecimal shortBy) {
        BigDecimal fees = gross.multiply(new BigDecimal(percent)).divide(new BigDecimal("100"))
                .add(new BigDecimal(fixedFee)).setScale(2, RoundingMode.HALF_UP);
        return orderNo + ",,SALE," + gross + "," + fees + "," + gross.subtract(fees).subtract(shortBy) + "\n";
    }

    private static byte[] bytes(StringBuilder text) {
        return text.toString().getBytes(StandardCharsets.UTF_8);
    }

    // ---------------------------------------------------------------- dates

    private Timestamp daysAgo(int days) {
        return Timestamp.from(time.now().minus(Duration.ofDays(days)));
    }

    private void moveBack(String table, String column, Long id, int days) {
        em.flush();
        jdbc.update("update " + table + " set " + column + " = ? where id = ?", daysAgo(days), id);
    }
}
