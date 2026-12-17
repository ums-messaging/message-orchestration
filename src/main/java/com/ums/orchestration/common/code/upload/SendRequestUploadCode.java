package com.ums.orchestration.common.code.upload;


import com.ums.orchestration.application.common.mapper.EnumMapper;
import com.ums.orchestration.application.common.mapper.EnumMapperType;

public enum SendRequestUploadCode implements EnumMapper {
    UPLOAD_TYPE(SendRequestUploadType.class),
//    UPLOAD_EVENT(SendRequestUploadEventType.class),
//    UPLOAD_STATUS(SendRequestUploadStatus.class),
    UPLOAD_FORMAT(UploadFormatCode.class)
    ;

    Class<? extends EnumMapperType> code;

    SendRequestUploadCode(Class<? extends EnumMapperType> code) {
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
