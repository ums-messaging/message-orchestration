package com.ums.orchestration.adaptor.out.storage;

import com.ums.orchestration.common.code.FileStorageType;

import java.io.InputStream;

public interface FileRepository {
    boolean supports(FileStorageType storageType);
    InputStream getFileContent(String key);
}
