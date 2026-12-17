package com.ums.orchestration.adaptor.in.rest.exception.code;

import com.ums.orchestration.application.common.mapper.EnumMapper;
import com.ums.orchestration.application.common.mapper.EnumMapperType;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ApiExceptionCode implements EnumMapper {
    ;

    Class<? extends EnumMapperType> clazz;

    @Override
    public String key() {
        return this.name();
    }

    @Override
    public Class<? extends EnumMapperType> code() {
        return clazz;
    }
}
