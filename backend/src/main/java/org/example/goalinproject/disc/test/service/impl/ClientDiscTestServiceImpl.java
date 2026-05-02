package org.example.goalinproject.disc.test.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.api.client.util.Value;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.media.service.FileStorageService;
import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.payload.NotificationPayloads;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.disc.admin.dto.response.SubmitTestResponse;
import org.example.goalinproject.disc.enums.*;
import org.example.goalinproject.disc.test.dto.ai.UndergraduateReportContent;
import org.example.goalinproject.disc.test.dto.request.AdminUpdateReportRequest;
import org.example.goalinproject.disc.test.dto.request.CreateSessionRequest;
import org.example.goalinproject.disc.test.dto.request.SyncDraftRequest;
import org.example.goalinproject.disc.test.dto.response.*;
import org.example.goalinproject.disc.test.mapper.DiscTestMapper;
import org.example.goalinproject.disc.test.service.ClientDiscTestService;
import org.example.goalinproject.disc.test.service.DiscAiGenerationService;
import org.example.goalinproject.disc.test.service.PdfGenerationService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.user.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.goalinproject.disc.test.dto.ai.StudentReportContent;
import org.example.goalinproject.disc.test.dto.ai.ProfessionalReportContent;
import org.thymeleaf.TemplateEngine;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;
import org.thymeleaf.context.Context;

import java.util.LinkedHashMap;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service("clientDiscTestServiceImpl")
@RequiredArgsConstructor // Lombok constructor injection
public class ClientDiscTestServiceImpl implements ClientDiscTestService {

