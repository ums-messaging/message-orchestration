package com.ums.orchestration.application.target;

import com.github.f4b6a3.tsid.TsidCreator;
import com.ums.orchestration.application.target.command.SendTargetResultCommand;
import com.ums.orchestration.application.target.result.DomainGroupTargetListResult;
import com.ums.orchestration.domain.target.SendTargetRequest;
import com.ums.orchestration.domain.target.SendTargetRequestRepository;
import com.ums.orchestration.domain.target.SendTargetResultList;
import com.ums.orchestration.domain.target.group.DomainGroup;
import com.ums.orchestration.domain.upload.SendRequestUploadReport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SendTargetRequestUpdateService {
    private final SendTargetRequestRepository repository;

    @Transactional
    public List<DomainGroupTargetListResult> generateGroupIdAndUpdate(Long sendRequestId, String groupKey, Map<Integer, List<SendTargetRequest>> targetListMap) {
        return targetListMap.entrySet().stream()
                .map(entry -> {
                    Long groupId = TsidCreator.getTsid().toLong();
                    DomainGroup group = DomainGroup.of(sendRequestId, groupId, groupKey);
                    repository.updateDomainGroupAndStatus(group, entry.getValue());
                    List<SendTargetRequest> targetList = entry.getValue();
                    return new DomainGroupTargetListResult(group, targetList);
                }).toList();

    }

    @Transactional
    public SendTargetResultList updateResult(Long sendRequestId, List<SendTargetResultCommand> commandList) {

        log.info("update.result.send.request.id = {}", sendRequestId);

        List<String> contacts = commandList.stream().map(SendTargetResultCommand::contact).toList();
        List<SendTargetRequest> findTargetList = repository.findSendTargetBySendRequestIdContactList(sendRequestId, contacts);
        List<SendTargetRequest> updateList = findTargetList.stream()
                .map(target -> {
                    SendTargetResultCommand command = commandList.stream()
                            .filter(cmd -> target.getReceiver().getContact().equals(cmd.contact()))
                            .findFirst()
                            .orElseThrow();
                    target.updateStatusAndSendResult(command);
                    return target;
                }).toList();
        int totalCount = repository.updateSendTargetResult(sendRequestId, updateList);
        return SendTargetResultList.of(totalCount, updateList);
    }

}
