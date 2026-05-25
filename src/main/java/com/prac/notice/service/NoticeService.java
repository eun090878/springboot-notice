package com.prac.notice.service;

import com.prac.notice.dto.notice.NoticeListResponseDto;
import com.prac.notice.dto.notice.NoticeRequestDto;
import com.prac.notice.dto.notice.NoticeResponseDto;
import com.prac.notice.dto.notice.SearchCondition;
import com.prac.notice.entity.FileResult;
import com.prac.notice.entity.Notice;
import com.prac.notice.entity.NoticeFile;
import com.prac.notice.entity.TrFileMng;
import com.prac.notice.global.exception.CustomException;
import com.prac.notice.global.response.ErrorCode;
import com.prac.notice.repository.NoticeFileRepository;
import com.prac.notice.repository.NoticeRepository;
import com.prac.notice.repository.TrFileMngRepository;
import com.prac.notice.utils.FileUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NoticeService {

    private final NoticeRepository noticeRepository;

    private final NoticeFileRepository noticeFileRepository;

    private final TrFileMngRepository trFileMngRepository;

    private final FileUtil fileUtil;

    /*
     * 테스트용
    public String test(NoticeDto dto) {
        return "name::::: " + dto.getName() + ", age:::::: " + dto.getAge();
    }
    */

    @Transactional
    public List<NoticeListResponseDto> getNotices() {
        log.info("*========* service findAll::");
        List<Notice> notices = noticeRepository.findAll();

        // Repository > NoticeDto stream() 활용, 2건이상 조회 시 필수
        List<NoticeListResponseDto> lists = notices.stream()
                                        .map(NoticeListResponseDto::of)
                                        .collect(Collectors.toList());
        return lists;
    }


    @Transactional
    public NoticeResponseDto getNotice(Long id) {

        /*
         미칭...쿼리가 두번 실행됨.
         findDetail() 내가 작성한 쿼리 실행 후,
         NOTICE_FILE/TR_FILE_MNG 조인 쿼리가 한번 더 실행됨....?
         > Notice 엔티티에 List<NoticeFile> noticeFiles;가 선언되어서 그런가...?
         >> findDetail()말고 NOTICE 테이블만 조회하는 findByNoticeNo()로 수정 후 조회해도 쿼리 두번실행됨. 쿼리를... 따로 조인안해도 되는거임...!!!
         >> JPA LAZY loading 동작 원리 / JPA N+1 문제 구글링하기
         */
        /* 조회수 증가 */
        noticeRepository.increaseViewCount(id);

        Notice notice = noticeRepository.findByNoticeNo(id)
                        .orElseThrow(() -> new CustomException(ErrorCode.NOTICE_NOT_FOUND));

        log.info("*========* :: notice = {} \n", notice);
//        log.info(":: notice files = {} \n", notice.getNoticeFiles());

        return NoticeResponseDto.of(notice);
    }

    @Transactional
    public NoticeResponseDto createNotice(NoticeRequestDto dto) {
        // 임시
        String inputId = "springboot-0512";
        dto.setInputId(inputId);
        Notice notice = dto.toEntity();

        Notice saved = noticeRepository.save(notice);

        return NoticeResponseDto.of(saved);
    }

    @Transactional
    public NoticeResponseDto createNoticeMultipart(NoticeRequestDto dto, List<MultipartFile> files) throws IOException {

        // 임시
        String inputId = "springboot-0516";

        // (1) 글 데이터 저장
        Notice saved = noticeRepository.save(dto.toEntity());

        /* 2026-05-01 새벽 :: 아래 내용 추가 필요
        데이터 저장 시 시퀀스 처리 > noticeNo, fileId(TrFileMng)
        NOTICE_FILE > SN : INSERT하기 전에 SELECT 먼저
         */

        int sn = 1;
        if (files != null && !files.isEmpty()) {
            // file 저장
            List<FileResult> fileResults = this.fileUtil.saveFiles(files);

            for (FileResult file : fileResults) {
                String originalName = file.getOriginalName();
                String savedName = file.getSavedName();
                String fileLocation = file.getFileLocation();

                // DB 저장 (TR_FILE_MNG, NOTICE_FILE)
                // (2-1) fileId 조회
                Number seq = trFileMngRepository.selectFileIdSeq();
                String fileId = String.valueOf(seq.longValue());

                // (2-2) TR_FILE_MNG 저장
                TrFileMng trFileMng = trFileMngRepository.save(
                        TrFileMng.create(fileId, originalName, savedName, fileLocation, inputId)
                );

                // (3) NOTICE_FILE 매핑
                NoticeFile noticeFile = NoticeFile.create(saved.getNoticeNo(), sn, String.valueOf(trFileMng.getFileId()), inputId);
                noticeFileRepository.save(noticeFile);
                sn++;
            }
        }
        return NoticeResponseDto.of(saved);
    }

    @Transactional
    public NoticeResponseDto updateNotice(Long noticeNo, NoticeRequestDto dto) {
        Notice notice = noticeRepository.findByNoticeNo(noticeNo)
                .orElseThrow(() -> new IllegalArgumentException("::해당 글이 존재하지 않습니다."));
        notice.update(dto.getTitle(), dto.getContent(), dto.getUpdtId());

        NoticeResponseDto responseDto = NoticeResponseDto.of(notice);
//        log.info("after = {}", notice.getUpdtDt());
        return responseDto;
    }

    @Transactional
    public void deleteNotice(Long id) throws Exception {
        /*
         * 물리 삭제 방법 1
        Notice notice = noticeRepository.findByNoticeNo(id)
                .orElseThrow(() -> new IllegalArgumentException("::해당 글이 존재하지 않습니다."));
        noticeRepository.delete(notice);
         */
        /*
         * 물리 삭제 방법 2
        if(!noticeRepository.existsById(id)) {
            throw new IllegalArgumentException("::해당 글이 존재하지 않습니다.");
        }
        noticeRepository.deleteById(id);
        */

        /*
         * soft delete 쿼리 직접 장성
        noticeRepository.softDelete(notice.getNoticeNo(), "springboot-test");
         */

        /* soft delete
         * 물리적 삭제가 아닌 deleteYn = "Y"로 update

        Notice notice = noticeRepository.findByNoticeNo(id)
                .orElseThrow(() -> new IllegalArgumentException("::해당 글이 존재하지 않습니다."));

        notice.delete("springboot-test2"); // 또는 로그인 사용자
        */

        List<Map<String, Object>> fileList = noticeRepository.selectFileList(id);

        if (fileList != null && fileList.size() > 0) {
            Map<String, Object> paramMap = new HashMap<>();

            for (Map<String, Object> file : fileList) {
                paramMap.put("FILE_ID", file.get("FILE_ID"));
                paramMap.put("FILE_NM", file.get("FILE_NM"));
                paramMap.put("FILE_LOCATION", file.get("FILE_LOCATION"));

//                BigDecimal noticeNo = (BigDecimal) file.get("NOTICE_NO");
//                Long noticeId = noticeNo.longValue();

                for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
                    String key = entry.getKey();
                    Object value = entry.getValue();
                    System.err.println("*========* fileInfo key : " + key + ", fileInfo value : " + value);
                }
                String filePath = String.valueOf(paramMap.get("FILE_LOCATION")) +
                        File.separator + (String)paramMap.get("FILE_NM");

//                System.out.println("*========* filePath = " + filePath);

                boolean delYn = true;
                File fileData = new File(filePath);
                if (fileData.exists()) {
                    delYn = fileData.delete();
                    if (delYn) {
                        System.out.println("*========* File Delete Success");
                        //TR_FILE_MNG 데이터 삭제
                        trFileMngRepository.deleteTrFileMng(String.valueOf(file.get("FILE_ID")));
                        // (NOTICE_FILE 테이블) 데이터 삭제
                        noticeFileRepository.deleteNoticeFile(((BigDecimal)file.get("NOTICE_NO")).longValue(), String.valueOf(file.get("FILE_ID")));
                    } else {
                        System.out.println("*========* File Delete Fail");
                    }
                } else {
                    System.out.println("*========* File Not Found");
                }
            }
        }
        noticeRepository.softDelete(id, "springboot-test2"); // 또는 로그인 사용자
    }

    /* 목록 조회 - 페이징 */
    @Transactional
    public Page<NoticeListResponseDto> getPagedNotices(int currentPageNo, int recordCountPerPage) {
        // sort, search condition 추가
        // ================================================================================
        // 0518 새벽 hibernate 6버전은 오라클 12이상 사용해야함, MySql 설치 후 다시 테스트할 것
        // ================================================================================
        log.info("*========* service getPagedNotices::");

        Pageable pageable = PageRequest.of(currentPageNo, recordCountPerPage, Sort.by("noticeNo").ascending()); // 페이지 번호와 크기 설정

        log.info("*========* pageable = {}", pageable);

        Page<Notice> notices = noticeRepository.findAll(pageable);

//        Page<NoticeListResponseDto> list = NoticeListResponseDto.of(notice);

        // notices.getTotalElements() : 전체 row 건수
        // notices.getTotalPages() : 전체 페이지 수
        // notices.getNumberOfElements() : 현재 페이지 row 건수
        // notices.isLast() : 마지막 페이지 여부
        Page<NoticeListResponseDto> list = notices.map(NoticeListResponseDto::of);

        return list; // 페이징된 결과 반환
    }

    /* 목록 조회 - 페이징 + 검색조건 */
    @Transactional
    public Page<NoticeListResponseDto> searchNotices(SearchCondition condition) {

        log.info("*========* service searchNotices::");

//        Pageable pageable = PageRequest.of(currentPage - 1, pageSize);
        Pageable pageable = PageRequest.of(condition.getPage() - 1, condition.getSize());
        Page<Notice> notices;

//        if (keyword == null || keyword.isBlank()) {
//            notices = noticeRepository.findAll(pageable);
//        } else {
            notices = noticeRepository.searchNotices(condition, pageable);
//        }

        Page<NoticeListResponseDto> listSearch = notices.map(NoticeListResponseDto::of);

        log.info("*========* totalElements={}", notices.getTotalElements());
        log.info("*========* totalPages={}", notices.getTotalPages());
        log.info("*========* contentSize={}", notices.getContent().size());

        return listSearch;
    }
}
