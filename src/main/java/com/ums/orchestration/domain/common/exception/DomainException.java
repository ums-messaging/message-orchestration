package com.ums.orchestration.domain.common.exception;

import com.ums.orchestration.domain.common.exception.code.DomainErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public abstract class DomainException extends RuntimeException {
    private final DomainErrorCode errorCode;
    private final Object[] args;

}
