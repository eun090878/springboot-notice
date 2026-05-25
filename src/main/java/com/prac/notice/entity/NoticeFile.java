package com.prac.notice.entity;

import com.prac.notice.entity.id.NoticeFileId;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Getter
@ToString
@Entity
@IdClass(NoticeFileId.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class NoticeFile {

    @Id
    @Column(name = "NOTICE_NO")
    private Long noticeNo;

    @Id
    @Column(name = "SN")
    private Integer sn;

    @Column(name = "FILE_ID")
    private String fileId;

    @Column(name = "INPUT_ID")
    private String inputId;

    @CreatedDate
    @Column(name = "INPUT_DT")
    private LocalDateTime inputDt;

    @Column(name = "UPDT_ID")
    private String updtId;

    @LastModifiedDate
    @Column(name = "UPDT_DT")
    private LocalDateTime updtDt;

    @ManyToOne
    @JoinColumn(name = "NOTICE_NO", insertable = false, updatable = false)
    private Notice notice;

    @OneToOne(optional = false)
    @JoinColumn(name = "FILE_ID", insertable = false, updatable = false)
    private TrFileMng trFileMng;

    @Builder
    public NoticeFile(Long noticeNo, Integer sn, String fileId, String inputId,
                      LocalDateTime inputDt, String updtId, LocalDateTime updtDt) {
        this.noticeNo = noticeNo;
        this.sn = sn;
        this.fileId = fileId;
        this.inputId = inputId;
        this.inputDt = inputDt;
        this.updtId = updtId;
        this.updtDt= updtDt;
    }

    public static NoticeFile create(Long noticeNo, Integer sn, String fileId, String inputId) {
        return NoticeFile.builder()
                .noticeNo(noticeNo)
                .sn(sn)
                .fileId(fileId)
                .inputId(inputId)
                .build();
    }
}
