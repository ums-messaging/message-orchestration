package com.ums.orchestration.common.code.request;


import com.ums.orchestration.application.common.mapper.EnumMapper;
import com.ums.orchestration.application.common.mapper.EnumMapperType;

public enum SendRequestCode implements EnumMapper {
//    SEND_REQUEST_STATUS(SendRequestStatus.class),
//    SEND_REQUEST_EVENT(SendRequestEventCode.class)
    ;

    Class<? extends EnumMapperType> code;

    SendRequestCode(Class<? extends EnumMapperType> code) {
        this.code = code;
    }

    @Override
    public String key() {
        return this.name();
    }

    @Override
    public Class<? extends EnumMapperType> code() {
        return this.code;
    }
}
