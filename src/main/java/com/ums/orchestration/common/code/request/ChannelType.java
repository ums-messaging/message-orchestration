package com.ums.orchestration.common.code.request;


import com.ums.orchestration.application.common.mapper.EnumMapperType;

public enum ChannelType implements EnumMapperType {
    EMAIL("E", "이메일");

    String code;
    String description;

    ChannelType(String code, String description) {
        this.code = code;
        this.description = description;
    }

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
