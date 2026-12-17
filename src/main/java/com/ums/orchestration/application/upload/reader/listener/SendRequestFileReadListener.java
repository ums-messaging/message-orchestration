package com.ums.orchestration.application.upload.reader.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;

import com.ums.orchestration.adaptor.in.queue.paylod.SendTargetRowPayload;
import com.ums.orchestration.application.upload.reader.model.SendRequestUploadReadRow;
import com.ums.orchestration.application.upload.reader.context.SendRequestUploadReadContext;
import com.ums.orchestration.application.upload.reader.command.SendRequestUploadReadCommand;
import com.ums.orchestration.domain.target.SendTargetRequest;
import com.ums.orchestration.domain.target.group.DomainGroup;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Slf4j
public class SendRequestFileReadListener extends AnalysisEventListener<Map<Long, String>> {
    private final Consumer<List<SendTargetRowPayload>> uploader;
    private final SendRequestUploadReadContext context;
    private final Map<String, List<SendRequestUploadReadRow>> groupMap = new HashMap<>();
    private final List<SendRequestUploadReadRow> targetList = new ArrayList<>();
    private final List<SendTargetRowPayload> failedTargetList = new ArrayList<>();
    private Map<Integer, String> headMap;

    private final int batchSize;

    public SendRequestFileReadListener(SendRequestUploadReadCommand command,
                                       SendRequestUploadReadContext context,
                                       Consumer<List<SendTargetRowPayload>> uploader
                                  ) {
        this.context = context;
        this.uploader = uploader;
//        this.batchSize = command.batchSize();
        this.batchSize = 500;
    }


    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        this.headMap = headMap;
    }
    
    @Override
    public void invoke(Map<Long, String> targetData, AnalysisContext context) {
        int rowNo = context.readRowHolder().getRowIndex() + 1;
        SendRequestUploadReadRow row = SendRequestUploadReadRow.of(rowNo, headMap, targetData);
        this.targetList.add(row);
        try {
            if (targetList.size() == this.batchSize) {
                executeWorker();
            }
        } catch (Exception e) {
            processSendTargetError(rowNo, row.getMessageVariable(), e.getMessage());
            this.context.incrementFailCount();
        }
    }

    private void processSendTargetError(int rowNo, Map<String, Object> targetData, String errorMessage) {
        SendTargetRowPayload payload = SendTargetRowPayload.of(rowNo, targetData, errorMessage);
        failedTargetList.add(payload);
        if(failedTargetList.size() == this.batchSize) {
            uploader.accept(failedTargetList);
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        try {
            executeWorker();
            if(!failedTargetList.isEmpty()) {
                this.uploader.accept(failedTargetList);
            }
        } catch (Exception e) {
            List<SendTargetRowPayload> errorList = targetList.stream()
                    .map(row -> SendTargetRowPayload.of(row.rowNo(), row.getMessageVariable(), e.getMessage()))
                    .toList();
            this.uploader.accept(errorList);
            this.context.incrementFailCount(errorList.size());
        }
        finalizeProcessing(context.readRowHolder().getRowIndex());
    }

    private void finalizeProcessing(int lastRow) {
        this.context.setGroupCount(groupMap.size());
        this.context.setTotalCount(lastRow);
        reset();
    }
    private void reset() {
        groupMap.clear();
    }
    private void executeWorker() {
        List<SendTargetRowPayload> targetList = this.targetList.stream()
                .map(r -> this.context.createPayload(r, context.getGroupKey()))
                .toList();
        this.uploader.accept(targetList);
        this.context.incrementSuccessCount(targetList.size());
        this.targetList.clear();
    }
}
