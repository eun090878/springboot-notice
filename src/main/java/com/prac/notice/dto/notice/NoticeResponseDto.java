package com.prac.notice.dto.notice;

import com.prac.notice.dto.noticeFile.NoticeFileResponseDto;
import com.prac.notice.entity.Notice;
import com.prac.notice.entity.NoticeFile;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Builder
@Getter
public class NoticeResponseDto {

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

    private List<NoticeFileResponseDto> files = new ArrayList<>();

    /* Entity - Dto로 변환 */
    public static NoticeResponseDto of(Notice notice) {
        List<NoticeFileResponseDto> fileDtos = notice.getNoticeFiles().stream()
                .sorted(Comparator.comparing(NoticeFile::getSn)) // ORDER BY SN
                .map(NoticeFileResponseDto::of)
                .toList();

        return NoticeResponseDto.builder()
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
                .files(fileDtos)
                .build();
    }
}
