package com.ums.orchestration.application.upload.command;

import com.ums.orchestration.adaptor.in.rest.upload.request.SendRequestUploadCreateRequest;
import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import com.ums.orchestration.common.code.upload.SendRequestUploadType;

public record SendRequestUploadCreateCommand(
        SendRequestUploadType type,
        String uploadKey,
        String customerId,
        String title,
        String description
) {
    public static SendRequestUploadCreateCommand of(EnumMapperValue type, String customerId,
                                                    SendRequestUploadCreateRequest request) {
        return new SendRequestUploadCreateCommand(
                SendRequestUploadType.valueOf(type.code()),
                request.uploadKey(),
                customerId,
                request.title(),
                request.description()
        );
    }
}
