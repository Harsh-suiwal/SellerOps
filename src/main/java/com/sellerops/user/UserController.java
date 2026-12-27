package com.sellerops.user;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @ModelAttribute("roles")
    Role[] roles() {
        return Role.values();
    }

    @GetMapping
    String list(@RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("page", users.list(page));
        return "admin/users";
    }

    @GetMapping("/new")
    String createForm(Model model) {
        model.addAttribute("form", new UserForm());
        return "admin/user-form";
    }

    @PostMapping("/new")
    String create(@Valid @ModelAttribute("form") UserForm form, BindingResult result, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                users.create(form);
                flash.addFlashAttribute("success", "User " + form.getFullName() + " was added.");
                return "redirect:/admin/users";
            } catch (BusinessException e) {
                result.reject("rule", e.getMessage());
            }
        }
        return "admin/user-form";
    }

    @GetMapping("/{id}/edit")
    String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", users.form(id));
        return "admin/user-form";
    }

    @PostMapping("/{id}/edit")
    String edit(@PathVariable Long id, @Valid @ModelAttribute("form") UserForm form, BindingResult result,
                RedirectAttributes flash) {
        form.setId(id);
        if (!result.hasErrors()) {
            try {
                users.update(id, form);
                flash.addFlashAttribute("success", "User " + form.getFullName() + " was saved.");
                return "redirect:/admin/users";
            } catch (BusinessException e) {
                result.reject("rule", e.getMessage());
            }
        }
        return "admin/user-form";
    }
}
