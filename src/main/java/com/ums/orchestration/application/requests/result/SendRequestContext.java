package com.ums.orchestration.application.requests.result;


import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.schedule.Schedule;
import com.ums.orchestration.domain.upload.SendRequestUpload;

public record SendRequestContext(
        Schedule schedule,
        SendRequest sendRequest,
        SendRequestUpload sendRequestUpload
) {
    public static SendRequestContext of(Schedule schedule, SendRequest sendRequest, SendRequestUpload sendRequestUpload) {
        return new SendRequestContext(
                schedule, sendRequest, sendRequestUpload
        );
    }
    public static SendRequestContext of(Schedule schedule, SendRequest sendRequest) {
        return new SendRequestContext(
                schedule, sendRequest, null
        );
    }
    public static SendRequestContext of(Schedule schedule, SendRequestUpload sendRequestUpload) {
        return new SendRequestContext(
                schedule, null, sendRequestUpload);
    }
}
