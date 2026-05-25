package com.prac.notice.global.exception;

import com.prac.notice.global.response.ErrorCode;
import lombok.Getter;

@Getter
public class CustomException extends RuntimeException {

    private final ErrorCode errorCode;

    /*
     * 실 사용 예
     * Notice notice = noticeRepository.findById(id)
        .orElseThrow(() -> new CustomException(ErrorCode.NOTICE_NOT_FOUND));
     */
    public CustomException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
