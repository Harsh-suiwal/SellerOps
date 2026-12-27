package com.sellerops.order;

import com.sellerops.catalog.ProductService;
import com.sellerops.common.BusinessException;
import com.sellerops.warehouse.WarehouseService;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Validator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private static final int ROWS = 3;

    private final OrderService orders;
    private final WarehouseService warehouses;
    private final ProductService products;
    private final Validator validator;

    public OrderController(OrderService orders, WarehouseService warehouses, ProductService products,
                           @Qualifier("mvcValidator") Validator validator) {
        this.orders = orders;
        this.warehouses = warehouses;
        this.products = products;
        this.validator = validator;
    }

    @GetMapping
    String list(@RequestParam(defaultValue = "") String q, @RequestParam(required = false) Channel channel,
                @RequestParam(required = false) OrderStatus status,
                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                @RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("q", q);
        model.addAttribute("channel", channel);
        model.addAttribute("status", status);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("channels", Channel.values());
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("page", orders.search(q.trim(), channel, status, from, to, page));
        return "orders/list";
    }

    @GetMapping("/{id}")
    String detail(@PathVariable Long id, Model model) {
        model.addAttribute("order", orders.view(id));
        return "orders/detail";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    String createForm(Model model) {
        OrderForm form = new OrderForm();
        model.addAttribute("form", form);
        return formPage(model, form);
    }

    @PostMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    String create(@ModelAttribute("form") OrderForm form, BindingResult result, Model model,
                  RedirectAttributes flash) {
        if (!result.hasErrors()) {
            form.removeBlankLines();
            validator.validate(form, result);
        }
        if (!result.hasErrors()) {
            try {
                Long id = orders.place(form);
                flash.addFlashAttribute("success", "The order was placed and its stock is reserved.");
                return "redirect:/orders/" + id;
            } catch (DuplicateOrderException e) {
                model.addAttribute("existingOrderId", e.getExistingOrderId());
            } catch (DataIntegrityViolationException e) {
                // Another request saved the same order a moment ago, and the unique key refused this one.
                Long existing = orders.findId(form.getChannel(), form.getExternalOrderNo()).orElseThrow(() -> e);
                model.addAttribute("existingOrderId", existing);
            } catch (BusinessException e) {
                result.reject("rule", e.getMessage());
            }
        }
        return formPage(model, form);
    }

    private String formPage(Model model, OrderForm form) {
        form.padLines(ROWS);
        model.addAttribute("channels", Channel.values());
        model.addAttribute("warehouses", warehouses.active());
        model.addAttribute("products", products.options());
        return "orders/form";
    }

    @PostMapping("/{id}/pack")
    String pack(@PathVariable Long id, RedirectAttributes flash) {
        orders.pack(id);
        return done(id, flash, "The order is packed.");
    }

    @PostMapping("/{id}/ship")
    String ship(@PathVariable Long id, RedirectAttributes flash) {
        orders.ship(id);
        return done(id, flash, "The order is shipped and its units left the stock.");
    }

    @PostMapping("/{id}/deliver")
    String deliver(@PathVariable Long id, RedirectAttributes flash) {
        orders.deliver(id);
        return done(id, flash, "The order is delivered.");
    }

    @PostMapping("/{id}/cancel")
    String cancel(@PathVariable Long id, RedirectAttributes flash) {
        orders.cancel(id);
        return done(id, flash, "The order was cancelled and its units are available again.");
    }

    private static String done(Long id, RedirectAttributes flash, String message) {
        flash.addFlashAttribute("success", message);
        return "redirect:/orders/" + id;
    }
}
