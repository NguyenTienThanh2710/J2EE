document.addEventListener('DOMContentLoaded', function() {
    let currentPage = 0;
    let pageSize = 12;
    let sortBy = 'id';
    let keyword = '';

    const bookList = document.getElementById('bookList');
    const pagination = document.getElementById('pagination');
    const loading = document.getElementById('loading');
    const emptyState = document.getElementById('emptyState');
    const searchBtn = document.getElementById('searchBtn');
    const keywordInput = document.getElementById('keyword');
    const sortBySelect = document.getElementById('sortBy');

    function fetchBooks() {
        loading.style.display = 'block';
        bookList.innerHTML = '';
        emptyState.classList.add('d-none');
        pagination.innerHTML = '';

        let url = keyword 
            ? `/api/v1/books/search?keyword=${encodeURIComponent(keyword)}&pageNo=${currentPage}&pageSize=${pageSize}&sortBy=${sortBy}`
            : `/api/v1/books?pageNo=${currentPage}&pageSize=${pageSize}&sortBy=${sortBy}`;

        fetch(url)
            .then(response => response.json())
            .then(data => {
                loading.style.display = 'none';
                if (data.length === 0) {
                    emptyState.classList.remove('d-none');
                    return;
                }
                renderBooks(data);
                renderPagination(data); // Note: Simple pagination since API doesn't return total count currently
            })
            .catch(error => {
                loading.style.display = 'none';
                console.error('Error fetching books:', error);
                bookList.innerHTML = '<div class="alert alert-danger w-100">Đã có lỗi xảy ra khi tải dữ liệu. Vui lòng thử lại sau.</div>';
            });
    }

    function renderBooks(books) {
        books.forEach(book => {
            const card = document.createElement('div');
            card.className = 'col-sm-6 col-lg-4 col-xl-3';
            card.innerHTML = `
                <div class="card book-card">
                    <div class="book-img-container">
                        <span class="category-badge">${book.categoryName}</span>
                        <div class="book-img-placeholder">
                            <i class="bi bi-book"></i>
                        </div>
                    </div>
                    <div class="card-body p-4">
                        <h5 class="card-title fw-bold text-truncate mb-1" title="${book.title}">${book.title}</h5>
                        <p class="small text-muted mb-3"><i class="bi bi-person me-1"></i>${book.author}</p>
                        
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <span class="price-tag">
                                ${new Intl.NumberFormat('vi-VN').format(book.price)} <small class="fs-6">đ</small>
                            </span>
                        </div>
                        
                        <div class="d-grid gap-2">
                            <form action="/books/add-to-cart" method="post">
                                <input type="hidden" name="id" value="${book.id}">
                                <input type="hidden" name="name" value="${book.title}">
                                <input type="hidden" name="price" value="${book.price}">
                                <button type="submit" class="btn btn-primary w-100">
                                    <i class="bi bi-cart-plus me-2"></i>Thêm vào giỏ
                                </button>
                            </form>
                            
                            ${window.isAdmin ? `
                                <div class="d-flex gap-2">
                                    <a href="/books/edit/${book.id}" class="btn btn-outline-info flex-grow-1">
                                        <i class="bi bi-pencil-square"></i>
                                    </a>
                                    <button onclick="deleteBook(${book.id})" class="btn btn-outline-danger flex-grow-1">
                                        <i class="bi bi-trash"></i>
                                    </button>
                                </div>
                            ` : ''}
                        </div>
                    </div>
                </div>
            `;
            bookList.appendChild(card);
        });
    }

    function renderPagination(books) {
        // Since the current API doesn't return totalPages, we do a simple prev/next
        let html = '';
        
        // Prev button
        html += `
            <li class="page-item ${currentPage === 0 ? 'disabled' : ''}">
                <button class="page-link shadow-sm" onclick="changePage(${currentPage - 1})">
                    <i class="bi bi-chevron-left"></i>
                </button>
            </li>
        `;

        // Current page indicator
        html += `
            <li class="page-item active">
                <span class="page-link shadow-sm">${currentPage + 1}</span>
            </li>
        `;

        // Next button (assume there might be more if we got a full page)
        html += `
            <li class="page-item ${books.length < pageSize ? 'disabled' : ''}">
                <button class="page-link shadow-sm" onclick="changePage(${currentPage + 1})">
                    <i class="bi bi-chevron-right"></i>
                </button>
            </li>
        `;

        pagination.innerHTML = html;
    }

    window.changePage = function(page) {
        if (page < 0) return;
        currentPage = page;
        fetchBooks();
        window.scrollTo({ top: 0, behavior: 'smooth' });
    };

    window.deleteBook = function(id) {
        if (confirm('Bạn có chắc muốn xóa cuốn sách này?')) {
            fetch(`/api/v1/books/${id}`, { method: 'DELETE' })
                .then(response => {
                    if (response.ok) {
                        fetchBooks();
                    } else {
                        alert('Xóa thất bại!');
                    }
                });
        }
    };

    window.resetSearch = function() {
        keywordInput.value = '';
        keyword = '';
        currentPage = 0;
        fetchBooks();
    };

    searchBtn.addEventListener('click', () => {
        keyword = keywordInput.value;
        sortBy = sortBySelect.value;
        currentPage = 0;
        fetchBooks();
    });

    keywordInput.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            searchBtn.click();
        }
    });

    sortBySelect.addEventListener('change', () => {
        sortBy = sortBySelect.value;
        currentPage = 0;
        fetchBooks();
    });

    // Initial fetch
    fetchBooks();
});
