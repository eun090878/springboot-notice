package com.prac.notice.dto.notice;

import com.prac.notice.entity.Notice;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticeRequestDto {

    private Long noticeNo;

    @NotBlank
    private String title;

    private String content;

    private String inputId;

    private String updtId;

    /* Dto - Entity로 변환 from()메서드도 쓰임 */
    public Notice toEntity() {
        return Notice.builder()
                .noticeNo(this.noticeNo)
                .title(this.title)
                .content(this.content)
                .inputId(this.inputId)
                .updtId(this.updtId)
                .build();
    }
}
