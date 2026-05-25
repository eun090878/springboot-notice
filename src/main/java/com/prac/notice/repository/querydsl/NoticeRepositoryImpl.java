package com.prac.notice.repository.querydsl;

import com.fasterxml.jackson.databind.util.ArrayBuilders;
import com.prac.notice.dto.notice.SearchCondition;
import com.prac.notice.entity.Notice;
import com.prac.notice.entity.QNotice;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class NoticeRepositoryImpl implements NoticeRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    @Override
    public Page<Notice> searchNotices(SearchCondition condition, Pageable pageable) {

        QNotice notice = QNotice.notice;
        // C:\dev\notice\build\generated\sources\annotationProcessor\java\main 여기에 클래스 생김

        BooleanBuilder builder = new BooleanBuilder();
        String keyword = condition.getKeyword();
        String searchType = condition.getSearchType();
        LocalDate startDate = condition.getStartDate();
        LocalDate endDate = condition.getEndDate();

        if (keyword != null && !keyword.isBlank()) {
            if ("title".equals(searchType)) {
                builder.and(notice.title.contains(keyword));
            }

            if ("content".equals(searchType)) {
                builder.and(notice.content.contains(keyword));
            }

            if ("inputId".equals(searchType)) {
                builder.and(notice.inputId.contains(keyword));
            }
        }

        // 작성일 기간검색
        if (startDate != null && endDate != null) {
//            builder.and(
//                    notice.inputDt.between(
//                            startDate.atStartOfDay(),
//                            endDate.plusDays(1).atStartOfDay()
//                    )
//            );
            builder.and(notice.inputDt.goe(startDate.atStartOfDay()));
            builder.and(notice.inputDt.lt(endDate.plusDays(1).atStartOfDay()));
        }

        List<Notice> content = queryFactory
                .selectFrom(notice)
                .where(builder)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(notice.count())
                .from(notice)
                .where(builder)
                .fetchOne();

        return new PageImpl<>(
                content,
                pageable,
                total
        );
    }
}
