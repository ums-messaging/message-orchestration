package com.ums.orchestration.application.upload.reader.context;

import com.ums.orchestration.adaptor.in.queue.paylod.SendTargetRowPayload;
import com.ums.orchestration.adaptor.out.api.message.request.ChannelSendRequest;
import com.ums.orchestration.application.upload.reader.model.SendRequestUploadReadRow;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;


@ToString
@Slf4j
@Getter(AccessLevel.PUBLIC)
public abstract class SendRequestUploadReadContext {
    private final Long requestId;
    private final String groupKey;
    private final Integer partitionSize;

    private int groupCount = 0;
    private int totalCount = 0;
    private int successCount = 0;
    private int failCount = 0;

    public SendRequestUploadReadContext(ChannelSendRequest request,
                                        String groupKey,
                                        int partitionSize
    ) {
        this.requestId = request.requestId();
        this.groupKey = groupKey;
        this.partitionSize = partitionSize;
    }

    public void incrementSuccessCount(int successCount) {
        this.successCount += successCount;
    }

    public void incrementFailCount(int failCount) {
        this.failCount += failCount;
    }
    public void incrementFailCount() {
        this.failCount++;
    }
    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }
    public void setGroupCount(int groupCount) {
        this.groupCount = groupCount;
    }
    public abstract SendTargetRowPayload createPayload(SendRequestUploadReadRow row, String groupKey) ;

    public void incrementGroupCount(int groupCount) {
        this.groupCount +=groupCount;
    }
}
