package com.ums.orchestration.application.common.exception.code;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum DbErrorCode implements BusinessErrorCode {
    DUPLICATED_KEY_ERROR("[{0}][{1}] 이미 처리된 데이터 입니다."),
    NOT_FOUND("{0}는 존재하지 않는 {1} 정보입니다."),
    DB_ERROR("처리 중 오류가 발생했습니다. {0}"),
    REQUIRED_VALIDATE("확인이 필요합니다. {0}")
    ;

    private final String errorMessage;

    @Override
    public String errorMessage() {
        return errorMessage;
    }
}
