package fit.hutech.nguyentienthanh.services;

import fit.hutech.nguyentienthanh.entities.Invoice;
import fit.hutech.nguyentienthanh.enums.InvoiceStatus;
import fit.hutech.nguyentienthanh.repositories.IInvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class InvoiceService {
    private final IInvoiceRepository invoiceRepository;

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    public Optional<Invoice> getInvoiceById(Long id) {
        return invoiceRepository.findById(id);
    }

    public List<Invoice> getInvoicesByUserId(Long userId) {
        return invoiceRepository.findByUserId(userId);
    }

    public void updateInvoiceStatus(Long id, InvoiceStatus status) {
        var invoice = invoiceRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid invoice Id:" + id));
        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new IllegalStateException("Không thể cập nhật trạng thái cho đơn hàng đã hủy.");
        }
        invoice.setStatus(status);
        invoiceRepository.save(invoice);
    }

    public void cancelInvoice(Long id) {
        var invoice = invoiceRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid invoice Id:" + id));
        if (invoice.getStatus() == InvoiceStatus.PENDING || invoice.getStatus() == InvoiceStatus.PROCESSING) {
            invoice.setStatus(InvoiceStatus.CANCELLED);
            invoiceRepository.save(invoice);
        } else {
            throw new IllegalStateException("Không thể hủy đơn hàng đang ở trạng thái: " + invoice.getStatus().getDisplayValue());
        }
    }
}
