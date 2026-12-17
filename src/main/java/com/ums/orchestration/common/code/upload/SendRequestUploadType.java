package com.ums.orchestration.common.code.upload;


import com.ums.orchestration.application.common.mapper.EnumMapperType;

public enum SendRequestUploadType implements EnumMapperType {
    FILE("FILE", "파일 업로드"),
    JSON("JSON", "JSON");

    String value;
    String description;

    SendRequestUploadType(String value, String description) {
        this.value = value;
        this.description = description;
    }

    @Override
    public String code() {
        return this.name();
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
