package com.acme.lmp.catalog.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BookResponse {
    private Long id;
    private String isbn;
    private String title;
    private String author;
    private String category;
    private int copiesTotal;
    private int copiesAvailable;
}
