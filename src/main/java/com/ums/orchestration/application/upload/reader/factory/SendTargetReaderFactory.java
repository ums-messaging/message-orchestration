package com.ums.orchestration.application.upload.reader.factory;

import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import com.ums.orchestration.application.upload.reader.SendRequestUploadReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SendTargetReaderFactory {
    private final List<SendRequestUploadReader> readers;

    public SendRequestUploadReader getSendTargetReader(EnumMapperValue uploadType) {
        SendRequestUploadReader reader = readers.stream()
//                .filter(v -> v.supports(uploadType))
                .findFirst()
                .orElseThrow();
        return reader;
    }
}
