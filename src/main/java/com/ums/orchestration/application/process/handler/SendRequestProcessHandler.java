package com.ums.orchestration.application.process.handler;

import com.ums.orchestration.application.common.mapper.EnumMapperSelector;
import com.ums.orchestration.domain.process.SendRequestProcess;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.target.SendTargetRequest;
import com.ums.orchestration.domain.target.group.DomainGroup;

import java.util.List;

public interface SendRequestProcessHandler extends EnumMapperSelector {
    SendRequestProcess handle(SendRequest sendRequest, DomainGroup domainGroup, String json);
}