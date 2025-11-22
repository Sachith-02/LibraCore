package com.acme.lmp.catalog;

import com.acme.lmp.catalog.dto.*;
import com.acme.lmp.common.BusinessException;
import com.acme.lmp.nativebridge.IsbnNative;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    @Transactional
    public BookResponse createBook(BookRequest request) {
        String isbn = request.getIsbn().replaceAll("-", "").trim();

        boolean valid;
        if (isbn.length() == 10) {
            valid = IsbnNative.validateIsbn10(isbn);
        } else if (isbn.length() == 13) {
            valid = IsbnNative.validateIsbn13(isbn);
        } else {
            throw new BusinessException("ISBN must be 10 or 13 characters");
        }

        if (!valid) {
            throw new BusinessException("Invalid ISBN checksum");
        }

        bookRepository.findByIsbn(isbn).ifPresent(b -> {
            throw new BusinessException("Book with this ISBN already exists");
        });

        Book book = Book.builder()
                .isbn(isbn)
                .title(request.getTitle())
                .author(request.getAuthor())
                .category(request.getCategory())
                .copiesTotal(request.getCopiesTotal())
                .copiesAvailable(request.getCopiesTotal())
                .build();

        bookRepository.save(book);

        return toResponse(book);
    }

    public Page<BookResponse> search(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("title").ascending());
        String q = (query == null) ? "" : query;
        Page<Book> result = bookRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(q, q, pageable);
        return result.map(this::toResponse);
    }

    private BookResponse toResponse(Book b) {
        return BookResponse.builder()
                .id(b.getId())
                .isbn(b.getIsbn())
                .title(b.getTitle())
                .author(b.getAuthor())
                .category(b.getCategory())
                .copiesTotal(b.getCopiesTotal())
                .copiesAvailable(b.getCopiesAvailable())
                .build();
    }
}
