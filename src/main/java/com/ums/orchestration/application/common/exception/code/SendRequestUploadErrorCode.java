package com.ums.orchestration.application.common.exception.code;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum SendRequestUploadErrorCode implements BusinessErrorCode {
    UPLOAD_KEY_GENERATION_FAILED("업로드 키 발급에 실패했습니다. {0}"),
    INVALID_CUSTOMER_ID("접근 권한이 없습니다.");

    private final String errorMessage;

    @Override
    public String errorMessage() {
        return this.errorMessage;
    }
}
