package com.ums.orchestration.domain.common.exception.code;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum SendRequestUploadErrorCode implements DomainErrorCode {
    NOT_SEND_REQUEST_UPLOAD("발송 요청 업로드가 진행되지 않았습니다."),
    ALREADY_COMPLETED_SEND_REQUEST_UPLOAD("업로드가 완료되었습니다."),
    ALREADY_FAILED_SEND_REQUEST_UPLOAD("업로드가 실패 되었습니다."),
    SEND_REQUEST_UPLOAD("업로드 요청 상태입니다."),
    SEND_REQUEST_UPLOAD_WAITING("발송 요청 업로드 대기 상태입니다."),
    COULD_NOT_CHANGE_STATE("{0}상태에서 {1}상태로 변경이 불가합니다.")
    ;

    private final String errorMessage;

    @Override
    public String errorMessage() {
        return this.errorMessage;
    }
}
