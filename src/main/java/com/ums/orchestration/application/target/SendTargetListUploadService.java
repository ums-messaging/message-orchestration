package com.ums.orchestration.application.target;

import com.ums.orchestration.application.target.result.SendTargetUploadResult;
import com.ums.orchestration.domain.target.SendTargetRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Slf4j
@Component
@RequiredArgsConstructor
public class SendTargetListUploadService {
    private final SendTargetRequestCreateService targetService;

    public SendTargetUploadResult upload(Long sendRequestId, String customerKey, List<SendTargetRequest> targetList) {
        try {
            List<SendTargetRequest> savedTargetList = targetService.saveTargetList(sendRequestId, targetList);
            return SendTargetUploadResult.successOf(customerKey, savedTargetList);
        } catch (DataIntegrityViolationException e) {
            e.printStackTrace();
            return targetService.saveTarget(sendRequestId, targetList, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return SendTargetUploadResult.failOf(targetList, e.getMessage());
        }
    }
}