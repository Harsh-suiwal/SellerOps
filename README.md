# SellerOps

Inventory and order management for one quick-commerce seller. It sells the batch that expires
first, never promises the same unit twice, and checks marketplace payouts against what is owed.

Built with Java 21, Spring MVC 7, Spring Security 7, Hibernate 7, JSP, MySQL 8.4 and Tomcat 11.
Spring Boot is not used to run it. All data is made up, and nothing connects to a real marketplace.

## Start it on Windows

You need **JDK 21** and **Docker Desktop** (or your own MySQL 8, see below). Maven and Tomcat are
downloaded for you.

Open CMD in this folder:

```bat
start.cmd
```

In PowerShell, write `.\start.cmd`. When you see `started on port [8081]`, open
<http://localhost:8081>. Press `Ctrl+C` to stop.

### The same commands, compared with npm

| npm | Here (CMD) | What it does |
|---|---|---|
| `npm install` | not needed | Maven downloads libraries during the first build |
| `npm run build` | `mvnw.cmd clean package` | Creates `target\sellerops.war` |
| `npm start` | `start.cmd` | Starts MySQL, builds, and runs Tomcat |
| | `docker compose up -d --wait` | Starts only MySQL |
| | `mvnw.cmd package cargo:run` | Builds and runs Tomcat, when MySQL is already running |
| | `docker compose down` | Stops MySQL and keeps the data |
| | `docker compose down -v` | Stops MySQL and **deletes** the data, for a fresh start |

After you change Java, JSP or CSS, press `Ctrl+C` and run `mvnw.cmd package cargo:run` again.

### Use your own MySQL without Docker

`start.cmd` skips Docker when `DB_URL` is set. In CMD:

```bat
set DB_URL=jdbc:mysql://localhost:3306/sellerops?createDatabaseIfNotExist=true
set DB_USER=root
set DB_PASSWORD=your-password
start.cmd
```

### Demo logins (local only)

The password is `Demo@1234` for all of them. The login page has a button for each one.

| Email | Role | Can do |
|---|---|---|
| admin@sellerops.test | Admin | Everything, plus users, warehouses, fee rules and the audit log |
| purchasing@sellerops.test | Purchasing | Suppliers and purchase orders |
| warehouse@sellerops.test | Warehouse | Receive goods, orders, returns, stock corrections |
| finance@sellerops.test | Finance | Settlements and all reports |

Demo data is added only to an empty database. To start without it, run
`mvnw.cmd package cargo:run -Dapp.seed=false`, and set `APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD`
first to create your administrator.

### If something goes wrong

| Message | Fix |
|---|---|
| `release version 21 not supported` | An older Java is used. Check `java -version` and `echo %JAVA_HOME%` |
| `Communications link failure` | MySQL isn't running, or `DB_URL` is wrong |
| `Port 8081 is in use` | Run `mvnw.cmd package cargo:run -Dapp.port=8090` |
| Port 3307 is in use | Change `3307` in `docker-compose.yml` and set `DB_URL` to match |

## Try the full story

1. Log in as **Purchasing**. Create a purchase order and approve it.
2. Log in as **Warehouse**. Open it, choose *Receive goods*, and enter a batch number and expiry date.
3. Place an order. Its page shows which batches were used. Then pack, ship and deliver it.
4. Create a return from the order, then receive and inspect it.
5. Log in as **Finance**. Import `docs/samples/settlement-blinkit.csv` for the channel Blinkit.
   One line is ₹5.00 short. Resolve it with a note.
6. Open the profit report.

## Where things are

```
src/main/java/com/sellerops
  config/       Spring, security, database and web setup
  common/       Errors, paging, India time
  user/ audit/  Login, users, audit log
  catalog/      Products
  warehouse/    Warehouses
  stock/        Batches and movements. StockService is the only class that changes stock
  purchasing/   Suppliers, purchase orders, receiving
  order/        Placing, packing, shipping, delivering, cancelling
  returns/      Returns and inspection
  settlement/   Fee rules, CSV import, matching
  report/       Dashboard and reports (plain SQL)
  seed/         Demo data
  web/          Home page, error page, JSP functions
src/main/resources/db/migration   Database tables (Flyway)
src/main/webapp/WEB-INF/views     JSP pages
src/main/webapp/WEB-INF/tags      Reusable page parts: layout, inputs, badges, paging
src/main/webapp/static            CSS, JavaScript, icons, font
```

**One request, from browser to database.** `POST /orders/12/ship` passes Spring Security (login, role
and CSRF token), reaches `OrderController.ship`, and calls `OrderService.ship`. The service opens a
transaction, locks the order row, and asks `StockService` to lock the stock and remove the units.
Hibernate writes the changes to MySQL. The controller then redirects to `/orders/12`, and
`orders/detail.jsp` shows the new status.

## Rules worth knowing

- **Available = on hand − reserved.** It is calculated, never stored.
- **Earliest expiry first.** `StockService.reserve` reads the batches in expiry order. A batch can't be
  sold on its expiry date. If one product is short, the whole order is refused.
- **No unit is sold twice.** `StockService.lock` locks one `stock_level` row per product, in ascending
  product id, before it touches a batch.
- **Movements explain on hand.** Every physical change adds a `stock_movement` row. Reserving doesn't.
- **Payouts.** `SettlementService` compares each CSV line with the fee rule on the day the order was
  placed. More than ₹1.00 difference is a wrong amount. One malformed row stops the whole import.
- **Costs and profit** are sent only to Admin and Finance. Purchasing sees the prices on purchase
  orders, because it types them.

## Database

```mermaid
erDiagram
  SUPPLIER ||--o{ PURCHASE_ORDER : receives
  PURCHASE_ORDER ||--|{ PURCHASE_ORDER_LINE : has
  PURCHASE_ORDER ||--o{ GOODS_RECEIPT : "is delivered by"
  GOODS_RECEIPT ||--|{ GOODS_RECEIPT_LINE : has
  GOODS_RECEIPT_LINE }o--|| STOCK_BATCH : fills
  PRODUCT ||--o{ STOCK_BATCH : "is stored in"
  WAREHOUSE ||--o{ STOCK_BATCH : holds
  PRODUCT ||--o{ STOCK_LEVEL : "is locked by"
  STOCK_BATCH ||--o{ STOCK_MOVEMENT : "is changed by"
  SALES_ORDER ||--|{ SALES_ORDER_LINE : has
  SALES_ORDER_LINE ||--|{ STOCK_ALLOCATION : uses
  STOCK_BATCH ||--o{ STOCK_ALLOCATION : supplies
  SALES_ORDER ||--o{ RETURN_REQUEST : has
  RETURN_REQUEST ||--|{ RETURN_LINE : has
  RETURN_LINE }o--|| STOCK_ALLOCATION : reverses
  SETTLEMENT_FILE ||--|{ SETTLEMENT_LINE : has
```

`fee_rule`, `app_user` and `audit_log` stand alone. Settlement lines are linked to orders by channel
and order number.

## Known limits

- There are no automated tests yet.
- A database deadlock shows "please try again" instead of retrying by itself.
- Two administrators who save overlapping fee rules in the same second are not stopped.
- The login page doesn't slow down repeated wrong passwords.

## Put it on GitHub

Create an empty repository on GitHub, then:

```bat
git init
git add .
git commit -m "Add SellerOps"
git branch -M main
git remote add origin https://github.com/YOUR-NAME/sellerops.git
git push -u origin main
```

The font is Figtree (SIL Open Font License, see `src/main/webapp/static/fonts`).
