package com.prac.notice.utils;

import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Data
@Configuration
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "app.pagination")
public class PaginationConfig {

    /* controller > getPagedNotices()에서 사용
       controller > searchNotice()에서는 SearchCondition클래스 사용
     */
    private Integer currentPageNo;
    private Integer recordCountPerPage;
}
