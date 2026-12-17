package com.ums.orchestration.domain.upload;

import com.ums.orchestration.common.code.upload.SendRequestUploadStatus;

import java.util.Optional;

public interface SendRequestUploadRepository {
    SendRequestUpload findById(Long id);
    SendRequestUpload save(SendRequestUpload upload);
    SendRequestUpload findByCustomerIdAndObjectKey(String customerId, String objectkey);
    SendRequestUpload updateStatus(SendRequestUpload findUpload, SendRequestUploadStatus status);
}
