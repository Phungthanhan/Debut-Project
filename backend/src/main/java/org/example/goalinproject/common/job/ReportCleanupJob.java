package org.example.goalinproject.common.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.stream.Stream;

@Slf4j
@Component
public class ReportCleanupJob {

    // Lấy đường dẫn từ file config (giống bên Service)
    @Value("${app.disc.report-path:./data/reports/}")
    private String storageDir;

    // Cấu hình thời gian giữ file (90 ngày)
    private static final int RETENTION_DAYS = 90;

    /**
     * Cron Expression: "0 0 3 * * SUN"
     * Ý nghĩa: Chạy vào lúc 03:00:00 sáng, vào ngày Chủ Nhật hàng tuần.
     */
    @Scheduled(cron = "0 0 3 * * SUN")
    public void cleanOldReports() {
        log.info("--- BẮT ĐẦU JOB DỌN DẸP BÁO CÁO CŨ ---");

        Path dirPath = Paths.get(storageDir);

        // Nếu thư mục chưa tồn tại thì thôi
        if (!Files.exists(dirPath)) {
            log.info("Thư mục báo cáo chưa tồn tại, bỏ qua.");
            return;
        }

        // Tính mốc thời gian (Hiện tại - 90 ngày)
        Instant cutoffDate = Instant.now().minus(RETENTION_DAYS, ChronoUnit.DAYS);

        try (Stream<Path> files = Files.list(dirPath)) {
            files.forEach(file -> {
                try {
                    // Lấy thuộc tính file để xem ngày tạo
                    BasicFileAttributes attrs = Files.readAttributes(file, BasicFileAttributes.class);
                    Instant fileTime = attrs.creationTime().toInstant();

                    // Nếu file cũ hơn mốc 90 ngày
                    if (fileTime.isBefore(cutoffDate)) {
                        Files.delete(file);
                        log.info("Đã xóa file cũ: {}", file.getFileName());
                    }
                } catch (IOException e) {
                    log.error("Lỗi khi xóa file {}: {}", file.getFileName(), e.getMessage());
                }
            });
        } catch (IOException e) {
            log.error("Lỗi khi quét thư mục báo cáo: {}", e.getMessage());
        }

        log.info("--- KẾT THÚC JOB DỌN DẸP ---");
    }
}
