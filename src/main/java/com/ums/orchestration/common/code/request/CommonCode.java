package com.ums.orchestration.common.code.request;

import com.ums.orchestration.application.common.mapper.EnumMapper;
import com.ums.orchestration.application.common.mapper.EnumMapperType;
import com.ums.orchestration.common.code.FileContentType;

public enum CommonCode implements EnumMapper {
    CHANNEL_TYPE(ChannelType.class),
    FILE_CONTENT_TYPE(FileContentType.class)
    ;

    Class<? extends EnumMapperType> code;

    CommonCode(Class<? extends EnumMapperType> code) {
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
