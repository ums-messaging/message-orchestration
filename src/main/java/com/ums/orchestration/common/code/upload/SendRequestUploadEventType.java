package com.ums.orchestration.common.code.upload;

import com.ums.orchestration.domain.common.status.StatusStateEvent;

public enum SendRequestUploadEventType implements StatusStateEvent {
    PROVIDED_URL {
        public SendRequestUploadStatus transferToState() {
            return SendRequestUploadStatus.READY;
        }
    },
    EXPIRED_PROVIDE_URL {
        public SendRequestUploadStatus transferToState() {
            return SendRequestUploadStatus.CREATE;
        }
    },
    FILE_UPLOAD_REQUEST {
        public SendRequestUploadStatus transferToState() {
            return SendRequestUploadStatus.REQUEST;
        }
    },
    FILE_UPLOAD_RETRY_REQUEST {
        public SendRequestUploadStatus transferToState() {
            return SendRequestUploadStatus.REQUEST;
        }
    },
    TEMPORARY_ERROR {
        public SendRequestUploadStatus transferToState() {
            return SendRequestUploadStatus.PENDING;
        }
    },
    COMPLETED_SEND_REQUEST_UPLOAD {
        public SendRequestUploadStatus transferToState() {
            return SendRequestUploadStatus.COMPLETE;
        }
    };

    @Override
    public SendRequestUploadStatus transferToState() {
        return this.transferToState();
    }

    @Override
    public String eventCode() {
        return this.name();
    }
}