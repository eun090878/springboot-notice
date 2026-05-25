package com.prac.notice.dto.noticeFile;

import com.prac.notice.entity.NoticeFile;
import com.prac.notice.entity.TrFileMng;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Builder
@Getter
public class NoticeFileResponseDto {

    private Long noticeNo;

    private Long sn;

    private String fileId;

    private String inputId;

    private LocalDateTime inputDt;

    private String updtId;

    private LocalDateTime updtDt;

    private String fileOrgNm;

    private String fileNm;

    private String fileLocation;

    /* Entity - Dto로 변환 */
    public static NoticeFileResponseDto of(NoticeFile noticeFile) {
        TrFileMng file = noticeFile.getTrFileMng();

        return NoticeFileResponseDto.builder()
                .noticeNo(noticeFile.getNoticeNo())
                .sn(Long.valueOf(noticeFile.getSn()))
                .fileId(noticeFile.getFileId())
                .inputId(noticeFile.getInputId())
                .inputDt(noticeFile.getInputDt())
                .updtId(noticeFile.getUpdtId())
                .updtDt(noticeFile.getUpdtDt())
                .fileOrgNm(file.getFileOrgNm())
                .fileNm(file.getFileNm())
                .fileLocation(file.getFileLocation())
                .build();
    }
}
