package com.ums.orchestration.application.process.handler;

import com.ums.orchestration.application.common.mapper.EnumMapperType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SendRequestProcessHandlerFactory {
    private final List<SendRequestProcessHandler> handlers;

    public SendRequestProcessHandler findHandler(EnumMapperType channelType) {
        SendRequestProcessHandler handler = handlers.stream()
                .filter(v -> v.supports(channelType))
                .findFirst()
                .orElseThrow();
        return handler;
    }
}
