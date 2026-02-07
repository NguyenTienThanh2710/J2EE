package fit.hutech.nguyentienthanh.repositories;

import fit.hutech.nguyentienthanh.entities.Book;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@Repository
public interface IBookRepository extends JpaRepository<Book, Long> {
    @Query("""
    SELECT b FROM Book b
    WHERE b.title LIKE %?1%
    OR b.author LIKE %?1%
    OR b.category.name LIKE %?1%
    """)
    List<Book> searchBook(String keyword);

    @Query("""
    SELECT b FROM Book b
    WHERE (b.title LIKE %?1%
    OR b.author LIKE %?1%
    OR b.category.name LIKE %?1%)
    AND b.isDeleted = false
    """)
    List<Book> searchBookUser(String keyword);
    
    List<Book> findByCategory_Id(Long categoryId);
    List<Book> findByCategory_IdAndIsDeletedFalse(Long categoryId);

    org.springframework.data.domain.Page<Book> findByIsDeletedFalse(org.springframework.data.domain.Pageable pageable);

    default List<Book> findAllBooks(Integer pageNo, Integer pageSize, String sortBy) {
        return findAll(PageRequest.of(pageNo, pageSize, Sort.by(sortBy))).getContent();
    }
    
    default List<Book> findAllBooksUser(Integer pageNo, Integer pageSize, String sortBy) {
        return findByIsDeletedFalse(PageRequest.of(pageNo, pageSize, Sort.by(sortBy))).getContent();
    }
    
    List<Book> findByIsDeletedTrue();
}

