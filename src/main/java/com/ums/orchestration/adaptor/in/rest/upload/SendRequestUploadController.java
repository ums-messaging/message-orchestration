package com.ums.orchestration.adaptor.in.rest.upload;

import com.ums.orchestration.adaptor.in.rest.exception.model.ApiResponse;
import com.ums.orchestration.adaptor.in.rest.upload.request.SendRequestUploadCreateRequest;
import com.ums.orchestration.adaptor.in.rest.upload.response.SendRequestUploadResponse;
import com.ums.orchestration.application.common.mapper.EnumMapperFactory;
import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import com.ums.orchestration.application.upload.SendRequestUploadRequestService;
import com.ums.orchestration.application.upload.SendRequestUploadService;

import com.ums.orchestration.application.upload.command.SendRequestUploadCreateCommand;
import com.ums.orchestration.application.upload.event.SendRequestUploadEventFactory;
import com.ums.orchestration.application.upload.result.SendRequestUploadRequestResult;
import com.ums.orchestration.application.upload.result.SendRequestUploadSaveResult;
import com.ums.orchestration.common.code.api.ApiResponseCode;
import com.ums.orchestration.common.code.upload.SendRequestUploadCode;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Profile("api")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/send-requests/upload")
public class SendRequestUploadController {
    private final EnumMapperFactory factory;
    private final SendRequestUploadService createService;
    private final SendRequestUploadRequestService requestService;

    @PostMapping
    public ResponseEntity<ApiResponse<SendRequestUploadResponse>> create(@RequestHeader("X-CUSTOMER-ID") final String customerId,
                                                                         @RequestBody final SendRequestUploadCreateRequest request) {
        EnumMapperValue uploadType = factory.findEnumMapperValue(SendRequestUploadCode.UPLOAD_TYPE, request.type());
        SendRequestUploadCreateCommand command = SendRequestUploadCreateCommand.of(uploadType, customerId, request);

        SendRequestUploadSaveResult result = createService.create(command);
        SendRequestUploadResponse response = SendRequestUploadResponse.of(result);

        return ResponseEntity.ok(ApiResponse.of(ApiResponseCode.SUCCESS, response));
    }

    @PatchMapping("/file/{id}")
    public ResponseEntity<ApiResponse> fileRequest(@RequestHeader("X-CUSTOMER-ID") final String customerId, @PathVariable("id") final Long id) {
        SendRequestUploadRequestResult result = requestService.request(id);
        return ResponseEntity.ok(ApiResponse.of(ApiResponseCode.SUCCESS, result));
    }
}
