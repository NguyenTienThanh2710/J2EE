package fit.hutech.nguyentienthanh.controllers;

import fit.hutech.nguyentienthanh.entities.Book;
import fit.hutech.nguyentienthanh.services.BookService;
import fit.hutech.nguyentienthanh.services.CartService;
import fit.hutech.nguyentienthanh.services.CategoryService;
import fit.hutech.nguyentienthanh.viewmodels.BookGetVm;
import fit.hutech.nguyentienthanh.viewmodels.BookPostVm;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ApiController {
    private final BookService bookService;
    private final CategoryService categoryService;
    private final CartService cartService;

    @GetMapping("/books")
    public ResponseEntity<List<BookGetVm>> getAllBooks(Integer pageNo, Integer pageSize, String sortBy) {
        return ResponseEntity.ok(bookService.getAllBooks(
                pageNo == null ? 0 : pageNo,
                pageSize == null ? 20 : pageSize,
                sortBy == null ? "id" : sortBy)
                .stream()
                .map(BookGetVm::from)
                .toList());
    }

    @GetMapping("/books/id/{id}")
    public ResponseEntity<BookGetVm> getBookById(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookById(id)
                .map(BookGetVm::from)
                .orElse(null));
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteBookById(@PathVariable Long id) {
        bookService.deleteBookById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/books/search")
    public ResponseEntity<List<BookGetVm>> searchBooks(String keyword, Integer pageNo, Integer pageSize,
            String sortBy) {
        return ResponseEntity.ok(bookService.searchBooks(keyword, pageNo, pageSize, sortBy)
                .stream()
                .map(BookGetVm::from)
                .toList());
    }

    @PostMapping("/books")
    public ResponseEntity<BookGetVm> createBook(@RequestBody BookPostVm bookPostVm) {
        Book book = bookService.createBook(bookPostVm);
        return ResponseEntity.ok(BookGetVm.from(book));
    }
}
