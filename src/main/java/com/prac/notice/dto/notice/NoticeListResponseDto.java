package com.prac.notice.dto.notice;

import com.prac.notice.entity.Notice;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

import java.time.LocalDateTime;

@Builder
@Getter
@Data
public class NoticeListResponseDto {

    private Long noticeNo;

    private String title;

    private String content;

    private char deleteYn;

    private int commentCount;

    private int viewCount;

    private String inputId;

    private LocalDateTime inputDt;

    private String updtId;

    private LocalDateTime updtDt;

    /* Entity - Dto로 변환 */
    public static NoticeListResponseDto of(Notice notice) {

        return NoticeListResponseDto.builder()
                .noticeNo(notice.getNoticeNo())
                .title(notice.getTitle())
                .content(notice.getContent())
                .deleteYn(notice.getDeleteYn())
                .commentCount(notice.getCommentCount())
                .viewCount(notice.getViewCount())
                .inputId(notice.getInputId())
                .inputDt(notice.getInputDt())
                .updtId(notice.getUpdtId())
                .updtDt(notice.getUpdtDt())
                .build();
    }
}
