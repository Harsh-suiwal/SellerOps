package com.sellerops.purchasing;

import com.sellerops.catalog.ProductService;
import com.sellerops.common.BusinessException;
import com.sellerops.warehouse.WarehouseService;
import org.springframework.beans.factory.annotation.Qualifier;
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
@RequestMapping("/purchase-orders")
@PreAuthorize("hasAnyRole('ADMIN', 'PURCHASING', 'WAREHOUSE')")
public class PurchaseController {

    private static final int ROWS = 3;

    private final PurchaseService purchases;
    private final SupplierService suppliers;
    private final WarehouseService warehouses;
    private final ProductService products;
    private final Validator validator;

    public PurchaseController(PurchaseService purchases, SupplierService suppliers, WarehouseService warehouses,
                              ProductService products, @Qualifier("mvcValidator") Validator validator) {
        this.purchases = purchases;
        this.suppliers = suppliers;
        this.warehouses = warehouses;
        this.products = products;
        this.validator = validator;
    }

    @GetMapping
    String list(@RequestParam(defaultValue = "") String q, @RequestParam(required = false) PurchaseStatus status,
                @RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("q", q);
        model.addAttribute("status", status);
        model.addAttribute("statuses", PurchaseStatus.values());
        model.addAttribute("page", purchases.search(q.trim(), status, page));
        return "purchasing/list";
    }

    @GetMapping("/{id}")
    String detail(@PathVariable Long id, Model model) {
        model.addAttribute("order", purchases.view(id));
        return "purchasing/detail";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'PURCHASING')")
    String createForm(Model model) {
        PurchaseForm form = new PurchaseForm();
        model.addAttribute("form", form);
        return formPage(model, form);
    }

    @PostMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'PURCHASING')")
    String create(@ModelAttribute("form") PurchaseForm form, BindingResult result, Model model,
                  RedirectAttributes flash) {
        if (isValid(form, result)) {
            try {
                Long id = purchases.create(form);
                flash.addFlashAttribute("success", "Purchase order PO-" + id + " was saved as a draft.");
                return "redirect:/purchase-orders/" + id;
            } catch (BusinessException e) {
                result.reject("rule", e.getMessage());
            }
        }
        return formPage(model, form);
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN', 'PURCHASING')")
    String editForm(@PathVariable Long id, Model model) {
        PurchaseForm form = purchases.form(id);
        model.addAttribute("form", form);
        return formPage(model, form);
    }

    @PostMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN', 'PURCHASING')")
    String edit(@PathVariable Long id, @ModelAttribute("form") PurchaseForm form, BindingResult result, Model model,
                RedirectAttributes flash) {
        form.setId(id);
        if (isValid(form, result)) {
            try {
                purchases.update(id, form);
                flash.addFlashAttribute("success", "The draft was saved.");
                return "redirect:/purchase-orders/" + id;
            } catch (BusinessException e) {
                result.reject("rule", e.getMessage());
            }
        }
        return formPage(model, form);
    }

    @PostMapping("/{id}/approve")
    String approve(@PathVariable Long id, RedirectAttributes flash) {
        purchases.approve(id);
        flash.addFlashAttribute("success", "The order is approved. The warehouse can receive it now.");
        return "redirect:/purchase-orders/" + id;
    }

    @PostMapping("/{id}/cancel")
    String cancel(@PathVariable Long id, RedirectAttributes flash) {
        purchases.cancel(id);
        flash.addFlashAttribute("success", "The order was cancelled.");
        return "redirect:/purchase-orders/" + id;
    }

    @GetMapping("/{id}/receive")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    String receiveForm(@PathVariable Long id, Model model) {
        PurchaseView order = purchases.view(id);
        if (!order.receivable()) {
            throw new BusinessException("Goods can be received only for an approved order that isn't complete.");
        }
        ReceiveForm form = new ReceiveForm();
        for (PurchaseView.Line line : order.lines()) {
            if (line.remaining() > 0) {
                ReceiveForm.Line row = new ReceiveForm.Line();
                row.setLineId(line.id());
                form.getLines().add(row);
            }
        }
        model.addAttribute("form", form);
        model.addAttribute("order", order);
        return "purchasing/receive";
    }

    @PostMapping("/{id}/receive")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    String receive(@PathVariable Long id, @ModelAttribute("form") ReceiveForm form, BindingResult result,
                   Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            form.removeBlankLines();
            validator.validate(form, result);
        }
        if (!result.hasErrors()) {
            try {
                purchases.receive(id, form);
                flash.addFlashAttribute("success", "The goods were added to stock.");
                return "redirect:/purchase-orders/" + id;
            } catch (BusinessException e) {
                result.reject("rule", e.getMessage());
            }
        }
        model.addAttribute("order", purchases.view(id));
        return "purchasing/receive";
    }

    private boolean isValid(PurchaseForm form, BindingResult result) {
        if (!result.hasErrors()) {
            form.removeBlankLines();
            validator.validate(form, result);
        }
        return !result.hasErrors();
    }

    private String formPage(Model model, PurchaseForm form) {
        form.padLines(ROWS);
        model.addAttribute("suppliers", suppliers.active());
        model.addAttribute("warehouses", warehouses.active());
        model.addAttribute("products", products.options());
        return "purchasing/form";
    }
}
