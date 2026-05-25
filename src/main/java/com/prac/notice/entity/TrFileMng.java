package com.prac.notice.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Getter
@ToString
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
//@SequenceGenerator(
//        name = "TR_FILE_MNG_SEQ",
//        sequenceName = "TR_FILE_MNG_SEQ",
//        allocationSize = 1
//)
public class TrFileMng {

    @Id
//    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "TR_FILE_MNG_SEQ")
    @Column(name = "FILE_ID")
    private String fileId;

    @Column(name = "FILE_ORG_NM")
    private String fileOrgNm;

    @Column(name = "FILE_NM")
    private String fileNm;

    @Column(name = "FILE_LOCATION")
    private String fileLocation;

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

    @Builder
    public TrFileMng(String fileId, String fileOrgNm, String fileNm, String fileLocation,
                      String inputId, LocalDateTime inputDt, String updtId, LocalDateTime updtDt) {
        this.fileId = fileId;
        this.fileOrgNm = fileOrgNm;
        this.fileNm = fileNm;
        this.fileLocation = fileLocation;
        this.inputId = inputId;
        this.inputDt = inputDt;
        this.updtId = updtId;
        this.updtDt= updtDt;
    }

    public static TrFileMng create(String fileId, String fileOrgNm, String fileNm, String fileLocation, String inputId) {
        return TrFileMng.builder()
                .fileId(fileId)
                .fileOrgNm(fileOrgNm)
                .fileNm(fileNm)
                .fileLocation(fileLocation)
                .inputId(inputId)
                .build();
    }
}
