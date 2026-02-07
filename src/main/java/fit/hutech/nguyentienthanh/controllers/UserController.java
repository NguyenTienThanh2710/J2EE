package fit.hutech.nguyentienthanh.controllers;

import fit.hutech.nguyentienthanh.entities.User;
import fit.hutech.nguyentienthanh.services.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.security.Principal;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/login")
    public String login(HttpServletRequest request) {
        request.getSession(true);
        return "user/login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new User());
        return "user/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") User user,
            @NotNull BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            return "user/register";
        }

        // Check for existing username/email/phone
        boolean hasError = false;
        if (userService.existsByUsername(user.getUsername())) {
            bindingResult.rejectValue("username", "error.user", "Tên đăng nhập đã tồn tại");
            hasError = true;
        }
        if (userService.existsByEmail(user.getEmail())) {
            bindingResult.rejectValue("email", "error.user", "Email đã tồn tại");
            hasError = true;
        }
        if (userService.existsByPhone(user.getPhone())) {
            bindingResult.rejectValue("phone", "error.user", "Số điện thoại đã tồn tại");
            hasError = true;
        }

        if (hasError) {
            return "user/register";
        }

        try {
            userService.registerNewUser(user);
        } catch (Exception e) {
            model.addAttribute("errors", new String[] { "Có lỗi xảy ra: " + e.getMessage() });
            return "user/register";
        }

        return "redirect:/login";
    }

    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/login";
        }
        String identifier = principal.getName();
        User user = userService.findByUsername(identifier).orElse(null);
        if (user == null) {
            user = userService.findByEmail(identifier).orElse(null);
        }

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "user/profile";
    }
}
