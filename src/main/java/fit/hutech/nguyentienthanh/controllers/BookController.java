package fit.hutech.nguyentienthanh.controllers;

import fit.hutech.nguyentienthanh.entities.Book;
import fit.hutech.nguyentienthanh.services.BookService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.util.UUID;


import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import fit.hutech.nguyentienthanh.services.CategoryService;
import fit.hutech.nguyentienthanh.services.CartService;
import fit.hutech.nguyentienthanh.daos.Item;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {
    private final BookService bookService;
    private final CategoryService categoryService;
    private final CartService cartService;

    @GetMapping
    public String showAllBooks(
            @NotNull Model model,
            @RequestParam(defaultValue = "0") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(required = false) Long categoryId) {

        var books = (categoryId == null) ? bookService.getAllBooks(pageNo, pageSize, sortBy)
                : bookService.getBooksByCategory(categoryId);

        model.addAttribute("books", books);
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("totalPages", (books.size() / pageSize));

        return "book/list";
    }

    @GetMapping("/hidden")
    public String showHiddenBooks(Model model) {
        var books = bookService.getHiddenBooks();
        model.addAttribute("books", books);
        model.addAttribute("title", "Danh sách sách ẩn");
        return "book/hidden-list";
    }

    @GetMapping("/{id}")
    public String getBookDetail(@PathVariable long id, @NotNull Model model) {
        var book = bookService.getBookById(id).orElse(null);
        if (book == null) {
            return "redirect:/books";
        }
        model.addAttribute("book", book);
        Long catId = book.getCategory() != null ? book.getCategory().getId() : null;
        model.addAttribute("relatedBooks", bookService.getBooksByCategory(catId));
        return "book/detail";
    }

    @GetMapping("/list-api")
    public String showAllBooksApi() {
        return "book/list-api";
    }

    @PostMapping("/add-to-cart")
    public String addToCart(HttpSession session,
            @RequestParam long id,
            @RequestParam(defaultValue = "1") int quantity) {
        var book = bookService.getBookById(id).orElse(null);
        if (book != null) {
            var cart = cartService.getCart(session);
            cart.addItems(new Item(id, book.getTitle(), book.getPrice(), quantity, book.getImage()));
            cartService.updateCart(session, cart);
        }
        return "redirect:/books";
    }

    @GetMapping("/add")
    public String addBookForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("title", "Thêm sách mới");
        return "book/add";
    }

    @PostMapping("/add")
    public String addBook(
            @Valid @ModelAttribute("book") Book book,
            @NotNull BindingResult bindingResult,
            Model model,
            @RequestParam("imageFile") MultipartFile imageFile) {
        if (bindingResult.hasErrors()) {
            var errors = bindingResult.getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .toArray(String[]::new);
            model.addAttribute("errors", errors);
            model.addAttribute("categories", categoryService.getAllCategories());
            return "book/add";
        }
        if (!imageFile.isEmpty()) {
            book.setImage(saveImage(imageFile));
        }
        bookService.addBook(book);
        return "redirect:/books";
    }

    @GetMapping("/edit/{id}")
    public String editBookForm(@NotNull Model model, @PathVariable long id) {
        var book = bookService.getBookById(id);
        model.addAttribute("book", book.orElseThrow(() -> new IllegalArgumentException("Book not found")));
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("title", "Chỉnh sửa sách");
        return "book/edit";
    }

    @PostMapping("/edit")
    public String editBook(@Valid @ModelAttribute("book") Book book,
            @NotNull BindingResult bindingResult,
            Model model,
            @RequestParam("imageFile") MultipartFile imageFile) {
        if (bindingResult.hasErrors()) {
            var errors = bindingResult.getAllErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .toArray(String[]::new);
            model.addAttribute("errors", errors);
            model.addAttribute("categories", categoryService.getAllCategories());
            return "book/edit";
        }
        if (!imageFile.isEmpty()) {
            book.setImage(saveImage(imageFile));
        } else {
            var oldBook = bookService.getBookById(book.getId()).orElse(null);
            if (oldBook != null) {
                book.setImage(oldBook.getImage());
            }
        }
        bookService.updateBook(book);
        return "redirect:/books";
    }

    private String saveImage(MultipartFile imageFile) {
        try {
            String fileName = UUID.randomUUID().toString() + "_" + imageFile.getOriginalFilename();
            
            Path srcPath = Paths.get("src/main/resources/static/images/books");
            if (!Files.exists(srcPath)) Files.createDirectories(srcPath);
            Files.copy(imageFile.getInputStream(), srcPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            
            Path targetPath = Paths.get("target/classes/static/images/books");
            if (!Files.exists(targetPath)) Files.createDirectories(targetPath);
            Files.copy(imageFile.getInputStream(), targetPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            
            return fileName;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable long id) {
        bookService.getBookById(id)
                .ifPresentOrElse(
                        book -> bookService.deleteBookById(id),
                        () -> {
                            throw new IllegalArgumentException("Book not found");
                        });
        return "redirect:/books";
    }

    @GetMapping("/search")
    public String searchBooks(@NotNull Model model,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(required = false) Long categoryId) {
        var results = bookService.searchBooks(keyword, pageNo, pageSize, sortBy);
        if (categoryId != null) {
            results = results.stream()
                    .filter(b -> b.getCategory() != null && b.getCategory().getId().equals(categoryId))
                    .toList();
        }
        model.addAttribute("books", results);
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("totalPages", results.size() / pageSize);
        return "book/list";
    }
}