package org.example.goalinproject.disc.test.service;

import com.microsoft.playwright.*;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import com.microsoft.playwright.options.Margin;
import java.nio.file.Paths;
import java.util.concurrent.Semaphore;

@Service
public class PdfGenerationService {

    private Playwright playwright;
    private Browser browser;

    // QUAN TRỌNG: Chỉ cho phép 2 người in cùng lúc để bảo vệ RAM 2GB
    private final Semaphore semaphore = new Semaphore(2, true);

    @PostConstruct
    public void init() {
        // Khởi động Chromium 1 lần duy nhất khi Server bật
        System.out.println("Dang khoi dong Playwright Browser...");
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
        System.out.println("Playwright Browser san sang!");
    }

    public byte[] generatePdfFromHtml(String htmlContent) {
        try {
            // 1. Xin vé (Block nếu đang full)
            semaphore.acquire();

            try (Page page = browser.newPage()) {
                page.setContent(htmlContent);

                // In ra PDF
                return page.pdf(new Page.PdfOptions()
                        .setFormat("A4")
                        .setPrintBackground(true)
                        // SỬA TẠI ĐÂY: Dùng new Margin() thay vì new Page.PdfOptions.Margin()
                        .setMargin(new Margin().setTop("20px").setBottom("20px").setLeft("20px").setRight("20px"))
                );
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Lỗi chờ in PDF", e);
        } finally {
            semaphore.release();
        }
    }

    @PreDestroy
    public void close() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }
}