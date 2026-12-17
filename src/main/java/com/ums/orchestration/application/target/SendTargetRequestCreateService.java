package com.ums.orchestration.application.target;

import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.SendTargetRequestQueryRepository;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.TargetDuplicatedQuery;
import com.ums.orchestration.application.common.exception.SendTargetRequestException;
import com.ums.orchestration.application.common.exception.code.SendTargetRequestErrorCode;
import com.ums.orchestration.application.target.result.SendTargetUploadResult;
import com.ums.orchestration.common.code.target.SendTargetErrorTypeCode;
import com.ums.orchestration.domain.target.SendTargetError;
import com.ums.orchestration.domain.target.SendTargetRequest;
import com.ums.orchestration.domain.target.SendTargetRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SendTargetRequestCreateService {
    private final SendTargetRequestRepository repository;
    private final SendTargetRequestQueryRepository queryRepository;

//    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Transactional
    public List<SendTargetRequest> saveTargetList(Long sendRequestId, List<SendTargetRequest> targetList) {
        try {
            return repository.saveAll(sendRequestId, targetList);
        } catch (DataIntegrityViolationException e) {
            throw e;
        } catch (Exception e) {
            log.error("error = {}", e.getMessage());
            throw SendTargetRequestException.of(SendTargetRequestErrorCode.SEND_TARGET_LIST_SAVE_FAIL, e.getMessage());
        }
    }

    @Transactional
    public SendTargetUploadResult saveTarget(Long sendRequestId, List<SendTargetRequest> targetList, String resultMessage) {
        TargetDuplicatedQuery query = TargetDuplicatedQuery.of(sendRequestId, targetList);
        List<SendTargetRequest> queryResults = queryRepository.findByTargetKeysAndContacts(query);
        if(queryResults.size() > 0) {
            List<SendTargetRequest> savedList = targetList.stream()
                    .filter(v -> !isDuplicated(v, queryResults))
                    .toList();
            List<SendTargetError> errorList = targetList.stream()
                    .filter(v -> isDuplicated(v, queryResults))
                    .map(v -> SendTargetError.of(v, SendTargetErrorTypeCode.DUPLICATED_KEY, ""))
                    .toList();
            List<SendTargetRequest> saved = repository.saveAll(sendRequestId, savedList);
            return new SendTargetUploadResult("SUCCESS", "SUCCESS", saved, errorList);
        } else {
            return SendTargetUploadResult.failOf(targetList, resultMessage);
        }
    }

    private boolean isDuplicated(SendTargetRequest target, List<SendTargetRequest> results) {
        List<Boolean> exists = results.stream()
                .map(v -> isDuplicated(target, v))
                .toList();
        return exists.size() > 0;
    }

    private boolean isDuplicated(SendTargetRequest target, SendTargetRequest result) {
        boolean exits = existTargetKey(target, result) || existsEmail(target, result);
        return exits;
    }

    private boolean existsEmail(SendTargetRequest target, SendTargetRequest result) {
        return target.getReceiver().getContact().equals(result.getReceiver().getContact());
    }

    private boolean existTargetKey(SendTargetRequest target, SendTargetRequest result) {
        return target.getReceiver().getTargetKey().equals(result.getReceiver().getTargetKey());
    }
}
