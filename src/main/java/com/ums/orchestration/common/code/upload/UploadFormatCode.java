package com.ums.orchestration.common.code.upload;

import com.ums.orchestration.application.common.mapper.EnumMapperType;

public enum UploadFormatCode implements EnumMapperType {
    CSV("csv", ""),
    EXCEL("xlsx", ""),
    ;

    String value;
    String description;

    UploadFormatCode(String value, String description) {
        this.value = value;
        this.description = description;
    }

    @Override
    public String code() {
        return name();
    }

    @Override
    public String value() {
        return this.value;
    }

    @Override
    public String description() {
        return this.description;
    }
}
