package sn.isi.biblio.model;

import java.util.List;

/** Une page de résultats (pagination LIMIT / OFFSET). Les pages commencent à 1. */
public record Page<T>(List<T> items, int page, int pageSize, long totalItems) {

    public int totalPages() {
        return (int) Math.max(1, (totalItems + pageSize - 1) / pageSize);
    }
}
