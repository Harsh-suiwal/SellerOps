package com.sellerops.warehouse;

import com.sellerops.common.BusinessException;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/warehouses")
@PreAuthorize("hasRole('ADMIN')")
public class WarehouseController {

    private final WarehouseService warehouses;

    public WarehouseController(WarehouseService warehouses) {
        this.warehouses = warehouses;
    }

    @GetMapping
    String list(Model model) {
        model.addAttribute("warehouses", warehouses.all());
        return "admin/warehouses";
    }

    @GetMapping("/new")
    String createForm(Model model) {
        model.addAttribute("form", new WarehouseForm());
        return "admin/warehouse-form";
    }

    @PostMapping("/new")
    String create(@Valid @ModelAttribute("form") WarehouseForm form, BindingResult result, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                warehouses.create(form);
                flash.addFlashAttribute("success", "Warehouse " + form.getName() + " was added.");
                return "redirect:/admin/warehouses";
            } catch (BusinessException e) {
                result.reject("rule", e.getMessage());
            }
        }
        return "admin/warehouse-form";
    }

    @GetMapping("/{id}/edit")
    String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", warehouses.form(id));
        return "admin/warehouse-form";
    }

    @PostMapping("/{id}/edit")
    String edit(@PathVariable Long id, @Valid @ModelAttribute("form") WarehouseForm form, BindingResult result,
                RedirectAttributes flash) {
        form.setId(id);
        if (!result.hasErrors()) {
            try {
                warehouses.update(id, form);
                flash.addFlashAttribute("success", "Warehouse " + form.getName() + " was saved.");
                return "redirect:/admin/warehouses";
            } catch (BusinessException e) {
                result.reject("rule", e.getMessage());
            }
        }
        return "admin/warehouse-form";
    }
}
