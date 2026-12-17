package com.ums.orchestration.adaptor.in.queue;


import com.ums.orchestration.adaptor.out.persistance.querydsl.SendRequestWithUploadQueryDto;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.upload.SendRequestUpload;

public record SendRequestUploadResult(
        SendRequest sendRequest,
        int totalCount,
        int successCount
) {

    public static SendRequestUploadResult of(SendRequestWithUploadQueryDto queryDto) {
        SendRequestUpload sendRequestUpload = queryDto.sendRequestUpload().toDomain();
        return new SendRequestUploadResult(
                queryDto.sendRequest().toDomain(),
                sendRequestUpload.totalCount(),
                sendRequestUpload.successCount()
        );
    }
}
