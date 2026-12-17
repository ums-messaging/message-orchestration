package com.ums.orchestration.common.code.upload;

import com.ums.orchestration.domain.common.status.StatusFactory;
import com.ums.orchestration.domain.request.state.SendRequestUploadErrorState;
import com.ums.orchestration.domain.upload.state.*;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum SendRequestUploadStatus implements StatusFactory {
    CREATE {
        @Override
        public SendRequestUploadState createStatus() {
            return new SendRequestUploadCreateState();
        }
    },
    READY {
        @Override
        public SendRequestUploadState createStatus() {
            return new SendRequestUploadReadyState();
        }
    },
    REQUEST {
        @Override
        public SendRequestUploadState createStatus() {
            return new SendRequestUploadRequestState();
        }
    },
    PENDING {
        @Override
        public SendRequestUploadState createStatus() {
            return new SendRequestUploadPendingState();
        }
    },
    COMPLETE {
        @Override
        public SendRequestUploadState createStatus() {
            return new SendRequestUploadCompleteState();
        }
    };


    @Override
    public SendRequestUploadState createStatus() {
        return this.createStatus();
    }
}
