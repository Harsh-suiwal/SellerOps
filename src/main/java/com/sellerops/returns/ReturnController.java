package com.sellerops.returns;

import com.sellerops.common.BusinessException;
import com.sellerops.order.OrderService;
import com.sellerops.order.OrderView;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/returns")
@PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE', 'FINANCE')")
public class ReturnController {

    private final ReturnService returns;
    private final OrderService orders;

    public ReturnController(ReturnService returns, OrderService orders) {
        this.returns = returns;
        this.orders = orders;
    }

    @GetMapping
    String list(@RequestParam(defaultValue = "") String q, @RequestParam(required = false) ReturnStatus status,
                @RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("q", q);
        model.addAttribute("status", status);
        model.addAttribute("statuses", ReturnStatus.values());
        model.addAttribute("page", returns.search(q.trim(), status, page));
        return "returns/list";
    }

    @GetMapping("/{id}")
    String detail(@PathVariable Long id, Model model) {
        ReturnView view = returns.view(id);
        model.addAttribute("ret", view);
        model.addAttribute("form", inspectForm(view));
        return "returns/detail";
    }

    /** A return always starts from a delivered order. */
    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    String createForm(@RequestParam Long orderId, Model model) {
        OrderView order = orders.view(orderId);
        if (!order.hasReturnableUnits()) {
            throw new BusinessException("Only a delivered order with units left to return can have a return.");
        }
        ReturnForm form = new ReturnForm();
        form.setOrderId(orderId);
        order.lines().forEach(line -> line.allocations().forEach(allocation -> {
            ReturnForm.Line row = new ReturnForm.Line();
            row.setAllocationId(allocation.id());
            row.setQuantity(0);
            form.getLines().add(row);
        }));
        model.addAttribute("form", form);
        model.addAttribute("order", order);
        return "returns/form";
    }

    @PostMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    String create(@Valid @ModelAttribute("form") ReturnForm form, BindingResult result, Model model,
                  RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                Long id = returns.create(form);
                flash.addFlashAttribute("success", "Return RET-" + id + " was created.");
                return "redirect:/returns/" + id;
            } catch (BusinessException e) {
                result.reject("rule", e.getMessage());
            }
        }
        model.addAttribute("order", orders.view(form.getOrderId()));
        return "returns/form";
    }

    @PostMapping("/{id}/receive")
    String receive(@PathVariable Long id, RedirectAttributes flash) {
        returns.receive(id);
        flash.addFlashAttribute("success", "The goods are back. Inspect each line now.");
        return "redirect:/returns/" + id;
    }

    @PostMapping("/{id}/reject")
    String reject(@PathVariable Long id, RedirectAttributes flash) {
        returns.reject(id);
        flash.addFlashAttribute("success", "The return was rejected.");
        return "redirect:/returns/" + id;
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    String complete(@PathVariable Long id, @Valid @ModelAttribute("form") InspectForm form, BindingResult result,
                    Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                returns.complete(id, form);
                flash.addFlashAttribute("success", "The return is complete.");
                return "redirect:/returns/" + id;
            } catch (BusinessException e) {
                result.reject("rule", e.getMessage());
            }
        }
        model.addAttribute("ret", returns.view(id));
        return "returns/detail";
    }

    private static InspectForm inspectForm(ReturnView view) {
        InspectForm form = new InspectForm();
        for (ReturnView.Line line : view.lines()) {
            InspectForm.Line row = new InspectForm.Line();
            row.setLineId(line.id());
            row.setDisposition(line.expired() ? Disposition.DAMAGED : Disposition.RESTOCK);
            form.getLines().add(row);
        }
        return form;
    }
}
