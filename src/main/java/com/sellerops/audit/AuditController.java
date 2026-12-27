package com.sellerops.audit;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@PreAuthorize("hasRole('ADMIN')")
public class AuditController {

    private final AuditService audit;

    public AuditController(AuditService audit) {
        this.audit = audit;
    }

    @GetMapping("/admin/audit")
    String list(@RequestParam(defaultValue = "") String action, @RequestParam(defaultValue = "1") int page,
                Model model) {
        model.addAttribute("action", action);
        model.addAttribute("actions", audit.actions());
        model.addAttribute("page", audit.search(action.isBlank() ? null : action, page));
        return "admin/audit";
    }
}
