package com.restauranttablereservationapi.restaurantmanagementsystem.helper;

import com.restauranttablereservationapi.restaurantmanagementsystem.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RepoHelper {

    private final MessageResolver messageResolver;

    public Pageable checkPageValidation(Integer page, Integer size){
        if(page<=0){
            throw new BadRequestException(messageResolver.resolve("pagination.page.invalid"));
        }else if(size<=0){
            throw new BadRequestException(messageResolver.resolve("pagination.size.invalid"));
        }

        return PageRequest.of(page - 1, size, Sort.by("id").ascending());
    }
}
