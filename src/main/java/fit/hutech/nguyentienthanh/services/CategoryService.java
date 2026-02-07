package fit.hutech.nguyentienthanh.services;

import fit.hutech.nguyentienthanh.entities.Category;
import fit.hutech.nguyentienthanh.repositories.ICategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.SERIALIZABLE, rollbackFor = {Exception.class, Throwable.class})
public class CategoryService {
    
    private final ICategoryRepository categoryRepository;
    private final fit.hutech.nguyentienthanh.repositories.IBookRepository bookRepository;
    
    /**
     * Lấy tất cả categories
     */
    public List<Category> getAllCategories() {
        return categoryRepository.findAllOrderByName();
    }
    
    /**
     * Lấy category theo ID
     */
    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }
    
    /**
     * Lấy category theo tên
     */
    public Optional<Category> getCategoryByName(String name) {
        return categoryRepository.findByName(name);
    }
    
    /**
     * Thêm category mới
     */
    public Category addCategory(Category category) {
        if (categoryRepository.existsByName(category.getName())) {
            throw new IllegalArgumentException("Category with name '" + category.getName() + "' already exists");
        }
        return categoryRepository.save(category);
    }
    
    /**
     * Cập nhật category
     */
    public Category updateCategory(Category category) {
        Category existingCategory = categoryRepository.findById(category.getId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + category.getId()));
        
        // Kiểm tra trùng tên (trừ chính nó)
        Optional<Category> duplicateCategory = categoryRepository.findByName(category.getName());
        if (duplicateCategory.isPresent() && !duplicateCategory.get().getId().equals(category.getId())) {
            throw new IllegalArgumentException("Category with name '" + category.getName() + "' already exists");
        }
        
        existingCategory.setName(category.getName());
        existingCategory.setDescription(category.getDescription());
        
        return categoryRepository.save(existingCategory);
    }
    
    /**
     * Xóa category theo ID
     */
    public void deleteCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + id));
        
        // Hide all books when category is deleted to avoid orphaned books
            if (category.getBooks() != null && !category.getBooks().isEmpty()) {
                List<fit.hutech.nguyentienthanh.entities.Book> books = category.getBooks();
                for (fit.hutech.nguyentienthanh.entities.Book book : books) {
                    book.setDeleted(true);
                    book.setCategory(null);
                }
                bookRepository.saveAll(books);
            }
        
        categoryRepository.deleteById(id);
    }
    
    /**
     * Kiểm tra category có tồn tại không
     */
    public boolean existsById(Long id) {
        return categoryRepository.existsById(id);
    }
    
    /**
     * Kiểm tra category có tồn tại theo tên không
     */
    public boolean existsByName(String name) {
        return categoryRepository.existsByName(name);
    }
}