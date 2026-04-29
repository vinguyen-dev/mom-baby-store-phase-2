package iuh.student.www.shared.response;

import lombok.*;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private final boolean success;
    private final String message;
    private final T data;
    private final PageMeta page;
    private final LocalDateTime timestamp;

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder().success(true).data(data)
                .timestamp(LocalDateTime.now()).build();
    }
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder().success(true).message(message)
                .data(data).timestamp(LocalDateTime.now()).build();
    }
    public static <T> ApiResponse<Page<T>> paginated(Page<T> page) {
        return ApiResponse.<Page<T>>builder().success(true).data(page)
                .page(PageMeta.from(page)).timestamp(LocalDateTime.now()).build();
    }

    @Getter @Builder
    public static class PageMeta {
        private final int currentPage, totalPages, pageSize;
        private final long totalElements;
        public static PageMeta from(Page<?> p) {
            return PageMeta.builder().currentPage(p.getNumber()).totalPages(p.getTotalPages())
                    .totalElements(p.getTotalElements()).pageSize(p.getSize()).build();
        }
    }
}