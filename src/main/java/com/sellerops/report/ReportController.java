package com.sellerops.report;

import com.sellerops.common.IndiaTime;
import com.sellerops.common.PageResult;
import com.sellerops.order.OrderService;
import com.sellerops.stock.StockService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ReportController {

    private static final int LATEST_ORDERS = 6;

    private final ReportService reports;
    private final OrderService orders;
    private final StockService stock;
    private final IndiaTime time;

    public ReportController(ReportService reports, OrderService orders, StockService stock, IndiaTime time) {
        this.reports = reports;
        this.orders = orders;
        this.stock = stock;
        this.time = time;
    }

    @GetMapping("/dashboard")
    String dashboard(Model model) {
        model.addAttribute("today", time.today());
        model.addAttribute("data", reports.dashboard());
        model.addAttribute("latest", orders.search("", null, null, null, null, 1).items().stream()
                .limit(LATEST_ORDERS).toList());
        return "dashboard";
    }

    @GetMapping("/reports/profit")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    String profit(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                  @RequestParam(defaultValue = "1") int page, Model model) {
        LocalDate end = to == null ? time.today() : to;
        LocalDate start = from == null ? end.minusDays(29) : from;
        if (start.isAfter(end)) {
            model.addAttribute("periodError", "The first day was after the last day, so they were swapped.");
            LocalDate first = end;
            end = start;
            start = first;
        }
        model.addAttribute("from", start);
        model.addAttribute("to", end);
        model.addAttribute("summary", reports.profitSummary(start, end));
        PageResult<ProductProfit> products = reports.profitByProduct(start, end, page);
        model.addAttribute("page", products);
        return "reports/profit";
    }

    @GetMapping("/reports/expiry")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
    String expiry(@RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("buckets", reports.expiryBuckets());
        model.addAttribute("page", stock.search("", null, "ending", page));
        return "reports/expiry";
    }

    @GetMapping("/reports/slow-stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'PURCHASING')")
    String slowStock(@RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("page", reports.slowStock(page));
        return "reports/slow-stock";
    }

    @GetMapping("/reports/low-stock")
    @PreAuthorize("hasAnyRole('ADMIN', 'FINANCE', 'PURCHASING')")
    String lowStock(@RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("page", reports.lowStock(page));
        return "reports/low-stock";
    }
}
