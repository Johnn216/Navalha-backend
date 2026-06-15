package com.navalha.common.api;

import java.util.List;

/** Wire format: { "data": [...], "meta": { page, limit, total, total_pages } }. */
public record PageResponse<T>(List<T> data, Meta meta) {

    public record Meta(int page, int limit, long total, int totalPages) {
    }

    public static <T> PageResponse<T> of(List<T> data, int page, int limit, long total) {
        int totalPages = limit > 0 ? (int) Math.ceil((double) total / limit) : 0;
        return new PageResponse<>(data, new Meta(page, limit, total, totalPages));
    }
}
