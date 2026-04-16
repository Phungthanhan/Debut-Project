package org.example.goalinproject.disc.test.service;

import com.microsoft.playwright.*;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import com.microsoft.playwright.options.Margin;

import java.util.concurrent.Semaphore;
import java.util.List;

@Service
public class PdfGenerationService {

    private Playwright playwright;
    private Browser browser;

    // Kỹ thuật rất tốt: Chỉ cho phép 2 người in cùng lúc để bảo vệ RAM 2GB
    private final Semaphore semaphore = new Semaphore(2, true);

    // ĐÃ XÓA @PostConstruct VÀ THAY BẰNG LAZY INIT
    // Hàm này đảm bảo chỉ khởi động browser 1 lần duy nhất khi có request đầu tiên gọi tới
    private synchronized Browser getBrowser() {
        if (this.browser == null) {
            System.out.println("Dang khoi dong Playwright Browser (Lazy Init)...");
            this.playwright = Playwright.create();

            // Đã bổ sung thêm 2 flags tối ưu cho môi trường RAM yếu và máy Mac/Linux
            this.browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                    .setHeadless(true)
                    .setChannel("chrome") // <--- THÊM DÒNG NÀY (Bắt buộc phải có sẵn Chrome trên máy)
                    .setArgs(List.of("--no-sandbox", "--disable-dev-shm-usage"))
            );
            System.out.println("Playwright Browser san sang!");
        }
        return this.browser;
    }

    public byte[] generatePdfFromHtml(String htmlContent) {
        try {
            // 1. Xin vé (Block nếu đang full 2 người)
            semaphore.acquire();

            // 2. Lấy Browser (Nếu chưa bật thì nó sẽ tự bật ở đây)
            Browser currentBrowser = getBrowser();

            try (Page page = currentBrowser.newPage()) {
                page.setContent(htmlContent);

                // In ra PDF
                return page.pdf(new Page.PdfOptions()
                        .setFormat("A4")
                        .setPrintBackground(true)
                        .setMargin(new Margin().setTop("20px").setBottom("20px").setLeft("20px").setRight("20px"))
                );
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Lỗi chờ in PDF", e);
        } finally {
            // 3. Trả vé lại cho người khác dùng
            semaphore.release();
        }
    }

    @PreDestroy
    public void close() {
        System.out.println("Tắt Server: Đang dọn dẹp Playwright...");
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }
}