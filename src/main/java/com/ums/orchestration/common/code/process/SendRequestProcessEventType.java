package com.ums.orchestration.common.code.process;

import com.ums.orchestration.application.common.mapper.EnumMapperType;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum SendRequestProcessEventType implements EnumMapperType {
    SEND_REQUEST_CREATE("SEND_REQUEST_CREATE", "발송 요청 생성"),
    SEND_REQUEST_UPLOAD("SEND_REQUEST_UPLOAD", "발송 요청 업로드"),
    SEND_REQUEST("SEND_REQUEST", "발송 요청"),
    SEND_GROUP_REQUEST("SEND_GROUP_REQUEST", "발송 그룹 요청");

    private final String code;
    private final String description;

    @Override
    public String code() {
        return this.name();
    }

    @Override
    public String value() {
        return this.code;
    }

    @Override
    public String description() {
        return this.description;
    }
}
