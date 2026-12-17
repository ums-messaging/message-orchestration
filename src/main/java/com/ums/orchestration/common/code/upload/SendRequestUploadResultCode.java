package com.ums.orchestration.common.code.upload;

import com.ums.orchestration.application.common.mapper.EnumMapperType;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum SendRequestUploadResultCode implements EnumMapperType {
    UPLOAD_SUCCESS("SUCCESS", "업로드 성공"),
    UPLOAD_FAIL("FAIL", "업로드 실패 : {0}")
    ;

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
