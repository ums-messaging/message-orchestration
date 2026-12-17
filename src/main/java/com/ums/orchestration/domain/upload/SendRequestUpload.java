package com.ums.orchestration.domain.upload;

import com.github.f4b6a3.tsid.TsidCreator;

import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendRequestUploadEntity;
import com.ums.orchestration.application.upload.command.SendRequestUploadCreateCommand;
import com.ums.orchestration.common.code.upload.SendRequestUploadStatus;
import com.ums.orchestration.common.code.upload.SendRequestUploadEventType;
import com.ums.orchestration.common.code.upload.SendRequestUploadType;
import com.ums.orchestration.domain.common.exception.SendRequestUploadDomainException;
import com.ums.orchestration.domain.common.exception.code.SendRequestUploadErrorCode;
import com.ums.orchestration.domain.upload.state.SendRequestUploadCreateState;
import com.ums.orchestration.domain.upload.state.SendRequestUploadState;
import lombok.Getter;


import java.time.LocalDateTime;
import java.util.Optional;

@Getter
public class SendRequestUpload {
    private Long id;
    private SendRequestUploadType type;
    private String customerId;
    private String title;
    private String description;
    private String resultMessage;
    private SendRequestUploadState state;
    private SendRequestUploadReport report;
    private FileUploadMetadata fileMetadata;
    private ProvideUrl provideUrl;
    private LocalDateTime createdAt;
    private LocalDateTime providedAt;
    private LocalDateTime requestedAt;
    private LocalDateTime completedAt;

    public static SendRequestUpload of(SendRequestUploadCreateCommand command) {
        return new SendRequestUpload(command);
    }

    public void publishEvent(SendRequestUploadEventType eventType) {
        SendRequestUploadState nextState = this.state.handle(eventType, this);
        this.state = nextState;
    }

    private SendRequestUpload(SendRequestUploadCreateCommand command) {
        this.id = TsidCreator.getTsid().toLong();
        this.type = SendRequestUploadType.valueOf(command.type().code());
        this.customerId = command.customerId();
        this.state = new SendRequestUploadCreateState();
        this.title = command.title();
        this.description = command.description();
    }

    public void assignProvideUrl(ProvideUrl provideUrl) {
        this.provideUrl = provideUrl;
        this.providedAt = LocalDateTime.now();
        publishEvent(SendRequestUploadEventType.PROVIDED_URL);
    }

    public SendRequestUploadEventType requestFileUpload(String objectKey, FileUploadMetadata metadata) {
        if(existsProvideUrl() && currentStateIsWaiting()) {
            if(LocalDateTime.now().isBefore(provideUrl.expiredAt())) {
                this.provideUrl = ProvideUrl.of(objectKey);
                this.fileMetadata = metadata;
                this.requestedAt = LocalDateTime.now();
                publishEvent(SendRequestUploadEventType.FILE_UPLOAD_REQUEST);
                return SendRequestUploadEventType.FILE_UPLOAD_REQUEST;
            }
        }
        publishEvent(SendRequestUploadEventType.EXPIRED_PROVIDE_URL);
        return SendRequestUploadEventType.EXPIRED_PROVIDE_URL;
    }

    public static SendRequestUpload fromEntity(SendRequestUploadEntity entity) {
        return new SendRequestUpload(entity);
    }

    private SendRequestUpload(SendRequestUploadEntity entity) {
        this.id = entity.getId();
        this.type = SendRequestUploadType.valueOf(entity.getType());
        this.customerId = entity.getCustomerId();
        this.title = entity.getTitle();
        this.description = entity.getDescription();
        this.provideUrl = entity.toProviderUrl();
        this.fileMetadata = entity.toFileMetadata();
        this.report = new SendRequestUploadReport(entity.getTotalCount(), entity.getSuccessCount(), entity.getFailCount());
        this.state = entity.toState();
        this.createdAt = entity.getCreatedAt();
        this.providedAt = entity.getProvidedAt();
        this.requestedAt = entity.getRequestedAt();
        this.completedAt = entity.getCompletedAt();
    }

    public SendRequestUploadEntity toEntity() {
        return SendRequestUploadEntity.fromDomain(this);
    }

    public String objectKey() {
        return existsProvideUrl() ? provideUrl.objectKey() : null;
    }
    public String provideUrl() {
        return existsProvideUrl() ? provideUrl.provideUrl() : null;
    }
    public Long fileSize() {
        return existsFileMetadata() ? fileMetadata.fileSize() : 0L;
    }

    public String contentType() {
        return existsFileMetadata() ? fileMetadata.contentType().code() : null;
    }

    private boolean existsProvideUrl() {
        return this.provideUrl != null;
    }
    private boolean existsFileMetadata() {
        return this.fileMetadata != null;
    }
    public LocalDateTime expiredAt() {
        if(provideUrl != null) {
            return provideUrl.expiredAt();
        }
        return null;
    }

    private boolean currentStateIsWaiting() {
        return this.state.currentStateCode() == SendRequestUploadStatus.READY;
    }

    public int totalCount(){
        return Optional.ofNullable(report)
                .map(SendRequestUploadReport::totalCount)
                .orElseGet(()->0);
    }

    public int successCount(){
        return Optional.ofNullable(report)
                .map(SendRequestUploadReport::successCount)
                .orElseGet(()->0);
    }
    public int failCount(){
        return Optional.ofNullable(report)
                .map(SendRequestUploadReport::failCount)
                .orElseGet(()->0);
    }

    public void assignResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }
}
