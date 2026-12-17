package com.ums.orchestration.application.upload.provider;

import com.ums.orchestration.application.common.mapper.EnumMapperSelector;
import com.ums.orchestration.domain.upload.ProvideUrl;
import com.ums.orchestration.domain.upload.SendRequestUpload;

public interface SendRequestUploadUrlProvider extends EnumMapperSelector {
    ProvideUrl provide(SendRequestUpload sendRequestUpload, String objectKey);
}
