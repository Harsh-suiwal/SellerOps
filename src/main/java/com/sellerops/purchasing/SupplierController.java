package com.sellerops.purchasing;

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
@RequestMapping("/suppliers")
@PreAuthorize("hasAnyRole('ADMIN', 'PURCHASING')")
public class SupplierController {

    private final SupplierService suppliers;

    public SupplierController(SupplierService suppliers) {
        this.suppliers = suppliers;
    }

    @GetMapping
    String list(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("q", q);
        model.addAttribute("page", suppliers.search(q.trim(), page));
        return "suppliers/list";
    }

    @GetMapping("/new")
    String createForm(Model model) {
        model.addAttribute("form", new SupplierForm());
        return "suppliers/form";
    }

    @PostMapping("/new")
    String create(@Valid @ModelAttribute("form") SupplierForm form, BindingResult result, RedirectAttributes flash) {
        if (result.hasErrors()) {
            return "suppliers/form";
        }
        suppliers.create(form);
        flash.addFlashAttribute("success", "Supplier " + form.getName() + " was added.");
        return "redirect:/suppliers";
    }

    @GetMapping("/{id}/edit")
    String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", suppliers.form(id));
        return "suppliers/form";
    }

    @PostMapping("/{id}/edit")
    String edit(@PathVariable Long id, @Valid @ModelAttribute("form") SupplierForm form, BindingResult result,
                RedirectAttributes flash) {
        form.setId(id);
        if (result.hasErrors()) {
            return "suppliers/form";
        }
        suppliers.update(id, form);
        flash.addFlashAttribute("success", "Supplier " + form.getName() + " was saved.");
        return "redirect:/suppliers";
    }

    @PostMapping("/{id}/delete")
    String delete(@PathVariable Long id, RedirectAttributes flash) {
        suppliers.delete(id);
        flash.addFlashAttribute("success", "The supplier was deleted.");
        return "redirect:/suppliers";
    }
}
