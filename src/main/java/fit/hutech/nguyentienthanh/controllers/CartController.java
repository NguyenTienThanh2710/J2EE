package fit.hutech.nguyentienthanh.controllers;

import fit.hutech.nguyentienthanh.entities.User;
import fit.hutech.nguyentienthanh.services.CartService;
import fit.hutech.nguyentienthanh.services.UserService;
import java.security.Principal;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;
    private final UserService userService;

    @GetMapping
    public String showCart(HttpSession session, Model model) {
        model.addAttribute("cart", cartService.getCart(session));
        model.addAttribute("totalPrice", cartService.getSumPrice(session));
        return "book/cart";
    }

    @GetMapping("/updateCart/{id}/{quantity}")
    public String updateCart(HttpSession session, @PathVariable long id, @PathVariable int quantity) {
        cartService.getCart(session).updateItems(id, quantity);
        return "redirect:/cart";
    }

    @GetMapping("/removeFromCart/{id}")
    public String removeFromCart(HttpSession session, @PathVariable long id) {
        cartService.getCart(session).removeItems(id);
        return "redirect:/cart";
    }

    @GetMapping("/clearCart")
    public String clearCart(HttpSession session) {
        cartService.removeCart(session);
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        String identifier = principal.getName();
        User user = userService.findByUsername(identifier).orElse(null);
        if (user == null) {
            user = userService.findByEmail(identifier).orElse(null);
        }
        if (user != null) {
            cartService.saveCart(session, user);
        }
        return "redirect:/cart";
    }
}
