package com.sellerops.settlement;

import com.sellerops.common.BusinessException;
import com.sellerops.order.Channel;
import java.io.IOException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/settlements")
@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
public class SettlementController {

    private final SettlementService settlements;

    public SettlementController(SettlementService settlements) {
        this.settlements = settlements;
    }

    @GetMapping
    String list(@RequestParam(defaultValue = "1") int page, Model model) {
        return listPage(page, model);
    }

    @PostMapping
    String importFile(@RequestParam(required = false) Channel channel, @RequestParam MultipartFile file, Model model,
                      RedirectAttributes flash) throws IOException {
        try {
            if (channel == null) {
                throw new BusinessException("Choose the channel this file comes from.");
            }
            Long id = settlements.importFile(channel, file.getOriginalFilename(), file.getBytes());
            flash.addFlashAttribute("success", "The file was imported. Check the lines that don't match.");
            return "redirect:/settlements/" + id;
        } catch (CsvFormatException e) {
            model.addAttribute("importError", e.getMessage());
            model.addAttribute("rowErrors", e.getErrors());
        } catch (BusinessException e) {
            model.addAttribute("importError", e.getMessage());
        }
        model.addAttribute("channel", channel);
        return listPage(1, model);
    }

    private String listPage(int page, Model model) {
        model.addAttribute("channels", Channel.values());
        model.addAttribute("page", settlements.files(page));
        return "settlements/list";
    }

    @GetMapping("/{id}")
    String detail(@PathVariable Long id, @RequestParam(required = false) MatchStatus status,
                  @RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("summary", settlements.summary(id));
        model.addAttribute("status", status);
        model.addAttribute("page", settlements.lines(id, status, page));
        return "settlements/detail";
    }

    @PostMapping("/{id}/lines/{lineId}/resolve")
    String resolve(@PathVariable Long id, @PathVariable Long lineId, @RequestParam String note,
                   RedirectAttributes flash) {
        try {
            settlements.resolve(id, lineId, note);
            flash.addFlashAttribute("success", "The difference is marked as resolved.");
        } catch (BusinessException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/settlements/" + id;
    }

    @GetMapping("/missing")
    String missing(@RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("page", settlements.missing(page));
        return "settlements/missing";
    }
}
