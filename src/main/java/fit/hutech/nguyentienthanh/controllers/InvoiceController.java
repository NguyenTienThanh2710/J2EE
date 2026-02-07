package fit.hutech.nguyentienthanh.controllers;

import fit.hutech.nguyentienthanh.enums.InvoiceStatus;
import fit.hutech.nguyentienthanh.services.InvoiceService;
import fit.hutech.nguyentienthanh.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;

@Controller
@RequestMapping("/invoices")
@RequiredArgsConstructor
public class InvoiceController {
    private final InvoiceService invoiceService;
    private final UserService userService;

    @GetMapping
    public String getAllInvoices(Model model) {
        var invoices = invoiceService.getAllInvoices();
        model.addAttribute("invoices", invoices);
        return "invoice/list";
    }

    @GetMapping("/my-invoices")
    public String getMyInvoices(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        var user = userService.findByUsername(principal.getName()).orElseThrow(() -> new IllegalArgumentException("User not found"));
        var invoices = invoiceService.getInvoicesByUserId(user.getId());
        model.addAttribute("invoices", invoices);
        return "invoice/user_list";
    }

    @GetMapping("/{id}")
    public String getInvoiceById(@PathVariable Long id, Model model, Principal principal) {
        var invoice = invoiceService.getInvoiceById(id).orElse(null);
        if (invoice == null) {
            return "redirect:/invoices";
        }
        
        // Check permissions: Admin can view all, User can only view their own
        if (principal != null) {
            var user = userService.findByUsername(principal.getName()).orElse(null);
            if (user != null) {
                boolean isAdmin = user.getRoles().stream().anyMatch(role -> role.getName().equals("ADMIN"));
                if (!isAdmin && !invoice.getUser().getId().equals(user.getId())) {
                    return "error/403"; // Or redirect to a safe page
                }
            }
        }

        model.addAttribute("invoice", invoice);
        model.addAttribute("statuses", InvoiceStatus.values());
        return "invoice/detail";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam InvoiceStatus status, RedirectAttributes redirectAttributes) {
        try {
            invoiceService.updateInvoiceStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật trạng thái thành công!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/invoices/" + id;
    }

    @PostMapping("/cancel/{id}")
    public String cancelInvoice(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }
        
        var invoice = invoiceService.getInvoiceById(id).orElse(null);
        if (invoice == null) {
             return "redirect:/invoices/my-invoices";
        }

        var user = userService.findByUsername(principal.getName()).orElseThrow(() -> new IllegalArgumentException("User not found"));
        boolean isAdmin = user.getRoles().stream().anyMatch(role -> role.getName().equals("ADMIN"));

        if (!isAdmin && !invoice.getUser().getId().equals(user.getId())) {
            return "redirect:/403";
        }

        try {
            invoiceService.cancelInvoice(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy đơn hàng thành công!");
        } catch (IllegalStateException e) {
             redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/invoices/" + id;
    }
}
