package com.ums.orchestration.application.requests;

import com.ums.orchestration.application.common.exception.DbProcessException;
import com.ums.orchestration.application.common.exception.SendRequestBusinessException;
import com.ums.orchestration.application.common.exception.code.SendRequestErrorCode;
import com.ums.orchestration.application.requests.command.SendRequestCreateCommand;
import com.ums.orchestration.application.requests.result.SendRequestContext;
import com.ums.orchestration.application.schedule.ScheduleQueryService;
import com.ums.orchestration.application.upload.SendRequestUploadQueryService;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.request.customer.CustomerRequestKey;
import com.ums.orchestration.domain.schedule.Schedule;
import com.ums.orchestration.domain.upload.SendRequestUpload;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SendRequestValidateService {
    private final ScheduleQueryService scheduleQueryService;
    private final SendRequestUploadQueryService uploadQueryService;
    private final SendRequestQueryService queryService;

    @Transactional
    public SendRequestContext findSendRequestContext(SendRequestCreateCommand command, String errorMessage) {
        try {
            CustomerRequestKey key = queryService.findCustomerKey(command.customerId(), command.requestKey());

            SendRequest sendRequest = SendRequest.of(key, command, 0);
            Schedule schedule = scheduleQueryService.findSchedule(command.scheduleId());
            SendRequestUpload sendRequestUpload = uploadQueryService.findSendRequestUpload(command.uploadId());
            return SendRequestContext.of(schedule,sendRequest,  sendRequestUpload);
        } catch (DbProcessException e) {
            throw e;
        }
    }
}
