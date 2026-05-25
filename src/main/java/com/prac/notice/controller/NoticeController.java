package com.prac.notice.controller;

import com.prac.notice.dto.notice.NoticeListResponseDto;
import com.prac.notice.dto.notice.NoticeRequestDto;
import com.prac.notice.dto.notice.NoticeResponseDto;
import com.prac.notice.dto.notice.SearchCondition;
import com.prac.notice.service.NoticeService;
import com.prac.notice.utils.PaginationConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/notices")
public class NoticeController {

    private final NoticeService noticeService;

    // @RequiredArgsConstructor 어노테이션으로 자동 주입
    private final PaginationConfig paginationConfig;

    /*
     * 테스트용
    @PostMapping("/test")
    public String test(@RequestBody NoticeDto dto) {
        //return "hello";
        return noticeService.test(dto);
    }
    */
    /* 목록 조회 */
    @GetMapping
    public List<NoticeListResponseDto> getNotices() {
        log.info("*========* controller getNotice::");
        return noticeService.getNotices();
    }
    /* 상세 조회 */
    @GetMapping("/{id}")
    public ResponseEntity<NoticeResponseDto> getNotice(@PathVariable Long id) {
        NoticeResponseDto data = noticeService.getNotice(id);

        return ResponseEntity.ok(data);
    }
    /* 등록 */
    @PostMapping(consumes = "application/json")
    public ResponseEntity<NoticeResponseDto> createNoticeJson(@RequestBody NoticeRequestDto dto) {
        /* 2026-04-29 새벽 로직 추가, 테스트 아직 안해봄. 테스트 필요 */
        log.info("*========* controller createNoticeJson \n");
        NoticeResponseDto data = noticeService.createNotice(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(data);
    }

    /* 글 등록 시 파일첨부 같이 등록 */
//    @PostMapping(consumes = "multipart/form-data")
//    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PostMapping("/upload")
    public ResponseEntity<NoticeResponseDto> createNoticeMultipart(
            @RequestPart("dto") NoticeRequestDto dto,
            @RequestPart(value="file", required=false) List<MultipartFile> files) throws IOException {
//            @RequestPart(value="file", required=false) MultipartFile files) throws IOException {
        /* 2026-04-29 새벽 로직 추가, 테스트 아직 안해봄. 테스트 필요 */
        /*
         * 2026-05-14
         * @PostMapping(consumes=) 이랑 @RequestPart랑 같이 못씀. @RequestPart를 사용하러면 consumes 삭제해야함
         * 그리고 postman에서 테스트 진행할 때 파일 첨부 시 file 항목에 파일 있더라도 새로 다시 올리기
         * 테스트 다시진행할 것
         */
        log.info("*========* updated controller createNoticeMultipart \n");
        log.info("*========* dto = {} ", dto);
        log.info("*========* files = {} ", files);
        NoticeResponseDto data = noticeService.createNoticeMultipart(dto, files);

        return ResponseEntity.status(HttpStatus.CREATED).body(data);
//        return ResponseEntity.ok(null);
    }


    /* 수정 */
    @PutMapping("/{noticeNo}")
    public ResponseEntity<NoticeResponseDto> updateNotice(@PathVariable Long noticeNo,
                                             @RequestBody NoticeRequestDto dto) {

        NoticeResponseDto responseDto = noticeService.updateNotice(noticeNo, dto);

        return ResponseEntity.ok(responseDto);
    }

    /* 삭제 */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotice(@PathVariable Long id) throws Exception {
        /* 2026-04-29 새벽 로직 추가, 테스트 아직 안해봄. 테스트 필요 */
        noticeService.deleteNotice(id);
        return ResponseEntity.noContent().build();
    }

    /* 목록 조회 - 페이징 */
    @GetMapping("/pages")
    public Page<NoticeListResponseDto> getPagedNotices(@RequestParam(required = false) Integer page,
                                                       @RequestParam(required = false) Integer size) {
        log.info("*========* controller getPagedNotices::");

        int currentPage = (page != null) ? page : paginationConfig.getCurrentPageNo();
        int pageSize = (size != null) ? size : paginationConfig.getRecordCountPerPage();

        Page<NoticeListResponseDto> listPaging = noticeService.getPagedNotices(currentPage-1, pageSize);

        log.info("*========* listPaging = {} ", listPaging);

        return listPaging;
    }

    /* 목록 조회 - 페이징 + 검색조건 */
    @GetMapping("/pages/search")
    public Page<NoticeListResponseDto> searchNotices(SearchCondition condition) {
        log.info("*========* controller searchNotices::");

//        if(condition.getPage() == null) {
//            condition.setPage(paginationConfig.getCurrentPageNo());
//        }
//        if(condition.getSize() == null) {
//            condition.setPage(paginationConfig.getRecordCountPerPage());
//        }

//        Page<NoticeListResponseDto> listSearch = noticeService.searchNotices(currentPage, pageSize, searchType, keyword);
        Page<NoticeListResponseDto> listSearch = noticeService.searchNotices(condition);

//        log.info("*========* listSearch = {} ", listSearch);
        listSearch.forEach(
                dto -> log.info("*========* dto={}", dto)
        );

        return listSearch;
    }

}