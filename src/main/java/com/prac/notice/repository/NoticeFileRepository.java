package com.prac.notice.repository;

import com.prac.notice.entity.NoticeFile;
import com.prac.notice.repository.querydsl.NoticeRepositoryCustom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

public interface NoticeFileRepository extends JpaRepository<NoticeFile, Long>{

    @Modifying
    @Query(value="DELETE FROM NOTICE_FILE WHERE NOTICE_NO = :id AND FILE_ID = :fileId", nativeQuery = true)
    void deleteNoticeFile(Long id, String fileId);

}
