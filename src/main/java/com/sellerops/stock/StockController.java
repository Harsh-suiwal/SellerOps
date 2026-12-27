package com.sellerops.stock;

import com.sellerops.common.BusinessException;
import com.sellerops.warehouse.WarehouseService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/stock")
public class StockController {

    private final StockService stock;
    private final WarehouseService warehouses;

    public StockController(StockService stock, WarehouseService warehouses) {
        this.stock = stock;
        this.warehouses = warehouses;
    }

    @GetMapping
    String list(@RequestParam(defaultValue = "") String q, @RequestParam(required = false) Long warehouseId,
                @RequestParam(defaultValue = "") String state, @RequestParam(defaultValue = "1") int page,
                Model model) {
        model.addAttribute("q", q);
        model.addAttribute("warehouseId", warehouseId);
        model.addAttribute("state", state);
        model.addAttribute("warehouses", warehouses.all());
        model.addAttribute("page", stock.search(q.trim(), warehouseId, state, page));
        return "stock/list";
    }

    /** Expired stock waits here until a person confirms the write-off. */
    @GetMapping("/expired")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    String expired(@RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("page", stock.search("", null, "expired", page));
        return "stock/expired";
    }

    @GetMapping("/movements")
    String movements(@RequestParam(required = false) MovementType type, @RequestParam(defaultValue = "") String q,
                     @RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("type", type);
        model.addAttribute("q", q);
        model.addAttribute("types", MovementType.values());
        model.addAttribute("page", stock.movements(type, q.trim(), page));
        return "stock/movements";
    }

    @GetMapping("/adjust")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    String adjustForm(@RequestParam(required = false) Long batchId,
                      @RequestParam(defaultValue = "ADJUSTMENT") MovementType type, Model model,
                      RedirectAttributes flash) {
        if (batchId == null) {
            flash.addFlashAttribute("info", "Choose the batch to correct, then press Adjust.");
            return "redirect:/stock";
        }
        BatchRow batch = stock.batch(batchId);
        AdjustForm form = new AdjustForm();
        form.setBatchId(batchId);
        form.setType(type);
        if (type == MovementType.WRITE_OFF) {
            form.setQuantity(batch.available());
            form.setReason(batch.daysLeft() <= 0 ? "Expired" : "");
        }
        model.addAttribute("form", form);
        model.addAttribute("batch", batch);
        return "stock/adjust";
    }

    @PostMapping("/adjust")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    String adjust(@Valid @ModelAttribute("form") AdjustForm form, BindingResult result, Model model,
                  RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                stock.adjust(form);
                flash.addFlashAttribute("success", "The stock was updated.");
                return "redirect:/products/" + stock.batch(form.getBatchId()).productId();
            } catch (BusinessException e) {
                result.reject("rule", e.getMessage());
            }
        }
        model.addAttribute("batch", stock.batch(form.getBatchId()));
        return "stock/adjust";
    }
}
