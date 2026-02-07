package fit.hutech.nguyentienthanh.viewmodels;
import fit.hutech.nguyentienthanh.entities.Book;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record BookPostVm(String title, String author, Double price, Integer quantity, Long categoryId) {
    public static BookPostVm from(@NotNull Book book) {
        return new BookPostVm(book.getTitle(), book.getAuthor(),
    book.getPrice(), book.getQuantity(), book.getCategory().getId());
    }
}
