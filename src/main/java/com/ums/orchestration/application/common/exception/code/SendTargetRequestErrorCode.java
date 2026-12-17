package com.ums.orchestration.application.common.exception.code;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum SendTargetRequestErrorCode implements BusinessErrorCode {
    SEND_TARGET_LIST_SAVE_FAIL("발송 대상자 업로드에 실패했습니다."),
    DUPLICATED_KEY("중복 키 오류. {0}"),
    INVALID_CONTACT("유효하지 않은 이메일 형식입니다. (행 번호 = {0}) ")

    ;
    private final String errorMessage;

    @Override
    public String errorMessage() {
        return this.errorMessage;
    }
}
