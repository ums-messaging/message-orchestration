package com.ums.orchestration.application.common.exception.code;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum SendRequestErrorCode implements BusinessErrorCode {
    SAVE_ERROR("저장 중 오류가 발생했습니다. (원인 : {0})"),
    NOT_FOUND("[{}] 존재하지 않은 발송 요청입니다. ");

    private final String errorMessage;
    @Override
    public String errorMessage() {
        return this.errorMessage;
    }
}
