package com.sellerops.settlement;

import com.sellerops.common.BusinessException;
import com.sellerops.order.Channel;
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
@RequestMapping("/admin/fee-rules")
@PreAuthorize("hasRole('ADMIN')")
public class FeeRuleController {

    private final FeeRuleService rules;

    public FeeRuleController(FeeRuleService rules) {
        this.rules = rules;
    }

    @ModelAttribute("channels")
    Channel[] channels() {
        return Channel.values();
    }

    @GetMapping
    String list(Model model) {
        model.addAttribute("rules", rules.all());
        return "admin/fee-rules";
    }

    @GetMapping("/new")
    String createForm(Model model) {
        model.addAttribute("form", new FeeRuleForm());
        return "admin/fee-rule-form";
    }

    @PostMapping("/new")
    String create(@Valid @ModelAttribute("form") FeeRuleForm form, BindingResult result, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                rules.create(form);
                flash.addFlashAttribute("success", "The fee rule was added.");
                return "redirect:/admin/fee-rules";
            } catch (BusinessException e) {
                result.reject("rule", e.getMessage());
            }
        }
        return "admin/fee-rule-form";
    }

    @GetMapping("/{id}/edit")
    String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", rules.form(id));
        return "admin/fee-rule-form";
    }

    @PostMapping("/{id}/edit")
    String edit(@PathVariable Long id, @Valid @ModelAttribute("form") FeeRuleForm form, BindingResult result,
                RedirectAttributes flash) {
        form.setId(id);
        if (!result.hasErrors()) {
            try {
                rules.update(id, form);
                flash.addFlashAttribute("success", "The fee rule was saved.");
                return "redirect:/admin/fee-rules";
            } catch (BusinessException e) {
                result.reject("rule", e.getMessage());
            }
        }
        return "admin/fee-rule-form";
    }

    @PostMapping("/{id}/delete")
    String delete(@PathVariable Long id, RedirectAttributes flash) {
        rules.delete(id);
        flash.addFlashAttribute("success", "The fee rule was deleted.");
        return "redirect:/admin/fee-rules";
    }
}
