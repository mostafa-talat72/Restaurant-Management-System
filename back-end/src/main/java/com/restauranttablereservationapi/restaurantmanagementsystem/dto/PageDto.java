package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Page;

import java.util.List;

// Cache-friendly page shape: same JSON fields the frontend Page model reads
// (content/totalElements/totalPages/number/size/first/last), but a plain DTO
// that Jackson can read back — unlike PageImpl, which has no creator and
// cannot be deserialized from Redis JSON.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PageDto<T> {

    private List<T> content;

    private long totalElements;

    private int totalPages;

    private int number;

    private int size;

    private boolean first;

    private boolean last;

    public static <T> PageDto<T> from(Page<T> page) {
        return new PageDto<>(
                page.getContent(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize(),
                page.isFirst(),
                page.isLast()
        );
    }
}
