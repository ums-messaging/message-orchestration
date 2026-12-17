package com.ums.orchestration.application.requests.result;


import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.schedule.Schedule;
import com.ums.orchestration.domain.upload.SendRequestUpload;

public record SendRequestQueryResult(
        Schedule schedule,
        SendRequest sendRequest,
        SendRequestUpload sendRequestUpload
) {

    public static SendRequestQueryResult of(Schedule schedule, SendRequest sendRequest, SendRequestUpload sendRequestUpload) {
        return new SendRequestQueryResult(
                schedule, sendRequest, sendRequestUpload
        );
    }
}
