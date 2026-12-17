package com.ums.orchestration.adaptor.out.persistance.querydsl;

import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendRequestEntity;
import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendRequestUploadEntity;

public record SendRequestWithUploadQueryDto(
        SendRequestEntity sendRequest,
        SendRequestUploadEntity sendRequestUpload
) {
}
