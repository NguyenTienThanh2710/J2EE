package fit.hutech.nguyentienthanh.services;

import fit.hutech.nguyentienthanh.entities.Book;
import fit.hutech.nguyentienthanh.repositories.IBookRepository;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = { Exception.class, Throwable.class })
public class BookService {
    private final IBookRepository bookRepository;
    private final fit.hutech.nguyentienthanh.repositories.ICategoryRepository categoryRepository;

    private boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated() &&
               authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ADMIN"));
    }

    public List<Book> getAllBooks(Integer pageNo, Integer pageSize, String sortBy) {
        return bookRepository.findAllBooksUser(pageNo, pageSize, sortBy);
    }

    public long count() {
        return bookRepository.count();
    }

    public Optional<Book> getBookById(Long id) {
        Optional<Book> book = bookRepository.findById(id);
        if (book.isPresent() && book.get().isDeleted() && !isAdmin()) {
            return Optional.empty();
        }
        return book;
    }

    public void addBook(Book book) {
        bookRepository.save(book);
    }

    public Book createBook(fit.hutech.nguyentienthanh.viewmodels.BookPostVm bookPostVm) {
        Book book = Book.builder()
                .title(bookPostVm.title())
                .author(bookPostVm.author())
                .price(bookPostVm.price())
                .quantity(bookPostVm.quantity())
                .category(categoryRepository.findById(bookPostVm.categoryId()).orElse(null))
                .build();
        return bookRepository.save(book);
    }

    public void updateBook(@NotNull Book book) {
        Book existingBook = bookRepository.findById(book.getId())
                .orElseThrow(() -> new IllegalArgumentException("Book not found with id: " + book.getId()));

        existingBook.setTitle(book.getTitle());
        existingBook.setAuthor(book.getAuthor());
        existingBook.setPrice(book.getPrice());
        existingBook.setQuantity(book.getQuantity());
        existingBook.setCategory(book.getCategory());
        existingBook.setImage(book.getImage());
        existingBook.setDeleted(book.isDeleted());

        bookRepository.save(existingBook);
    }

    public void deleteBookById(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new IllegalArgumentException("Book not found with id: " + id);
        }
        bookRepository.deleteById(id);
    }

    public List<Book> searchBooks(String keyword, Integer pageNo, Integer pageSize, String sortBy) {
        if (isAdmin()) {
            return bookRepository.searchBook(keyword);
        }
        return bookRepository.searchBookUser(keyword);
    }

    public List<Book> getBooksByCategory(Long categoryId) {
        if (categoryId == null) return java.util.Collections.emptyList();
        return bookRepository.findByCategory_IdAndIsDeletedFalse(categoryId);
    }
    
    public List<Book> getHiddenBooks() {
        return bookRepository.findByIsDeletedTrue();
    }
}