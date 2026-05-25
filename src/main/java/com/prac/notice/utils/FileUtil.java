package com.prac.notice.utils;

import com.prac.notice.entity.FileResult;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
@Slf4j
@Component
public class FileUtil {

    @Value("${file.upload-path}")
    private String uploadPath;

    public List<FileResult> saveFiles(List<MultipartFile> files) {

        List<FileResult> result = new ArrayList<>();

        String datePath = LocalDate.now().toString();
        String fullPath = uploadPath + "/" + datePath;

        File dir = new File(fullPath);
        /* 폴더 존재 여부 */
        if (!dir.exists()) dir.mkdirs();

        for (MultipartFile file : files) {

            if (file.isEmpty()) continue;

            // 확장자 체크
            String contentType = file.getContentType();
            if (contentType == null) {
                throw new RuntimeException("파일 타입 확인 불가");
            }
            log.info("*============* contentType = {}", contentType);

            boolean isImage = contentType.startsWith("image/");
            boolean isText = contentType.equals("text/plain");
            boolean isMultipart = contentType.equals("multipart/form-data");

            log.info("*============* isMultipart = {}", isMultipart);

            if (!isImage && !isText && !isMultipart) {
                throw new RuntimeException("이미지 또는 텍스트 파일만 업로드 가능");
            }

            String originalName = file.getOriginalFilename();
            if (originalName == null) originalName = "unknown";

            String savedName = UUID.randomUUID() + "_" + originalName;
            String fileLocation = Paths.get(fullPath, savedName).toString();

            log.info("file fullpath :: {}", fullPath);
            log.info("savedName :: {}", savedName);
            log.info("fileLocation :: {}", fileLocation);

            try {
                file.transferTo(new File(fileLocation));
            } catch (IOException e) {
                throw new RuntimeException("파일 저장 실패", e);
            }

            result.add(new FileResult(originalName, savedName, fileLocation));
        }

        return result;
    }

    /*
     * SPRING 소스 참고. 실제 첨부파일 및 첨부파일 데이터 삭제
    @Transactional
    public void deleteFile(Map<String, Object> paramMap) throws Exception {

        //TR_FILE_MNG 테이블 조회 / WHERE FILE_ID = #{FILE_ID}
        Map<String, Object> fileInfo = this.commonMapper.getFileInfoFromRcFile(paramMap);

        for (Map.Entry<String, Object> entry : fileInfo.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            System.err.println(":::fileInfo key : " + key + ", fileInfo value : " + value);
        }
        String filePath = String.valueOf(fileInfo.get("FILE_LOCATION")) +
                File.separator + (String)fileInfo.get("FILE_NM");

        System.out.println(":::::::::filePath = " + filePath);

        boolean delYn = true;
        File file = new File(filePath);
        if (file.exists()) {
            delYn = file.delete();
            if (delYn) {
                System.out.println("File Delete Success");
                //TR_FILE_MNG 데이터 삭제
                this.commonMapper.deleteFile(paramMap);
                // ${TABLE_NAME}, #{NOTICE_NO}, #{FILE_ID} (NOTICE_FILE 테이블) 데이터 삭제
                this.commonMapper.deleteMultiFileCommon(paramMap);
            } else {
                System.out.println("File Delete Fail");
            }
        } else {
            System.out.println("File Not Found");
        }
    }
*/

/*
아래 소스 참고
        String datePath = LocalDate.now().toString(); // 2026-05-01
        String fullPath  = uploadPath + "/" + datePath;
        File dir = new File(fullPath);
        int sn = 1;

        // 폴더 생성
        Files.createDirectories(Paths.get(fullPath));
//        if (!dir.exists()) {
//            dir.mkdirs(); // 폴더 생성
//        }

        // 2. 파일 처리
        if (files != null && !files.isEmpty()) {
            for (MultipartFile file : files) {

                if (file.isEmpty()) continue;

                // 확장자 체크
                String contentType = file.getContentType();
                boolean isImage = contentType.startsWith("image/");
                boolean isText = contentType.equals("text/plain");

                if (!isImage && !isText) {
                    throw new RuntimeException("이미지 또는 텍스트 파일만 업로드 가능");
                }

                // (1) 파일 저장 (로컬 or S3)
                String originalName = file.getOriginalFilename();
                if (originalName == null) {
                    originalName = "unknown";
                }
                String savedName = UUID.randomUUID() + "_" + originalName;
                String fileLocation = Paths.get(fullPath, savedName).toString();

                try {
                    file.transferTo(new File(fileLocation));
                } catch (IOException e) {
                    throw new RuntimeException("파일 저장 실패", e);
                }

// 아래 내용 추가 안함. 참고만
                // (2) TR_FILE_MNG 저장
//                TrFileMng trFileMng = trFileMngRepository.save(
//                        TrFileMng.insert(originalName, savedName, fileLocation, inputId)
//                );

                // (3) NOTICE_FILE 매핑
//                NoticeFile noticeFile = NoticeFile.insert(saved.getNoticeNo(), sn, trFileMng.getFileId(), inputId);
//
//                noticeFileRepository.save(noticeFile);
//                sn++;
            }
        }
        return NoticeResponseDto.of(saved);
    }
    */
}
