package com.ums.orchestration.domain.upload.state;

import com.ums.orchestration.common.code.upload.SendRequestUploadEventType;
import com.ums.orchestration.common.code.upload.SendRequestUploadStatus;
import com.ums.orchestration.domain.common.status.StatusState;
import com.ums.orchestration.domain.upload.SendRequestUpload;

public interface SendRequestUploadState extends StatusState {
    SendRequestUploadState handle(SendRequestUploadEventType eventType, SendRequestUpload sendRequestUpload);
    SendRequestUploadStatus currentStateCode();
}
