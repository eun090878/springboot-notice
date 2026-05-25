package com.prac.notice.dto.notice;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SearchCondition {

    private Integer page = 1;

    private Integer size = 10;

    private String sort;

    private String orderBy;

    private LocalDate startDate;

    private LocalDate endDate;

    private String keyword;

    private String searchType;

}
