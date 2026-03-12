package co.fm.id.api.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResultPaginationDTO {
    private Meta meta;
    private Object items;

    @Getter
    @Setter
    public static class Meta {
        private int page;
        private int pageSize;
        private int totalPages;
        private long totalItems;
    }
}



