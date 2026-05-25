package com.prac.notice.global.exception;

public class NotFoundException extends RuntimeException {
    /* Spring boot에서 제공해주는 클래스 말고 CustomClass 생성 */
    public NotFoundException(String message) {
        super(message);
    }
}