    private final DiscTestRepository discTestRepository;
    private final DiscQuestionRepository discQuestionRepository;
    private final DiscTestAttemptRepository discTestAttemptRepository;
    private final UserService userService;
    private final ObjectMapper objectMapper;
    private final DiscOptionRepository discOptionRepository;
    private final DiscAnswerRepository discAnswerRepository;
    private final DiscDetailedReportRepository reportRepository;
    private final PdfGenerationService pdfGenerationService;
    private final NotificationFacadeService notificationFacadeService;
    private final DiscScoringRuleRepository discScoringRuleRepository;
    private final DiscTestMapper discTestMapper;
    private final TemplateEngine templateEngine;
    private final StudentProfileRepository studentProfileRepository;
    private final FileStorageService fileStorageService;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    @Override
    public List<DiscTemplateResponse> getAvailableTemplates() {
        // 1. Định nghĩa điều kiện "Khả dụng"
        // Lấy các bài Public (Open) và Nội bộ (Internal)
        List<AccessLevel> allowedLevels = Arrays.asList(AccessLevel.OPEN);

        // 2. Gọi Repo lấy dữ liệu
        List<DiscTest> tests = discTestRepository.findAvailableTests(allowedLevels);

        // 3. Map từ Entity -> DTO
        return tests.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // Helper function để map dữ liệu
    private DiscTemplateResponse mapToDTO(DiscTest entity) {
        // 1. Tái sử dụng logic đếm câu hỏi giống hệt trang Detail
        int realQuestionCount = discQuestionRepository.countByDiscTestIdAndStatus(entity.getId(), DiscQuestionStatus.ACTIVE);
        int estimatedDuration = (int) Math.ceil((realQuestionCount * 0.5) + 1);

        return DiscTemplateResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .price(entity.getPrice() != null ? entity.getPrice() : BigDecimal.ZERO)
                .targetType(entity.getTargetType().name())
                // 2. Bổ sung thêm 2 trường này vào DTO trả về
                .totalQuestions(realQuestionCount)
                .estimatedDuration(estimatedDuration)
                .build();
    }

    @Override
    public DiscTemplateDetailResponse getTemplateDetail(Long id) {
        // 1. Tìm bài test trong DB (phải active & published)
        System.out.println("id la" + id);
        DiscTest test = discTestRepository.findAvailableTestById(id)
                .orElseThrow(() -> new RuntimeException("Bài test không tồn tại hoặc đã bị khóa"));
        // Note: Bạn nên thay RuntimeException bằng Custom Exception (vd: ResourceNotFound)

        // 2. Logic tính toán số liệu (Thay vì lưu cứng trong DB)

        // Cách 1: Đếm thật từ bảng câu hỏi (Chính xác nhất)
        int realQuestionCount = discQuestionRepository.countByDiscTestIdAndStatus(id, DiscQuestionStatus.ACTIVE);

        // Logic thời gian: Giả sử trung bình 30 giây/câu
        // Nếu 28 câu -> 14 phút -> Làm tròn lên 15 phút
        int estimatedDuration = (int) Math.ceil((realQuestionCount * 0.5) + 1);

        // 3. Map sang DTO trả về
        return DiscTemplateDetailResponse.builder()
                .id(test.getId())
                .title(test.getTitle())
                .description(test.getDescription())
                .price(test.getPrice() != null ? test.getPrice() : BigDecimal.ZERO)
                .totalQuestions(realQuestionCount)
                .estimatedDurationMinutes(estimatedDuration)
                .build();
    }

    @Override
    @Transactional
    public DiscSessionResponse createSession(Long userId, CreateSessionRequest request) {
        // 1. Tìm bài Test
        DiscTest template = discTestRepository.findById(request.getTemplateId())
                .orElseThrow(() -> new RuntimeException("Bài test không tồn tại"));

        // Check status (bắt buộc phải published)
        if (template.getStatus() != DiscTestStatus.PUBLISHED) {
            throw new RuntimeException("Bài test này hiện không khả dụng.");
        }

        // 2. Lấy User
        User user = userService.findById(userId);

        // 3. LOGIC CHECK TOKEN (Private Link)
        // Token ở đây chỉ dùng để verify xem user có ĐÚNG là đang vào bài test private này không
        if (request.getInviteToken() != null && !request.getInviteToken().isEmpty()) {
            // Nếu gửi lên token mà không khớp với token trong DB -> Chặn
            if (!request.getInviteToken().equals(template.getShareToken())) {
                throw new RuntimeException("Mã mời không hợp lệ cho bài test này.");
            }
        }
        // Nếu bài test là private_link mà KHÔNG gửi token lên -> Chặn (Tuỳ logic, thường là chặn ở bước validateInviteToken rồi)


        // 4. LOGIC QUYỀN LỢI (Entitlement) - SỬA LẠI THEO YÊU CẦU MỚI
        boolean isEntitledToFullReport = false;

        // CHỈ KHI GIÁ = 0 THÌ MỚI ĐƯỢC FULL REPORT NGAY LẬP TỨC
        if (template.getPrice() != null && template.getPrice().compareTo(BigDecimal.ZERO) == 0) {
            isEntitledToFullReport = true;
        }

        // --- [LOGIC MỚI CHO INTERNAL] ---
        // Nếu bài test là INTERNAL -> Luôn luôn được FULL (bất chấp giá tiền)
        if (template.getAccessLevel() == AccessLevel.INTERNAL) {
            isEntitledToFullReport = true;
        }

        // 5. Khởi tạo Session
        DiscTestAttempt attempt = new DiscTestAttempt();
        attempt.setDiscTest(discTestRepository.findById(template.getId()).orElse(null));
        attempt.setUserId(user.getId());
        attempt.setStatus(DiscAttemptStatus.DRAFT);

        // Set mức độ kết quả
        if (isEntitledToFullReport) {
            attempt.setResultLevel(DiscResultLevel.FULL);
        } else {
            // Dù có token nhưng giá > 0 thì vẫn chỉ là Basic
            attempt.setResultLevel(DiscResultLevel.BASIC);
        }

        attempt.setCreatedAt(LocalDateTime.now());
        attempt.setUpdatedAt(LocalDateTime.now());

        attempt = discTestAttemptRepository.save(attempt);

        return DiscSessionResponse.builder()
                .sessionId(attempt.getId())
                .status(attempt.getStatus().toString())
                .startedAt(attempt.getCreatedAt())
                .build();
    }

    @Override
    public DiscSessionResponse getSessionDetail(Long userId, Long sessionId) {
        // 1. Tìm Session trong DB
        DiscTestAttempt attempt = discTestAttemptRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session không tồn tại"));
        // Nên dùng: new AppException(ErrorCode.SESSION_NOT_FOUND)

        // 2. CHECK BẢO MẬT: User đang login có phải chủ nhân bài test không?
        // Lưu ý: attempt.getUser() lấy ra entity User, cần .getId() để so sánh
        if (!attempt.getUserId().equals(userId)) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        // 3. Map sang DTO
        return DiscSessionResponse.builder()
                .sessionId(attempt.getId())
                .status(attempt.getStatus().toString().toLowerCase()) // draft / submitted
                .startedAt(attempt.getCreatedAt())
                .lastUpdatedAt(attempt.getUpdatedAt())
                .draftData(attempt.getDraftData())
                .build();
    }

    @Override
    public List<DiscQuestionResponse> getQuestionsBySession(Long userId, Long sessionId) {
        // 1. Lấy Session và Validate chủ sở hữu
        DiscTestAttempt attempt = discTestAttemptRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session không tồn tại"));

        if (!attempt.getUserId().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền truy cập session này");
        }

        // 2. Lấy ID bài test
        Long testId = attempt.getDiscTest().getId();

        // 3. Lấy danh sách câu hỏi từ DB (Đã fetch sẵn options)
        List<DiscQuestion> questions = discQuestionRepository.findAllByTestIdAndActive(testId);

        // 4. Map Entity -> DTO
        return questions.stream().map(q -> DiscQuestionResponse.builder()
                .id(q.getId())
                .content(q.getContent())
                .orderIndex(q.getOrderIndex())
                .options(q.getOptions().stream() // Map Options
                        .map(opt -> DiscOptionResponse.builder()
                                .id(opt.getId())
                                .content(opt.getContent())
                                .build())
                        .collect(Collectors.toList()))
                .build()
        ).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void syncDraft(Long userId, Long sessionId, SyncDraftRequest request) {
        // 1. Tìm & Validate (Giữ nguyên)
        DiscTestAttempt attempt = discTestAttemptRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session không tồn tại"));

        if (!attempt.getUserId().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền cập nhật session này");
        }

        if (!attempt.getStatus().equals(DiscAttemptStatus.DRAFT)) {
            throw new RuntimeException("Bài test đã nộp, không thể lưu nháp");
        }

        // 2. Xử lý lưu dữ liệu (KHÁC BIỆT Ở ĐÂY)
        try {
            // Cách 1: Chuyển đổi DTO (SyncDraftRequest) sang Map bằng ObjectMapper
            // Kết quả sẽ là Map dạng: { "answers": [ {..}, {..} ] }
            Map<String, Object> mapData = objectMapper.convertValue(request, new TypeReference<Map<String, Object>>() {});

            attempt.setDraftData(mapData); // Hibernate sẽ tự lo việc biến Map này thành JSONB
            attempt.setUpdatedAt(LocalDateTime.now());

            discTestAttemptRepository.save(attempt);

        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi chuyển đổi dữ liệu nháp: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public SubmitTestResponse submitTest(Long userId, Long sessionId, SyncDraftRequest request) {
        // 1. Validate Session
        DiscTestAttempt attempt = discTestAttemptRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session không tồn tại"));

        if (!attempt.getUserId().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền nộp bài test này");
        }

        if (attempt.getStatus() == DiscAttemptStatus.SUBMITTED) {
            throw new RuntimeException("Bài test này đã được nộp trước đó");
        }

        // 2. Tối ưu Query: Lấy toàn bộ Option từ DB ra một lần
        Set<Long> allOptionIds = new HashSet<>();
        for (var ans : request.getAnswers()) {
            if (ans.getMostOptionId() != null) allOptionIds.add(ans.getMostOptionId());
            if (ans.getLeastOptionId() != null) allOptionIds.add(ans.getLeastOptionId());
        }

        List<DiscOption> optionsInDb = discOptionRepository.findAllById(allOptionIds);
        Map<Long, DiscOption> optionMap = optionsInDb.stream()
                .collect(Collectors.toMap(DiscOption::getId, Function.identity()));

        // 3. Xử lý lưu câu trả lời & Tính Raw Score
        List<DiscAnswer> discAnswersToSave = new ArrayList<>();

        // [UPDATE] Khởi tạo 3 Map riêng biệt cho 3 biểu đồ
        Map<String, Integer> rawMost = new HashMap<>(Map.of("D", 0, "I", 0, "S", 0, "C", 0));
        Map<String, Integer> rawLeast = new HashMap<>(Map.of("D", 0, "I", 0, "S", 0, "C", 0));

        for (var reqAns : request.getAnswers()) {
            DiscAnswer entityAns = new DiscAnswer();
            entityAns.setDiscTestAttemptId(attempt.getId());
            entityAns.setQuestionId(reqAns.getQuestionId());

            // Xử lý MOST (Cộng điểm Graph 1)
            if (reqAns.getMostOptionId() != null) {
                DiscOption opt = optionMap.get(reqAns.getMostOptionId());
                if (opt != null) {
                    entityAns.setMostOptionId(opt.getId());
                    int points = (opt.getWeight() != null) ? opt.getWeight() : 1;
                    rawMost.merge(opt.getDiscFactor(), points, Integer::sum);
                }
            }

            // Xử lý LEAST (Cộng điểm Graph 2)
            if (reqAns.getLeastOptionId() != null) {
                DiscOption opt = optionMap.get(reqAns.getLeastOptionId());
                if (opt != null) {
                    entityAns.setLeastOptionId(opt.getId());
                    int points = (opt.getWeight() != null) ? opt.getWeight() : 1;
                    rawLeast.merge(opt.getDiscFactor(), points, Integer::sum);
                }
            }
            discAnswersToSave.add(entityAns);
        }

        // 4. Lưu danh sách câu trả lời
        discAnswerRepository.saveAll(discAnswersToSave);

        // 5. ÁP DỤNG SCORING RULE (Tính điểm chuẩn hóa để vẽ biểu đồ)
        // Lấy Rule Active của bài test
        DiscScoringRule rule = null;
        rule = discScoringRuleRepository.findTopByDiscTestIdAndIsActiveTrue(attempt.getDiscTest().getId());

        // Lấy tổng số câu hỏi (để làm mốc Offset cho Graph 3)
        // Có thể lấy count từ DB hoặc size của answers gửi lên (nếu bắt buộc trả lời hết)
        int totalQuestions = request.getAnswers().size();

        Map<String, Integer> chartScores = new HashMap<>(); // Chứa điểm vẽ (0-100 hoặc 0-28)
        Map<String, Integer> rawDiffMap = new HashMap<>(); // Chứa điểm hiệu số

        List<String> factors = Arrays.asList("D", "I", "S", "C");

        if (rule != null && rule.getRuleConfig() != null) {
            // Có rule -> Tính điểm chuẩn hóa
            for (String f : factors) {
                int rMost = rawMost.getOrDefault(f, 0);
                int rLeast = rawLeast.getOrDefault(f, 0);
                int rDiff = rMost - rLeast; // Graph 3: Most - Least (Có thể âm)

                rawDiffMap.put(f, rDiff);

                // Gọi hàm Helper để map điểm an toàn
                int s1 = getScoreFromJson(rule.getRuleConfig(), "graph1_most", f, rMost, totalQuestions);
                int s2 = getScoreFromJson(rule.getRuleConfig(), "graph2_least", f, rLeast, totalQuestions);
                int s3 = getScoreFromJson(rule.getRuleConfig(), "graph3_diff", f, rDiff, totalQuestions);

                chartScores.put("graph1_" + f, s1);
                chartScores.put("graph2_" + f, s2);
                chartScores.put("graph3_" + f, s3);
            }
        } else {
            // Fallback: Nếu chưa cấu hình Rule -> Dùng tạm điểm thô để không lỗi
            log.warn("Chưa cấu hình Rule cho Test ID: {}", attempt.getDiscTest().getId());
            for (String f : factors) {
                chartScores.put("graph1_" + f, rawMost.get(f));
                chartScores.put("graph2_" + f, rawLeast.get(f));
                chartScores.put("graph3_" + f, rawMost.get(f) - rawLeast.get(f));
            }
        }

        // 6. Xác định Dominant Type (Dựa trên Graph 3 - Chart Score)

        // A. Tìm điểm cao nhất
        int maxDiffScore = factors.stream()
                .mapToInt(f -> chartScores.getOrDefault("graph3_" + f, Integer.MIN_VALUE))
                .max().orElse(0);

        int tolerance = 2;

        // B. Lấy danh sách các nhóm đạt điểm cao nhất (Có thể là 1, 2 hoặc 3 nhóm)
        List<String> topFactors = factors.stream()
                .filter(f -> {
                    int score = chartScores.getOrDefault("graph3_" + f, Integer.MIN_VALUE);
                    return score >= (maxDiffScore - tolerance);
                })
                // --- THÊM ĐOẠN NÀY ĐỂ SORT ---
                .sorted((a, b) -> {
                    int scoreA = chartScores.get("graph3_" + a);
                    int scoreB = chartScores.get("graph3_" + b);
                    // Sắp xếp giảm dần (Điểm cao đứng trước)
                    return Integer.compare(scoreB, scoreA);
                })
                // -----------------------------
                .collect(Collectors.toList());

        String dominantType;

        // C. Xử lý logic bằng điểm (Tie-breaker)
        if (topFactors.size() == 1) {
            // Trường hợp đơn giản: Chỉ có 1 nhóm cao nhất
            dominantType = topFactors.get(0);
        } else {
            // Trường hợp phức tạp: Có 2 nhóm trở lên bằng điểm (VD: D=80, I=80)
            // Quy tắc ưu tiên: D > I > S > C (hoặc tùy chỉnh theo lý thuyết của bạn)
            // Do danh sách 'factors' ban đầu đã là ["D", "I", "S", "C"] nên stream sẽ giữ thứ tự này.
            // Ta chỉ cần nối chúng lại để tạo ra các biến thể ghép (VD: "DI", "SC", "CD"...)

            dominantType = String.join("", topFactors);

            // [TÙY CHỌN NÂNG CAO] Nếu bạn muốn logic chặt chẽ hơn:
            // Ví dụ: Nếu D = C (Đối đỉnh), bạn muốn ưu tiên cái nào dựa trên Graph 1 (Hành vi công chúng)?
            // Dưới đây là ví dụ code check phụ bằng Graph 1 nếu Graph 3 bằng nhau:

//        if (topFactors.size() > 1) {
//            // Tìm điểm cao nhất trong Graph 1 của các nhóm đang bằng điểm ở Graph 3
//            int maxGraph1 = topFactors.stream()
//                .mapToInt(f -> chartScores.getOrDefault("graph1_" + f, 0))
//                .max().orElse(0);
//
//            List<String> realTop = topFactors.stream()
//                .filter(f -> chartScores.getOrDefault("graph1_" + f, 0) == maxGraph1)
//                .collect(Collectors.toList());
//
//            dominantType = String.join("", realTop);
//        }
        }

        // 7. Cập nhật Attempt
        attempt.setStatus(DiscAttemptStatus.SUBMITTED);
        attempt.setDraftData(null);

        // Lưu Raw Score chi tiết (để sau này debug hoặc tính lại)
        Map<String, Object> rawScorePayload = new HashMap<>();
        rawScorePayload.put("most", rawMost);
        rawScorePayload.put("least", rawLeast);
        rawScorePayload.put("diff", rawDiffMap);
        attempt.setRawScore(rawScorePayload);

        // Lưu Basic Result (Chứa Dominant Type và Điểm vẽ biểu đồ)
        Map<String, Object> basicResult = new HashMap<>();
        basicResult.put("dominant", dominantType);
        basicResult.put("chart_scores", chartScores); // Frontend dùng cái này vẽ
        attempt.setBasicResult(basicResult);

        discTestAttemptRepository.save(attempt);
        this.updateUserDiscProfile(userId, dominantType);

        return SubmitTestResponse.builder()
                .message("Submitted successfully")
                .resultId(attempt.getId())
                .build();
    }

    private void updateUserDiscProfile(Long userId, String discType) {
        try {
            // Tìm profile của user (Giả sử bạn có hàm findByUserId)
            Optional<StudentProfiles> profileOpt = studentProfileRepository.findByUserId(userId);

            if (profileOpt.isPresent()) {
                StudentProfiles profile = profileOpt.get();
                profile.setLatestDiscType(discType);
                profile.setLatestDiscDate(LocalDateTime.now()); // Cập nhật cả ngày test mới nhất
                studentProfileRepository.save(profile);
                log.info("Đã cập nhật DISC Type {} cho User ID {}", discType, userId);
            } else {
                // Tùy logic: Nếu chưa có profile thì có thể bỏ qua hoặc tạo mới
                log.warn("Không tìm thấy StudentProfile cho User ID {}", userId);
            }
        } catch (Exception e) {
            log.error("Lỗi khi cập nhật StudentProfile: {}", e.getMessage());
            // Không throw exception để tránh rollback việc nộp bài thi
        }
    }

    @Override
    public DiscSummaryResponse getSummary(Long userId) {
        // 1. Đếm tổng số bài đã nộp
        long totalTests = discTestAttemptRepository.countByUserIdAndStatus(userId, DiscAttemptStatus.SUBMITTED); // Hoặc enum của bạn là submitted

        // 2. Tìm bài mới nhất
        DiscTestAttempt latestAttempt = discTestAttemptRepository
                .findTopByUserIdAndStatusOrderByCreatedAtDesc(userId, DiscAttemptStatus.SUBMITTED)
                .orElse(null);

        // 3. Xây dựng DTO cho bài mới nhất (nếu có)
        DiscLatestResultResponse latestResultResponse = null;

        if (latestAttempt != null) {
            String domType = null;

            // Trích xuất dominant_type từ Map basicResult
            // Cần check null kỹ để tránh lỗi
            if (latestAttempt.getBasicResult() != null) {
                Object typeObj = latestAttempt.getBasicResult().get("dominant");
                if (typeObj != null) {
                    domType = typeObj.toString();
                }
            }

            latestResultResponse = DiscLatestResultResponse.builder()
                    .resultId(latestAttempt.getId())
                    .dominantType(domType)
                    .createdAt(latestAttempt.getCreatedAt())
                    .build();
        }

        // 4. Trả về kết quả tổng hợp
        return DiscSummaryResponse.builder()
                .totalTests(totalTests)
                .latestResult(latestResultResponse)
                .build();
    }

    @Override
    public List<DiscHistoryResponse> getHistory(Long userId) {
        // 1. Lấy danh sách từ DB và CHỈ lọc những bài đã nộp (SUBMITTED) để tránh lỗi rác UI
        List<DiscTestAttempt> attempts = discTestAttemptRepository.findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .filter(attempt -> attempt.getStatus() == DiscAttemptStatus.SUBMITTED)
                .collect(Collectors.toList());

        // 2. Map sang DTO
        return attempts.stream().map(attempt -> {

            // Trích xuất dominant_type an toàn (tránh NullPointerException)
            String domType = null;
            if (attempt.getBasicResult() != null) {
                Object typeObj = attempt.getBasicResult().get("dominant");
                if (typeObj != null) {
                    domType = typeObj.toString();
                }
            }

            return DiscHistoryResponse.builder()
                    .id(attempt.getId())
                    .testTitle(attempt.getDiscTest().getTitle()) // Lấy tên bài test từ quan hệ
                    .status(attempt.getStatus().toString()) // draft / submitted
                    .dominantType(domType) // Có thể null nếu là draft
                    .resultLevel(attempt.getResultLevel().toString()) // BASIC / FULL
                    .createdAt(attempt.getCreatedAt())
                    .build();

        }).collect(Collectors.toList());
    }

    @Override
    public DiscEntitlementResponse checkEntitlement(Long userId, Long resultId) {
        // 1. Tìm Session và Validate chủ sở hữu
        DiscTestAttempt attempt = discTestAttemptRepository.findById(resultId)
                .orElseThrow(() -> new RuntimeException("Bài test không tồn tại"));

        if (!attempt.getUserId().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền xem thông tin này");
        }

        // 2. Kiểm tra quyền lợi
        // Enum ResultLevel của bạn: NONE, BASIC, FULL
        boolean isFullAccess = (attempt.getResultLevel() == DiscResultLevel.FULL);

        return DiscEntitlementResponse.builder()
                .accessLevel(attempt.getResultLevel().toString())
                .locked(!isFullAccess) // Nếu chưa Full thì là Locked (true)
                .build();
    }

    @Override
    public DiscResultDetailResponse getResultDetail(Long userId, Long resultId) {
        // 1. Tìm Attempt và Validate (Giữ nguyên)
        DiscTestAttempt attempt = discTestAttemptRepository.findById(resultId)
                .orElseThrow(() -> new RuntimeException("Bài test không tồn tại"));

        if (!attempt.getUserId().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền xem kết quả này");
        }

        if (!attempt.getStatus().equals(DiscAttemptStatus.SUBMITTED)) {
            throw new RuntimeException("Bài test chưa được nộp");
        }

        // --- [THÊM MỚI] LẤY CẤU HÌNH BÀI TEST TỪ ATTEMPT ---
        DiscTest discTest = attempt.getDiscTest();
        Boolean hasHolland = discTest.getHasHollandTest() != null ? discTest.getHasHollandTest() : false;
        Long surveyId = discTest.getLinkedSurveyId();

        // 2. XỬ LÝ DỮ LIỆU (PHẦN QUAN TRỌNG ĐÃ SỬA)

        // A. Lấy Raw Score (Điểm thô - Dùng để hiển thị bảng số liệu nếu cần)
        // Cấu trúc: { "most": {...}, "least": {...}, "diff": {...} }
        Map<String, Object> rawScores = objectMapper.convertValue(attempt.getRawScore(), new TypeReference<Map<String, Object>>() {});

        // B. Lấy Chart Data (Điểm đã chuẩn hóa - Dùng để vẽ biểu đồ)
        // Cần lấy từ basic_result -> chart_scores
        Map<String, Object> chartDataMap = new HashMap<>();
        String dominantType = null;

        if (attempt.getBasicResult() != null) {
            // Lấy dominant type
            if (attempt.getBasicResult().get("dominant") != null) {
                dominantType = attempt.getBasicResult().get("dominant").toString();
            }

            // [SỬA] Bóc tách chart_scores từ basicResult
            // Cấu trúc mong đợi: { "graph1_D": 12, "graph2_C": 2, ... }
            if (attempt.getBasicResult().containsKey("chart_scores")) {
                try {
                    // Ép kiểu an toàn từ Object sang Map
                    chartDataMap = (Map<String, Object>) attempt.getBasicResult().get("chart_scores");
                } catch (Exception e) {
                    // Log lỗi nếu cấu trúc DB sai lệch
                    System.err.println("Lỗi parse chart_scores: " + e.getMessage());
                }
            }
        }

        // 3. Lấy nội dung chi tiết (Giữ nguyên logic của bạn)
        Object detailedContent = null;
        if (attempt.getResultLevel() == DiscResultLevel.FULL) {
            DiscTargetType type = attempt.getDiscTest().getTargetType();
            Optional<DiscDetailedReport> reportOpt = reportRepository.findByDiscTestAttemptId(resultId);

            if (reportOpt.isPresent()) {
                DiscDetailedReport report = reportOpt.get();
                if (report.getStatus() == ReportStatus.PUBLISHED) {
                    Object contentSrc = (report.getHumanEditedContent() != null)
                            ? report.getHumanEditedContent()
                            : report.getAiGeneratedContent();

                    if (contentSrc != null) {
                        if (type == DiscTargetType.STUDENT) {
                            detailedContent = objectMapper.convertValue(contentSrc, StudentReportContent.class);
                        } else if (type == DiscTargetType.UNDERGRADUATE) {
                            // [MỚI] Map sang DTO Sinh viên
                            detailedContent = objectMapper.convertValue(contentSrc, UndergraduateReportContent.class);
                        } else {
                            detailedContent = objectMapper.convertValue(contentSrc, ProfessionalReportContent.class);
                        }
                    }
                }
            }
        }

        // 4. Trả về
        return DiscResultDetailResponse.builder()
                .id(attempt.getId())
                .scores(rawScores)        // Trả về raw_score (cho bảng số liệu)
                .dominantType(dominantType)
                .chartData(chartDataMap)  // [QUAN TRỌNG] Trả về chart_scores (cho biểu đồ)
                .detailedReport(detailedContent)
                .createdAt(attempt.getCreatedAt())
                .hasHollandTest(hasHolland)
                .linkedSurveyId(surveyId)
                .pdfUrl(attempt.getReportPdfPath()) // 🔥 ĐÃ THÊM: Rót link PDF từ Database vào DTO
                .build();
    }

    private final String STORAGE_DIR = "data/reports/";

    @Override
    public byte[] getReportPdf(Long userId, Long resultId) {
        // 1. Fetch Attempt and Validate Access
        DiscTestAttempt attempt = discTestAttemptRepository.findByIdAndUserId(resultId, userId);
        if (attempt == null) {
            attempt = discTestAttemptRepository.findById(resultId)
                    .orElseThrow(() -> new AppException(ErrorCode.ATTEMPT_NOT_FOUND));
            if (!attempt.getUserId().equals(userId)) {
                throw new AppException(ErrorCode.UNAUTHORIZED);
            }
        }

        // ==========================================
        // A. CACHE HIT (Đọc từ Cloudinary)
        // ==========================================
        if (attempt.getReportPdfPath() != null && attempt.getReportPdfPath().startsWith("http")) {
            try {
                // Tải mảng byte trực tiếp từ URL Cloudinary
                java.net.URL url = new java.net.URL(attempt.getReportPdfPath());
                try (java.io.InputStream in = url.openStream()) {
                    return in.readAllBytes();
                }
            } catch (Exception e) {
                log.error("Lỗi khi tải file PDF từ Cloudinary: {}", e.getMessage());
                // Nếu lỗi mạng không tải được cache, cứ chạy tiếp xuống dưới để tạo lại
            }
        }

        // ==========================================
        // B. CACHE MISS: Generate New PDF
        // ==========================================

        // 1. Get detailed data
        DiscResultDetailResponse data = this.getResultDetail(userId, resultId);
        if (data == null || data.getDetailedReport() == null) {
            throw new AppException(ErrorCode.REPORT_NOT_READY);
        }

        // 2. Determine target type & Normalize
        String targetType = "INDIVIDUAL";
        Object reportContent = data.getDetailedReport();

        if (reportContent instanceof StudentReportContent) {
            targetType = "STUDENT";
        } else if (reportContent instanceof UndergraduateReportContent) {
            targetType = "UNDERGRADUATE";
        } else if (reportContent instanceof ProfessionalReportContent) {
            targetType = "INDIVIDUAL";
        }

        // 3. Prepare Thymeleaf Context
        Context context = new Context();
        try {
            Map<String, Object> dataWrapper = new HashMap<>();
            dataWrapper.put("id", data.getId());
            dataWrapper.put("dominantType", data.getDominantType());
            dataWrapper.put("hasHollandTest", data.getHasHollandTest());
            dataWrapper.put("chartData", data.getChartData());
            dataWrapper.put("createdAt", data.getCreatedAt());

            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> reportContentMap = mapper.convertValue(
                    reportContent,
                    new TypeReference<Map<String, Object>>() {}
            );
            dataWrapper.put("detailedReport", reportContentMap);

            context.setVariable("data", dataWrapper);
        } catch (Exception e) {
            log.error("Lỗi xử lý dữ liệu PDF Attempt {}: {}", resultId, e.getMessage());
            context.setVariable("data", data);
        }

        context.setVariable("targetType", targetType);
        String userName = "Bạn";
        try {
            var user = userService.getUserDetail(userId);
            if (user != null) userName = user.getFullName();
        } catch (Exception e) {
            log.warn("Không lấy được tên User: {}", e.getMessage());
        }
        context.setVariable("userName", userName);

        // 4. Render HTML String
        String htmlContent = templateEngine.process("disc-report-template", context);

        // 5. Generate PDF bytes
        byte[] pdfBytes = pdfGenerationService.generatePdfFromHtml(htmlContent);

        // ==========================================
        // 6. SAVE TO CLOUDINARY (Thay vì lưu ổ cứng)
        // ==========================================
        try {
            String fileName = "DISC_" + attempt.getId() + "_" + System.currentTimeMillis();

            // Gọi hàm uploadFile của bạn đã định nghĩa trong FileStorageService
            String cloudUrl = fileStorageService.uploadFile(pdfBytes, "goalin_reports", fileName);

            // Lưu link Cloudinary vào database
            attempt.setReportPdfPath(cloudUrl);
            discTestAttemptRepository.save(attempt);

            log.info("Đã upload PDF thành công lên Cloudinary: {}", cloudUrl);
        } catch (Exception e) {
            log.error("Lỗi khi upload PDF lên Cloudinary: {}", e.getMessage());
        }

        return pdfBytes;
    }

    @Override
    public void sendReportToEmail(Long userId, Long resultId) {
        // 1. Lấy thông tin User
        User user = userService.findById(userId);
        if (user == null) {
            log.error("Không tìm thấy User {} để gửi báo cáo DISC", userId);
            return;
        }

        try {
            // 2. Lấy chi tiết kết quả
            DiscResultDetailResponse detail = this.getResultDetail(userId, resultId);

            // =========================================================
            // 🌟 LOGIC XỬ LÝ PDF AN TOÀN TỐI ĐA (GRACEFUL FALLBACK)
            // =========================================================
            String finalPdfUrl = detail.getPdfUrl();

            if (finalPdfUrl == null || finalPdfUrl.isEmpty()) {
                // Kiểm tra xem AI đã phân tích xong chưa?
                if (detail.getDetailedReport() != null) {
                    try {
                        log.info("AI đã phân tích xong nhưng chưa xuất PDF. Tiến hành render PDF...");
                        // Render PDF (Thymeleaf) và ném lên Cloudinary
                        this.getReportPdf(userId, resultId);

                        // Lấy lại detail để cập nhật URL mới nhất
                        DiscResultDetailResponse refreshedDetail = this.getResultDetail(userId, resultId);
                        finalPdfUrl = refreshedDetail.getPdfUrl();
                    } catch (Exception e) {
                        log.error("Lỗi khi render PDF (Email vẫn sẽ gửi nhưng KHÔNG đính kèm file): {}", e.getMessage());
                    }
                } else {
                    log.warn("Báo cáo DISC của User {} chưa được AI xử lý xong. Sẽ gửi mail kết quả sơ bộ không đính kèm PDF.", userId);
                }
            }

            // 3. Xử lý tên nhóm tính cách
            String dominantName = detail.getDominantType();
            dominantName = switch (dominantName != null ? dominantName : "") {
                case "D" -> "D - Người thủ lĩnh (Dominance)";
                case "I" -> "I - Người tạo ảnh hưởng (Influence)";
                case "S" -> "S - Người kiên định (Steadiness)";
                case "C" -> "C - Người tuân thủ (Compliance)";
                default -> (dominantName != null && !dominantName.isEmpty()) ? dominantName : "Đang cập nhật";
            };

            // 4. Lấy điểm số an toàn (Ép kiểu về Number để lấy intValue)
            int d = 0, i = 0, s = 0, c = 0;
            if (detail.getChartData() != null) {
                d = ((Number) detail.getChartData().getOrDefault("graph3_D", 0)).intValue();
                i = ((Number) detail.getChartData().getOrDefault("graph3_I", 0)).intValue();
                s = ((Number) detail.getChartData().getOrDefault("graph3_S", 0)).intValue();
                c = ((Number) detail.getChartData().getOrDefault("graph3_C", 0)).intValue();
            }

            String targetUrl = frontendUrl + "/disc/my-results";

            // 5. Đóng gói Attachment (Chỉ đính kèm khi thực sự có link PDF)
            List<Map<String, String>> attachments = new ArrayList<>();
            if (finalPdfUrl != null && !finalPdfUrl.isEmpty()) {
                Map<String, String> pdfFile = new HashMap<>();
                pdfFile.put("url", finalPdfUrl);
                // Xóa dấu cách trong tên file để tránh lỗi tải về ở một số trình duyệt
                pdfFile.put("name", "Ket_Qua_DISC_" + user.getFullName().replace(" ", "_") + ".pdf");
                attachments.add(pdfFile);
            }

            // 🌟 6. ĐÓNG GÓI VÀO PAYLOAD CHUYÊN DỤNG
            NotificationPayloads.DiscResultPayload payload = new NotificationPayloads.DiscResultPayload(
                    user.getFullName(),
                    dominantName,
                    d, i, s, c,
                    targetUrl,
                    attachments
            );

            // 7. Đẩy vào Facade (Queue)
            notificationFacadeService.sendNotification(
                    userId,
                    "📄 Kết quả bài Test DISC của bạn",
                    "Kết quả phân tích tính cách DISC của bạn đã có trên hệ thống. Vui lòng truy cập để xem chi tiết.",
                    targetUrl,
                    NotificationType.DISC_RESULT_REPORT,
                    NotificationChannel.WEB_AND_EMAIL,
                    payload
            );

            log.info("Đã đưa yêu cầu gửi báo cáo DISC (Result ID: {}) vào hàng đợi", resultId);
        } catch (Exception e) {
            log.error("Lỗi khi đưa báo cáo DISC vào Facade: {}", e.getMessage());
        }
    }

    private int getScoreFromJson(Map<String, Object> config, String graphType, String factor, int rawScore, int maxQuestions) {
        try {
            // 1. Lấy mảng điểm từ JSON (Theo cấu trúc cũ của bạn)
            Map<String, Object> norms = (Map<String, Object>) config.get("norms");
            Map<String, List<Integer>> graphData = (Map<String, List<Integer>>) norms.get(graphType);

            // Nếu không tìm thấy cấu hình cho Factor này -> Trả về 0 hoặc RawScore tùy logic
            if (graphData == null) return 0;
            List<Integer> scoreArray = graphData.get(factor);
            if (scoreArray == null || scoreArray.isEmpty()) return 0;

            // 2. Tính Index (Vị trí trong mảng)
            int lookupIndex = rawScore;

            // --- LOGIC OFFSET CHO GRAPH 3 ---
            // Nếu là graph 3 (Hiệu số), ta cộng thêm maxQuestions để biến số âm thành index dương
            // Ví dụ: Bài 28 câu. User được -28 điểm. Index = -28 + 28 = 0.
            if ("graph3_diff".equals(graphType)) {
                lookupIndex = rawScore + maxQuestions;
            }

            // 3. SAFETY NET (Lưới an toàn - Chống Crash)

            // Chặn dưới: Nếu vẫn < 0 (Lỗi logic hoặc dữ liệu lạ) -> Lấy phần tử đầu tiên
            if (lookupIndex < 0) lookupIndex = 0;

            // Chặn trên: Nếu vượt quá độ dài mảng (Bài test update câu mà chưa sửa JSON) -> Lấy phần tử cuối cùng
            if (lookupIndex >= scoreArray.size()) {
                lookupIndex = scoreArray.size() - 1;
            }

            // 4. Trả về điểm chuẩn hóa
            return scoreArray.get(lookupIndex);

        } catch (Exception e) {
            // Log lỗi để Admin biết đường sửa JSON, nhưng không làm crash User
            System.err.println("Lỗi tính điểm Rule: " + e.getMessage());
            return 0; // Fallback an toàn
        }
    }

    @Override
    public DiscInviteInfoResponse validateInviteToken(String token) {
        // 1. Tìm bài test có token này
        DiscTest test = discTestRepository.findByShareToken(token)
                .orElseThrow(() -> new RuntimeException("Link mời không hợp lệ hoặc không tồn tại.")); // Nên dùng Custom Exception

        // 2. Kiểm tra trạng thái bài test (Chỉ cho phép nếu Published)
        if (test.getStatus() != DiscTestStatus.PUBLISHED) {
            throw new RuntimeException("Bài test này hiện đang tạm ngưng hoặc chưa được xuất bản.");
        }

        // 3. (Tùy chọn) Kiểm tra Access Level
        // Nếu Access Level là private_link hoặc internal thì mới cho qua, còn open thì cũng ok.

        // 4. Map sang DTO Response
        // Sử dụng Mapper để chuyển DiscTest -> DiscTemplateResponse
        DiscTemplateResponse templateResponse = discTestMapper.toDiscTemplateResponse(test);

        // Lưu ý: Mapping thủ công nếu chưa có Mapper
        /*
        DiscTemplateResponse templateResponse = DiscTemplateResponse.builder()
                .id(test.getId())
                .title(test.getTitle())
                .description(test.getDescription())
                .price(test.getPrice())
                // ... map các trường khác
                .build();
        */

        return DiscInviteInfoResponse.builder()
                .isValid(true)
                .template(templateResponse)
                .inviterName("Hệ thống Goalin") // Vì lưu trực tiếp nên không biết ai mời, để mặc định
                .companyName("Goalin Academy")
                .build();
    }

    // Trong class ClientDiscTestServiceImpl



}