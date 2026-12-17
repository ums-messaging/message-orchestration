package com.ums.orchestration.common.code.target;

import com.ums.orchestration.application.common.mapper.EnumMapperType;
import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum SendTargetRequestStatusCode implements EnumMapperType {
    CREATE("CREATE", "생성"),
    PENDING("PENDING", "보류"),
    RESUME("RESUME", "재개"),
    SENDING("SENDING", "발송중"),
    ERROR("ERROR", "실패"),
    COMPLETED("COMPLETE", "완료")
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
