package fit.hutech.nguyentienthanh.utils;

import fit.hutech.nguyentienthanh.entities.Role;
import fit.hutech.nguyentienthanh.enums.InvoiceStatus;
import fit.hutech.nguyentienthanh.repositories.IInvoiceRepository;
import fit.hutech.nguyentienthanh.repositories.IRoleRepository;
import fit.hutech.nguyentienthanh.repositories.IBookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final IRoleRepository roleRepository;
    private final IInvoiceRepository invoiceRepository;
    private final IBookRepository bookRepository;

    @Override
    public void run(String... args) throws Exception {
        if (roleRepository.findByName("ADMIN").isEmpty()) {
            Role adminRole = new Role();
            adminRole.setName("ADMIN");
            adminRole.setDescription("Administrator role");
            roleRepository.save(adminRole);
        }

        if (roleRepository.findByName("USER").isEmpty()) {
            Role userRole = new Role();
            userRole.setName("USER");
            userRole.setDescription("User role");
            roleRepository.save(userRole);
        }
        
        // Update null status for existing invoices
        var invoices = invoiceRepository.findAll();
        for (var invoice : invoices) {
            if (invoice.getStatus() == null) {
                invoice.setStatus(InvoiceStatus.PENDING);
                invoiceRepository.save(invoice);
            }
        }

        // Update null quantity for existing books
        var books = bookRepository.findAll();
        for (var book : books) {
            if (book.getQuantity() == null) {
                book.setQuantity(10); // Default quantity
                bookRepository.save(book);
            }
        }
    }
}
