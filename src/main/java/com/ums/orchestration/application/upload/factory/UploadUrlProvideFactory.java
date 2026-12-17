package com.ums.orchestration.application.upload.factory;

import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import com.ums.orchestration.application.upload.provider.SendRequestUploadUrlProvider;
import com.ums.orchestration.common.code.upload.SendRequestUploadType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
@RequiredArgsConstructor
public class UploadUrlProvideFactory {
    private final List<SendRequestUploadUrlProvider> providers;

    public SendRequestUploadUrlProvider create(SendRequestUploadType uploadType) {
        return providers.stream()
                .filter(v -> v.supports(uploadType))
                .findFirst()
                .orElseThrow();
    }
}
