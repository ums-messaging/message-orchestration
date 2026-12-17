package com.ums.orchestration.adaptor.in.rest.requests;


import com.ums.orchestration.adaptor.in.config.SendRequestConfigProvider;
import com.ums.orchestration.adaptor.in.rest.exception.model.ApiResponse;
import com.ums.orchestration.adaptor.in.rest.requests.request.SendRequestCreateRequest;
import com.ums.orchestration.adaptor.in.rest.requests.response.SendRequestCreateResponse;
import com.ums.orchestration.adaptor.in.rest.requests.response.SendRequestRequestResponse;
import com.ums.orchestration.application.common.mapper.EnumMapperFactory;
import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import com.ums.orchestration.application.requests.SendRequestValidateService;
import com.ums.orchestration.application.requests.SendRequestService;
import com.ums.orchestration.application.requests.SendRequestRequestService;
import com.ums.orchestration.application.requests.async.publisher.SendRequestUploadEventPublisher;
import com.ums.orchestration.application.requests.command.SendRequestCreateCommand;
import com.ums.orchestration.application.requests.model.SendRequestCreateResult;
import com.ums.orchestration.application.requests.result.SendRequestContext;
import com.ums.orchestration.common.code.request.CommonCode;
import com.ums.orchestration.common.code.api.ApiResponseCode;
import com.ums.orchestration.domain.request.SendRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Profile("api")
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/v1/send-requests")
public class SendRequestController {
    private final SendRequestValidateService queryService;
    private final SendRequestConfigProvider provider;
    private final EnumMapperFactory factory;
    private final SendRequestService createService;
    private final SendRequestRequestService requestService;
        private final SendRequestUploadEventPublisher publisher;


    @PostMapping
    public ResponseEntity<ApiResponse<SendRequestCreateResponse>> create(@RequestHeader("X-CUSTOMER-ID") final String customerId,
                                                                          @RequestBody final SendRequestCreateRequest request) {
        EnumMapperValue channelType = factory.findEnumMapperValue(CommonCode.CHANNEL_TYPE, request.channel());
        SendRequestCreateCommand command = request.toCommand(channelType, customerId, provider.loadConfig());
        long startMs = System.currentTimeMillis();
        SendRequestCreateResult result = createService.create(command);
        log.info("transaction.time = {}", System.currentTimeMillis() - startMs);
        SendRequestCreateResponse response = SendRequestCreateResponse.of(result);
        return ResponseEntity.ok(ApiResponse.of(ApiResponseCode.SUCCESS, response));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<SendRequestRequestResponse>> request(@RequestHeader("X-CUSTOMER-ID") final String customerId,
                                                                           @PathVariable("id") Long id ) {
        SendRequest request = requestService.request(id);
        SendRequestRequestResponse response = SendRequestRequestResponse.of(request);
        return ResponseEntity.ok(ApiResponse.of(ApiResponseCode.SUCCESS, response));
    }
}
