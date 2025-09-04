package org.example.response;

import lombok.*;

import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageDto<T> {
    private List<T> items;
    private long totalElements;
    private int page;
    private int size;
}