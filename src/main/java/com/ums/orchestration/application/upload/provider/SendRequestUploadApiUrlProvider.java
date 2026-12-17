package com.ums.orchestration.application.upload.provider;

import com.ums.orchestration.application.common.mapper.EnumMapperType;
import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import com.ums.orchestration.common.code.upload.SendRequestUploadType;
import com.ums.orchestration.domain.upload.ProvideUrl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class SendRequestUploadApiUrlProvider  {
//    @Override
    public boolean supports(EnumMapperType uploadType) {
        return SendRequestUploadType.JSON == SendRequestUploadType.valueOf(uploadType.code());
    }

//    @Override
    public ProvideUrl provide(String customerId, String objectKey) {
        return ProvideUrl.of(objectKey);
    }
}
