package com.ums.orchestration.domain.common.exception.code;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum SendRequestErrorCode implements DomainErrorCode {
    DUPLICATED_CUSTOMER_KEY("이미 존재하는 고객 키 입니다."),
    CANCELED_SEND_REQUEST("취소된 발송 요청입니다."),
    COMPLETED_SEND_REQUEST("발송이 완료된 요청입니다."),
    SENDING_SEND_REQUEST("발송 중인 요청입니다."),
    REQUESTED_SEND_REQUEST("발송 처리 된 요청입니다."),
    CREATED_SEND_REQUEST("발송 생성 상태의 요청은 {0}상태로 변경할 수 없습니다."),
    FAILED_SEND_REQUEST("발송이 취소된 요청입니다."),
    PAUSED_SEND_REQUEST("일시 정지된 요청입니다."),
    NOT_UPLOAD_SEND_DATA("발송 요청 데이터 처리 중입니다."),
    NOT_READY_SEND_REQUEST("준비되지 않은 요청입니다."),
    NOT_CHANGE_STATUS("{0}에서 {1}상태로 처리할 수 없습니다.")
    ;

    private final String errorMessage;

    @Override
    public String errorMessage() {
        return this.errorMessage;
    }
}
