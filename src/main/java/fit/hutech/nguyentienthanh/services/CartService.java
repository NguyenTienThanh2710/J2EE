package fit.hutech.nguyentienthanh.services;

import fit.hutech.nguyentienthanh.daos.Cart;
import fit.hutech.nguyentienthanh.daos.Item;
import fit.hutech.nguyentienthanh.entities.Invoice;
import fit.hutech.nguyentienthanh.entities.ItemInvoice;
import fit.hutech.nguyentienthanh.repositories.IBookRepository;
import fit.hutech.nguyentienthanh.repositories.IInvoiceRepository;
import fit.hutech.nguyentienthanh.repositories.IItemInvoiceRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = { Exception.class, Throwable.class })
public class CartService {
    private static final String CART_SESSION_KEY = "cart";
    private final IInvoiceRepository invoiceRepository;
    private final IItemInvoiceRepository itemInvoiceRepository;
    private final IBookRepository bookRepository;

    public Cart getCart(@NotNull HttpSession session) {
        return Optional.ofNullable((Cart) session.getAttribute(CART_SESSION_KEY))
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    session.setAttribute(CART_SESSION_KEY, cart);
                    return cart;
                });
    }

    public void updateCart(@NotNull HttpSession session, Cart cart) {
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public void removeCart(@NotNull HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
    }

    public int getSumQuantity(@NotNull HttpSession session) {
        return getCart(session).getItems().stream()
                .mapToInt(Item::getQuantity)
                .sum();
    }

    public double getSumPrice(@NotNull HttpSession session) {
        return getCart(session).getItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
    }

    public void saveCart(@NotNull HttpSession session, fit.hutech.nguyentienthanh.entities.User user) {
        var cart = getCart(session);
        if (cart.getItems().isEmpty()) {
            return;
        }

        var invoice = new Invoice();
        invoice.setInvoiceDate(new Date());
        invoice.setPrice(getSumPrice(session));
        invoice.setUser(user);
        invoiceRepository.save(invoice);

        cart.getItems().forEach(item -> {
            var itemInvoice = new ItemInvoice();
            itemInvoice.setInvoice(invoice);
            itemInvoice.setQuantity(item.getQuantity());
            itemInvoice.setBook(bookRepository.findById(item.getBookId())
                    .orElseThrow(() -> new RuntimeException("Book not found with id: " + item.getBookId())));
            itemInvoiceRepository.save(itemInvoice);
        });

        removeCart(session);
    }
}