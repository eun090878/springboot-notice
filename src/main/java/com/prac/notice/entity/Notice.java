package com.prac.notice.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@ToString(exclude = "noticeFiles")
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
@Where(clause = "DELETE_YN = 'N'")
//@SequenceGenerator(
//        name = "NOTICE_SEQ",
//        sequenceName = "NOTICE_SEQ",
//        allocationSize = 1
//)
public class Notice {

    @Id
//    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "NOTICE_SEQ")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "NOTICE_NO")
    private Long noticeNo;

    @Column(name = "TITLE")
    private String title;

    @Column(name = "CONTENT")
    private String content;

    @Column(name = "DELETE_YN")
    private char deleteYn;

    @Column(name = "COMMENT_COUNT")
    private int commentCount;

    @Column(name = "VIEW_COUNT")
    private int viewCount;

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

    @OneToMany(mappedBy = "notice", fetch = FetchType.LAZY)
    private List<NoticeFile> noticeFiles = new ArrayList<>();

    @Builder
    public Notice(Long noticeNo, String title, String content, String inputId, String updtId) {
        this.noticeNo = noticeNo;
        this.title = title;
        this.content = content;
        this.inputId = inputId;
        this.updtId = updtId;
        this.deleteYn = 'N';
    }

    public void update(String title, String content, String updtId) {
        this.title = title;
        this.content = content;
        this.updtId = updtId;
    }

    public void delete(String updtId) {
        this.deleteYn = 'Y';
        this.updtId = updtId;
    }
}
