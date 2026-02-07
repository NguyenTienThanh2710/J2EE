package fit.hutech.nguyentienthanh.repositories;

import fit.hutech.nguyentienthanh.entities.ItemInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface IItemInvoiceRepository extends
JpaRepository<ItemInvoice, Long>{
}
