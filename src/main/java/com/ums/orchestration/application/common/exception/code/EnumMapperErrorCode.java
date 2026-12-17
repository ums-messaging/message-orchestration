package com.ums.orchestration.application.common.exception.code;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum EnumMapperErrorCode implements BusinessErrorCode {
    INVALID_CODE("[{0}][{1}] 유효하지 않은 코드 값 입니다."),
    INVALID_KEY( "[{0}] 유효하지 않은 코드 키 입니다.")
    ;

    private final String errorMessage;


    @Override
    public String errorMessage() {
        return this.errorMessage;
    }
}
