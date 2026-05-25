package com.prac.notice.repository;

import com.prac.notice.entity.TrFileMng;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface TrFileMngRepository extends JpaRepository<TrFileMng, String> {

    @Modifying
    @Query(value="DELETE FROM TR_FILE_MNG WHERE FILE_ID = :fileId", nativeQuery = true)
    void deleteTrFileMng(String fileId);

    @Query(value = "SELECT TR_FILE_MNG_SEQ.NEXTVAL FROM DUAL", nativeQuery = true)
    BigDecimal selectFileIdSeq();

}
