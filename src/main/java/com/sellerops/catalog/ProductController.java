package com.sellerops.catalog;

import com.sellerops.common.BusinessException;
import com.sellerops.stock.StockService;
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
@RequestMapping("/products")
public class ProductController {

    private final ProductService products;
    private final StockService stock;

    public ProductController(ProductService products, StockService stock) {
        this.products = products;
        this.stock = stock;
    }

    @GetMapping
    String list(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("q", q);
        model.addAttribute("page", products.search(q.trim(), page));
        return "products/list";
    }

    @GetMapping("/{id}")
    String detail(@PathVariable Long id, Model model) {
        model.addAttribute("product", products.get(id));
        model.addAttribute("batches", stock.batchesOf(id));
        return "products/detail";
    }

    @GetMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    String createForm(Model model) {
        model.addAttribute("form", new ProductForm());
        return "products/form";
    }

    @PostMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    String create(@Valid @ModelAttribute("form") ProductForm form, BindingResult result, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                Long id = products.create(form);
                flash.addFlashAttribute("success", "Product " + form.getName() + " was added.");
                return "redirect:/products/" + id;
            } catch (BusinessException e) {
                result.reject("rule", e.getMessage());
            }
        }
        return "products/form";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", products.form(id));
        return "products/form";
    }

    @PostMapping("/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    String edit(@PathVariable Long id, @Valid @ModelAttribute("form") ProductForm form, BindingResult result,
                RedirectAttributes flash) {
        form.setId(id);
        if (!result.hasErrors()) {
            try {
                products.update(id, form);
                flash.addFlashAttribute("success", "Product " + form.getName() + " was saved.");
                return "redirect:/products/" + id;
            } catch (BusinessException e) {
                result.reject("rule", e.getMessage());
            }
        }
        return "products/form";
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    String delete(@PathVariable Long id, RedirectAttributes flash) {
        products.delete(id);
        flash.addFlashAttribute("success", "The product was deleted.");
        return "redirect:/products";
    }
}
