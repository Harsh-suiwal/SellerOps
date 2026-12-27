package com.sellerops.common;

import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.function.Function;

/** One page of a list. Page numbers start at 1. */
public record PageResult<T>(List<T> items, int page, int size, long total) {

    public static final int DEFAULT_SIZE = 20;

    /** Runs the count query and then the query for the requested page. */
    public static <T> PageResult<T> of(TypedQuery<T> list, TypedQuery<Long> count, int page) {
        int safePage = Math.max(1, page);
        long total = count.getSingleResult();
        List<T> items = list.setFirstResult((safePage - 1) * DEFAULT_SIZE)
                .setMaxResults(DEFAULT_SIZE)
                .getResultList();
        return new PageResult<>(items, safePage, DEFAULT_SIZE, total);
    }

    /** Changes the items, for example from entities to view records. */
    public <R> PageResult<R> map(Function<T, R> mapper) {
        return new PageResult<>(items.stream().map(mapper).toList(), page, size, total);
    }

    public int pageCount() {
        return (int) Math.max(1, (total + size - 1) / size);
    }
}
