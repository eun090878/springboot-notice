package com.prac.notice.repository;

import com.prac.notice.entity.Notice;
import com.prac.notice.repository.querydsl.NoticeRepositoryCustom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface NoticeRepository extends JpaRepository<Notice, Long>, NoticeRepositoryCustom {

    Optional<Notice> findByNoticeNo(Long noticeNo);

    /* 2026-05-01 새벽 :: 쿼리 수정 필요 */
    @Query(value="SELECT T.NOTICE_NO," +
            "        T.TITLE," +
            "        T.CONTENT," +
            "        T.DELETE_YN," +
            "        T.COMMENT_COUNT," +
            "        T.VIEW_COUNT," +
            "        T.INPUT_ID," +
            "        T.INPUT_DT," +
            "        T.UPDT_ID," +
            "        T.UPDT_DT," +
            "        F.FILE_ID," +
            "        F.SN," +
            "        V.FILE_ORG_NM," +
            "        V.FILE_LOCATION" +
            " FROM NOTICE T" +
            " LEFT JOIN NOTICE_FILE F ON T.NOTICE_NO = F.NOTICE_NO" +
            " LEFT JOIN TR_fILE_MNG V ON F.FILE_ID = V.FILE_ID" +
            " WHERE T.DELETE_YN = 'N'" +
            " AND T.NOTICE_NO = :noticeNo" +
            " ORDER BY F.SN", nativeQuery = true)
    Optional<Notice> findDetail(Long noticeNo);

    /* 조회수 증가, JPQL로 작성 */
    @Modifying
    @Query("update Notice n set n.viewCount = n.viewCount + 1 where n.noticeNo = :id")
    void increaseViewCount(@Param("id") Long id);

    @Modifying
    @Query(value="UPDATE NOTICE SET DELETE_YN = 'Y', UPDT_ID = :updtId, UPDT_DT = SYSDATE WHERE NOTICE_NO = :id", nativeQuery = true)
    void softDelete(Long id, String updtId);

    @Query(value="SELECT  T.NOTICE_NO AS NOTICE_NO, \n" +
                "F.FILE_ID AS FILE_ID,\n" +
                "F.SN AS SN,\n" +
                "V.FILE_ORG_NM AS FILE_ORG_NM, \n" +
                "V.FILE_NM AS FILE_NM, \n" +
                "V.FILE_LOCATION AS FILE_LOCATION \n" +
            "FROM NOTICE T \n" +
            "INNER JOIN NOTICE_FILE F ON T.NOTICE_NO = F.NOTICE_NO \n" +
            "INNER JOIN TR_FILE_MNG V ON F.FILE_ID = V.FILE_ID \n" +
            "WHERE T.NOTICE_NO = :id \n" +
            "ORDER BY F.SN", nativeQuery = true)
    List<Map<String, Object>> selectFileList(Long id);

    Page<Notice> findAll(Pageable pageable);
}
