package com.ums.orchestration.application.common.mapper;

public interface EnumMapper {
    String key();
    Class<? extends EnumMapperType> code();
}
