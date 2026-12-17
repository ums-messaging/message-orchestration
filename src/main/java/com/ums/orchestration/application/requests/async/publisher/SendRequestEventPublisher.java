package com.ums.orchestration.application.requests.async.publisher;
import com.ums.orchestration.adaptor.in.config.SendRequestUploadConfigProvider;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.DomainGroupListQuery;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.DomainGroupResult;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.SendTargetGroupResult;
import com.ums.orchestration.application.requests.async.SendRequestedEvent;
import com.ums.orchestration.application.target.SendTargetRequestUpdateService;
import com.ums.orchestration.application.target.result.DomainGroupTargetListResult;
import com.ums.orchestration.application.upload.config.SendRequestUploadConfig;
import com.ums.orchestration.common.code.process.SendRequestProcessEventType;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.target.SendTargetRequest;
import com.ums.orchestration.domain.target.SendTargetRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class SendRequestEventPublisher {
    private final SendRequestUploadConfigProvider provider;
    private final SendTargetRequestUpdateService updateService;
    private final SendTargetRequestRepository repository;
    private final ApplicationEventPublisher publisher;

    public void publish(SendRequest sendRequest) {
        SendRequestUploadConfig config = provider.load();

        List<DomainGroupResult> resultList = repository.findDomainGroupListBySendRequestId(sendRequest.getId(), config.batchSize());
        for (DomainGroupResult result : resultList) {
            DomainGroupListQuery query = DomainGroupListQuery.of(result, config.batchSize(), sendRequest.getPartitionSize());
            Long lastId = null;

            while(true) {
                SendTargetGroupResult findResultList = repository.findTargetListByGroupKey(query, lastId);
                Map<Integer, List<SendTargetRequest>> targetListMap = findResultList.targetListMap();
                if(targetListMap.isEmpty()) {
                    break;
                }
                List<DomainGroupTargetListResult> updateList = updateService.generateGroupIdAndUpdate(sendRequest.getId(), result.groupKey(), targetListMap);
                SendRequestedEvent event = SendRequestedEvent.of(SendRequestProcessEventType.SEND_GROUP_REQUEST,
                        sendRequest, updateList);
                publisher.publishEvent(event);
                lastId = findResultList.lastId();
            }
        }
    }
}
