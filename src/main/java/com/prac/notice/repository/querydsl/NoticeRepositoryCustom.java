package com.prac.notice.repository.querydsl;

import com.prac.notice.dto.notice.SearchCondition;
import com.prac.notice.entity.Notice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NoticeRepositoryCustom {

    Page<Notice> searchNotices(SearchCondition condition, Pageable pageable
    );
}
