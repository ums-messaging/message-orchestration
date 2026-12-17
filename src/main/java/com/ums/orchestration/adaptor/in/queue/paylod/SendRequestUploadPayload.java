package com.ums.orchestration.adaptor.in.queue.paylod;


import java.util.List;

public record SendRequestUploadPayload(
        Long sendRequestId,
        List<SendTargetRowPayload> targetList
) {
    public static SendRequestUploadPayload of(Long id, List<SendTargetRowPayload> rows) {
        return new SendRequestUploadPayload(id, rows);
    }
}
