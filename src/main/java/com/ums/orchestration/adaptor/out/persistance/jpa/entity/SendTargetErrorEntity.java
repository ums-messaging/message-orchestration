package com.ums.orchestration.adaptor.out.persistance.jpa.entity;

import com.ums.orchestration.domain.target.SendTargetError;
import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Table(name = "send_target_error")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SendTargetErrorEntity  {
    @Id
    @Tsid
    private Long id;
    private Long targetId;
    private String errorType;
    @Column(name = "error_message", length = 2000)
    private String errorMessage;
    private Long groupId;
    private String payload;

    @ManyToOne
    @JoinColumn(name = "send_request_id")
    private SendRequestEntity sendRequest;
    private LocalDateTime createdAt;

    public static SendTargetErrorEntity fromDomain(SendTargetError domain) {
        SendTargetErrorEntity entity = new SendTargetErrorEntity(domain);
        return entity;
    }
    private SendTargetErrorEntity(SendTargetError domain) {
        this.id = domain.getId();
        this.groupId = domain.getGroupId();
        this.errorType = domain.getErrorType().name();
        this.errorMessage = domain.getErrorMessage();
        this.targetId = domain.getTargetId();
        this.payload = domain.getPayload();
    }
}
