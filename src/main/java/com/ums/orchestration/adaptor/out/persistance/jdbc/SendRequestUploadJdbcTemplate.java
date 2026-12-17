package com.ums.orchestration.adaptor.out.persistance.jdbc;

import com.ums.orchestration.common.code.upload.SendRequestUploadStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class SendRequestUploadJdbcTemplate {
    private final JdbcTemplate jdbcTemplate;

    public int updateStatus(Long uploadId, SendRequestUploadStatus status, String resultMessage) {
        String sql = """
                    update send_request_upload
                    set status = ?,
                        result_message = ?
                    where id = ?
                """;
        return jdbcTemplate.update(sql, ps -> {
            int i = 1;
            ps.setString(i++, status.name());
            ps.setString(i++, resultMessage);
            ps.setLong(i++, uploadId);
        });
    }
}
