package com.david.ecommerce.infrastructure.controller;

import com.david.ecommerce.domain.exceptions.InvalidInputException;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PageRequestsTest {

    @Test
    void sizeAboveMaximum_isCappedTo100() {
        assertEquals(100, PageRequests.of(0, 1_000_000, "name", "asc").getPageSize());
    }

    @Test
    void sizeOrPageBelowMinimum_areCorrected() {
        Pageable pageable = PageRequests.of(-3, 0, "name", "asc");

        assertEquals(0, pageable.getPageNumber());
        assertEquals(1, pageable.getPageSize());
    }

    @Test
    void validValues_areKept() {
        Pageable pageable = PageRequests.of(2, 20, "createdAt", "DESC");

        assertEquals(2, pageable.getPageNumber());
        assertEquals(20, pageable.getPageSize());
        assertEquals(Sort.by(Sort.Direction.DESC, "createdAt"), pageable.getSort());
    }

    @Test
    void unknownDirection_defaultsToAsc() {
        assertEquals(Sort.by(Sort.Direction.ASC, "name"), PageRequests.of(0, 20, "name", "xyz").getSort());
    }

    @Test
    void blankSort_error() {
        assertThrows(InvalidInputException.class, () -> PageRequests.of(0, 20, " ", "asc"));
    }
}
