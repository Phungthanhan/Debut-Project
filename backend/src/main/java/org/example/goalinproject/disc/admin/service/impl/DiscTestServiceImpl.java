package org.example.goalinproject.disc.admin.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.AuditlogService;
import org.example.goalinproject.common.media.service.FileStorageService;
import org.example.goalinproject.disc.admin.dto.request.*;
import org.example.goalinproject.disc.admin.dto.response.*;
import org.example.goalinproject.disc.admin.service.DiscTestService;
import org.example.goalinproject.disc.enums.*;
import org.example.goalinproject.disc.test.dto.projection.DiscReportProjection;
import org.example.goalinproject.disc.test.dto.response.DiscReportListResponse;
import org.example.goalinproject.disc.test.dto.response.DiscTemplateResponse;
import org.example.goalinproject.disc.test.mapper.DiscTestMapper;
import org.example.goalinproject.disc.test.service.ClientDiscTestService;
import org.example.goalinproject.disc.test.service.DiscAiGenerationService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.user.enums.UserStatus;
import org.example.goalinproject.user.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.cache.annotation.Cacheable;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiscTestServiceImpl implements DiscTestService {

    private final DiscTestRepository discTestRepository;
    private final DiscQuestionRepository discQuestionRepository;
    private final DiscOptionRepository discOptionRepository;
    private final DiscScoringRuleRepository discScoringRuleRepository;
    private final DiscQuestionImportLogRepository discQuestionImportLogRepository;
    private final DiscTestAttemptRepository discTestAttemptRepository;
    private final DiscAnswerRepository discAnswerRepository;
    private final UserService userService;
    private final AuditlogService auditlogService;
    private final DiscResultRepository discResultRepository;
    private final DiscAiGenerationService discAiGenerationService;
    private final DiscDetailedReportRepository detailedReportRepository;
    private final ClientDiscTestService clientDiscTestService;
    private final DiscTestMapper discTestMapper;
     private final HollandResultRepository hollandResultRepository;
     private final SurveyResponseRepository surveyResponseRepository;
     private final ObjectMapper objectMapper;
     private final SurveyQuestionRepository surveyQuestionRepository;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional
    public DiscTest createTemplate(Long currentUserId,CreateDiscTestRequest request) {
        // 1. Kiểm tra trùng Code
        if (discTestRepository.existsByCode(request.getCode())) {
            throw new AppException(ErrorCode.DISC_TEST_EXISTED);
        }

        // 2. Logic Giá vé vào cửa (Entry Price)
        // Với mô hình Freemium: Open và Internal thường là miễn phí vé vào.
        // Private Link có thể miễn phí hoặc thu phí tùy request.
        BigDecimal finalPrice = request.getPrice();

        if (request.getAccessLevel() == AccessLevel.INTERNAL) {
            finalPrice = BigDecimal.ZERO;
        }
        // Nếu là private_link thì giữ nguyên giá từ request (có thể bán đề thi riêng)

        // 3. Map từ Request sang Entity
        DiscTest discTest = DiscTest.builder()
                .code(request.getCode())
                .title(request.getTitle())
                .description(request.getDescription())
                .targetType(request.getTargetType())
                .accessLevel(request.getAccessLevel())
                .price(finalPrice)
                .version(request.getVersion() != null ? request.getVersion() : 1)
                // --- BỔ SUNG MAP 2 TRƯỜNG MỚI ---
                .hasHollandTest(request.getHasHollandTest() != null ? request.getHasHollandTest() : false)
                .linkedSurveyId(request.getLinkedSurveyId())
                // ---------------------------------
                .status(DiscTestStatus.DRAFT)
                .isActive(true)
                .createdBy(currentUserId)           // Lưu người tạo
                .updatedBy(currentUserId)           // Người tạo cũng là người sửa lần đầu
                .createdAt(LocalDateTime.now())     // Thời gian tạo
                .updatedAt(LocalDateTime.now())
                .build();

        DiscTest savedTest = discTestRepository.save(discTest);
        auditlogService.logAction(null, "CREATE_DISC_TEMPLATE", "DiscTest", savedTest.getId(), null, savedTest);

        return savedTest;
    }

    @Override
    @Transactional
    public DiscTest updateTemplate(Long currentUserId,Long templateId, UpdateDiscTestRequest request) {
        DiscTest discTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        User currentUser = userService.findById(currentUserId);
        if (discTest.getCreatedBy() != null && !discTest.getCreatedBy().equals(currentUserId) && currentUser.getRoles().stream().noneMatch(r -> r.getName().equals("ADMIN") || r.getName().equals("OFFICE_ADMIN"))) {

            throw new AppException(ErrorCode.DISC_ACTION_NOT_ALLOWED);
        }

        String oldTitle = discTest.getTitle();
        discTest.setTitle(request.getTitle());
        discTest.setDescription(request.getDescription());
        discTest.setTargetType(request.getTargetType());
        // --- BỔ SUNG CẬP NHẬT 2 TRƯỜNG MỚI ---
        if (request.getHasHollandTest() != null) {
            discTest.setHasHollandTest(request.getHasHollandTest());
        }
        // Có thể update SurveyId thành null nếu admin muốn gỡ bài khảo sát
        discTest.setLinkedSurveyId(request.getLinkedSurveyId());
        // ------------------------------------
        discTest.setUpdatedBy(currentUserId);
        discTest.setUpdatedAt(LocalDateTime.now());

        DiscTest updatedTest = discTestRepository.save(discTest);

        // 🔥 GHI LOG
        // Lưu ý: oldVal mình để string đơn giản, hoặc bạn có thể tạo map
        Map<String, Object> oldVal = Map.of("title", oldTitle);
        auditlogService.logAction(null, "UPDATE_DISC_TEMPLATE", "DiscTest", updatedTest.getId(), oldVal, updatedTest);

        return updatedTest;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
// Đổi tên tham số thành 'requestNewCode' để tránh nhầm lẫn với biến nội bộ
    public Map<String, Object> cloneTemplate(Long currentUserId, Long templateId, String requestNewCode) {

        // 1. Tìm bài test gốc
        DiscTest oldTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        String finalCode;

        // 2. XỬ LÝ LOGIC MÃ CODE (QUAN TRỌNG)
        if (requestNewCode != null && !requestNewCode.isBlank()) {
            // --- TRƯỜNG HỢP A: User đã nhập mã mới từ Frontend (Lần thử lại) ---
            if (discTestRepository.existsByCode(requestNewCode)) {
                // Nếu mã nhập tay vẫn trùng -> Báo lỗi tiếp
                throw new AppException(ErrorCode.DISC_CODE_EXISTED);
            }
            finalCode = requestNewCode;
        } else {
            // --- TRƯỜNG HỢP B: Tự động sinh mã (Lần gọi đầu tiên) ---
            int nextVersion = (oldTest.getVersion() == null ? 0 : oldTest.getVersion()) + 1;

            // Logic sinh mã cũ của bạn
            finalCode = oldTest.getCode() + "-v" + nextVersion;

            // KIỂM TRA TRÙNG: Nếu mã tự sinh đã tồn tại trong DB
            if (discTestRepository.existsByCode(finalCode)) {
                // Ném lỗi này để Frontend hiện Popup nhập mã
                throw new AppException(ErrorCode.DISC_CODE_EXISTED);
            }
        }

        // 3. Tạo đối tượng mới
        DiscTest newTest = DiscTest.builder()
                .code(finalCode) // Dùng mã đã chốt ở trên
                .title(oldTest.getTitle() + " (Copy)") // Tên nên thêm chữ Copy
                .description(oldTest.getDescription())
                .targetType(oldTest.getTargetType())
                .accessLevel(oldTest.getAccessLevel())
                .price(oldTest.getPrice())
                .version(1) // Reset version về 1 (Vì đây là một bài test định danh mới)
                .parentTemplateId(oldTest.getId())
                .status(DiscTestStatus.DRAFT) // Luôn để Draft khi mới clone
                .createdBy(currentUserId)           // Lưu người tạo
                .updatedBy(currentUserId)           // Người tạo cũng là người sửa lần đầu
                .createdAt(LocalDateTime.now())     // Thời gian tạo
                .updatedAt(LocalDateTime.now())
                .isActive(true)
                .build();

        newTest = discTestRepository.save(newTest);

        // 4. Clone Question/Rule (Giữ nguyên logic của bạn)
        this.cloneQuestionsAndRules(oldTest, newTest);

        // 5. Trả về kết quả
        Map<String, Object> result = new HashMap<>();
        result.put("oldTemplateId", oldTest.getId());
        result.put("newTemplateId", newTest.getId());
        result.put("newCode", finalCode);

        return result;
    }

    // Hàm tách ra để code gọn hơn (Optional)
    private void cloneQuestionsAndRules(DiscTest oldTest, DiscTest newTest) {
        List<DiscQuestion> oldQuestions = discQuestionRepository.findAllByDiscTestIdOrderByIdAsc(oldTest.getId());
        for (DiscQuestion oldQ : oldQuestions) {
            if (oldQ.getStatus() == DiscQuestionStatus.DISABLED) continue;
            DiscQuestion newQ = DiscQuestion.builder()
                    .discTest(newTest)
                    .content(oldQ.getContent())
                    .code(oldQ.getCode())
                    .orderIndex(oldQ.getOrderIndex())
                    .required(oldQ.getRequired())
                    .status(DiscQuestionStatus.ACTIVE)
                    .build();
            newQ = discQuestionRepository.save(newQ);

            List<DiscOption> oldOptions = discOptionRepository.findAllByQuestionId(oldQ.getId());
            for (DiscOption oldOpt : oldOptions) {
                if (Boolean.TRUE.equals(oldOpt.getIsDeleted())) continue;
                DiscOption newOpt = DiscOption.builder()
                        .question(newQ)
                        .content(oldOpt.getContent())
                        .discFactor(oldOpt.getDiscFactor())
                        .weight(oldOpt.getWeight())
                        .isDeleted(false)
                        .build();
                discOptionRepository.save(newOpt);
            }
        }

        List<DiscScoringRule> oldRules = discScoringRuleRepository.findAllByDiscTestIdOrderByIdAsc(oldTest.getId());
        for (DiscScoringRule oldRule : oldRules) {
            DiscScoringRule newRule = DiscScoringRule.builder()
                    .discTest(newTest)
                    .version(newTest.getVersion())
                    .ruleConfig(oldRule.getRuleConfig())
                    .isActive(false)
                    .build();
            discScoringRuleRepository.save(newRule);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long templateId, DiscTestStatus newStatus) {
        DiscTest currentTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));


        // Nếu status mới là Published, chạy logic check trùng
        if (newStatus == DiscTestStatus.PUBLISHED) {
            throw new AppException(ErrorCode.DISC_ACTION_NOT_ALLOWED);
        }

        DiscTestStatus oldStatus = currentTest.getStatus();
        currentTest.setStatus(newStatus);
        currentTest.setIsActive(true);


        discTestRepository.save(currentTest);
        auditlogService.logAction(null, "UPDATE_DISC_STATUS", "DiscTest", templateId, oldStatus, newStatus);
    }

    @Override
    public Page<DiscTestResponse> getTemplates(int page, int limit, DiscTestStatus status, String keyword, AccessLevel accessLevel, Long filterByCreator) {
        // 1. Xử lý Pageable (Không dùng Sort mặc định để nhường chỗ cho Custom Sort)
        int pageNo = (page > 0) ? page - 1 : 0;
        Pageable pageable = PageRequest.of(pageNo, limit);

        // 2. Dùng Specification thay vì @Query để filter và sort động
        Specification<DiscTest> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // A. Các điều kiện lọc (Filter)
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            if (accessLevel != null) predicates.add(cb.equal(root.get("accessLevel"), accessLevel));
            if (filterByCreator != null) predicates.add(cb.equal(root.get("createdBy"), filterByCreator));

            if (keyword != null && !keyword.isEmpty()) {
                String likePattern = "%" + keyword.toLowerCase() + "%";
                Predicate likeCode = cb.like(cb.lower(root.get("code")), likePattern);
                Predicate likeTitle = cb.like(cb.lower(root.get("title")), likePattern);
                predicates.add(cb.or(likeCode, likeTitle));
            }

            predicates.add(cb.equal(root.get("isActive"), true));

            // ==============================================================
            // B. LOGIC SORT CUSTOM THEO MỨC ĐỘ ƯU TIÊN (Trọng số UX)
            // ==============================================================
            // Cần bọc if check Type để tránh lỗi SQL khi Spring JPA đếm số trang (Count Query)
            if (query.getResultType() != Long.class && query.getResultType() != long.class) {

                // Quy định trọng số đã được tối ưu UX:
                jakarta.persistence.criteria.Expression<Integer> statusOrder = cb.<Integer>selectCase()
                        .when(cb.equal(root.get("status"), DiscTestStatus.PENDING_REVIEW), 1) // Top 1: Cần duyệt gấp
                        .when(cb.equal(root.get("status"), DiscTestStatus.DRAFT), 2)          // Top 2: Đang làm dở / Mới tạo
                        .when(cb.equal(root.get("status"), DiscTestStatus.PUBLISHED), 3)      // Top 3: Đã ổn định
                        .when(cb.equal(root.get("status"), DiscTestStatus.DEPRECATED), 4)     // Top 4: Xuống đáy
                        .otherwise(5);

                query.orderBy(
                        cb.asc(statusOrder),                   // Ưu tiên 1: Xếp theo trọng số trạng thái
                        cb.desc(root.get("createdAt"))         // Ưu tiên 2: Cùng trạng thái thì bài mới nhất (vừa tạo) lên trước
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // 3. Gọi Repository findAll với Specification
        Page<DiscTest> pageResult = discTestRepository.findAll(spec, pageable);

        // 4. Map Entity sang DTO Response
        return pageResult.map(test -> {
            String creatorName = "Hệ thống";
            if (test.getCreatedBy() != null) {
                try {
                    var u = userService.findById(test.getCreatedBy());
                    creatorName = u.getEmail();
                } catch (Exception e) {
                    creatorName = "User #" + test.getCreatedBy();
                }
            }

            return DiscTestResponse.builder()
                    .id(test.getId())
                    .code(test.getCode())
                    .title(test.getTitle())
                    .description(test.getDescription())
                    .targetType(test.getTargetType())
                    .status(test.getStatus())
                    .accessLevel(test.getAccessLevel())
                    .price(test.getPrice())
                    .version(test.getVersion())
                    .createdAt(test.getCreatedAt())
                    .updatedAt(test.getUpdatedAt())
                    .createdBy(creatorName)
                    .hasHollandTest(test.getHasHollandTest())
                    .linkedSurveyId(test.getLinkedSurveyId())
                    .build();
        });
    }

    @Override
    public DiscTestDetailResponse getTemplateDetail(Long templateId) {
        // 1. Tìm bài Test
        DiscTest test = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        // 2. Tìm danh sách câu hỏi (Đã sort theo thứ tự)
        List<DiscQuestion> questions = discQuestionRepository.findAllByDiscTestIdOrderByIdAsc(templateId);

        // 3. Map sang DTO (Bao gồm cả Options)
        List<DiscQuestionResponse> questionResponses = questions.stream().map(q -> {

            // 3.1 Lấy Options của từng câu hỏi
            // (Lưu ý: Nếu số lượng câu hỏi lớn, cách này gọi là N+1 Query.
            // Tuy nhiên với bài DISC thường chỉ 20-30 câu thì vẫn chấp nhận được.
            // Tối ưu sau bằng "JOIN FETCH" nếu cần).
            List<DiscOption> options = discOptionRepository.findAllByQuestionId(q.getId());

            List<DiscOptionResponse> optionResponses = options.stream().map(opt -> DiscOptionResponse.builder()
                    .id(opt.getId())
                    .content(opt.getContent())
                    .discFactor(opt.getDiscFactor())
                    .weight(opt.getWeight())
                    .build()).toList();

            return DiscQuestionResponse.builder()
                    .id(q.getId())
                    .code(q.getCode())
                    .content(q.getContent())
                    .orderIndex(q.getOrderIndex())
                    .required(q.getRequired())
                    .status(q.getStatus())
                    .options(optionResponses) // Gán options vào câu hỏi
                    .build();
        }).toList();

        // 4. Trả về kết quả tổng
        return DiscTestDetailResponse.builder()
                .id(test.getId())
                .code(test.getCode())
                .title(test.getTitle())
                .description(test.getDescription())
                .targetType(test.getTargetType())
                .accessLevel(test.getAccessLevel())
                .status(test.getStatus())
                .price(test.getPrice())
                .version(test.getVersion())
                .isActive(test.getIsActive())
                .createdAt(test.getCreatedAt())
                .updatedAt(test.getUpdatedAt())
                .hasHollandTest(test.getHasHollandTest())
                .linkedSurveyId(test.getLinkedSurveyId())
                .questions(questionResponses) // Gán list câu hỏi vào bài test
                .build();
    }

    // 2. Method updatePricing (MỚI)
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePricing(Long templateId, UpdateDiscPricingRequest request) {
        DiscTest discTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        Map<String, Object> oldVal = new HashMap<>();
        oldVal.put("price", discTest.getPrice());
        oldVal.put("accessLevel", discTest.getAccessLevel());

        // Logic 1: Update Access Level
        discTest.setAccessLevel(request.getAccessLevel());

        // Logic 2: Update Price (Quy tắc nghiệp vụ)
        if (request.getAccessLevel() == AccessLevel.INTERNAL) {
            discTest.setPrice(BigDecimal.ZERO); // Internal luôn miễn phí
        } else {
            // Open hoặc Private Link thì lấy giá admin gửi lên
            // Nếu admin gửi null thì giữ nguyên giá cũ, hoặc set 0 tùy bạn.
            // Ở đây tôi giả định admin gửi số tiền cụ thể.
            discTest.setPrice(request.getPrice() != null ? request.getPrice() : BigDecimal.ZERO);
        }

        // Logic 3: Check lại tính duy nhất
        // Nếu bài test này ĐANG PUBLISHED, và vừa đổi AccessLevel (ví dụ Private -> Open)
        // Thì phải chạy lại check để đảm bảo không có 2 bài Open cùng chạy
        if (discTest.getStatus() == DiscTestStatus.PUBLISHED) {
            enforceUniqueness(discTest);
        }

        discTestRepository.save(discTest);
        Map<String, Object> newVal = Map.of("price", discTest.getPrice(), "accessLevel", discTest.getAccessLevel());
        auditlogService.logAction(null, "UPDATE_DISC_PRICING", "DiscTest", discTest.getId(), oldVal, newVal);
    }

    private void enforceUniqueness(DiscTest currentTest) {
        // Chỉ check duy nhất với OPEN và INTERNAL.
        // PRIVATE_LINK được phép chạy song song nhiều bài.
        if (currentTest.getAccessLevel() == AccessLevel.PRIVATE_LINK) {
            return;
        }

        List<DiscTest> oldPublishedTests = discTestRepository.findAllByTargetTypeAndAccessLevelAndStatusAndIdNot(
                currentTest.getTargetType(),
                currentTest.getAccessLevel(),
                DiscTestStatus.PUBLISHED,
                currentTest.getId()
        );

        for (DiscTest oldTest : oldPublishedTests) {
            oldTest.setStatus(DiscTestStatus.DRAFT);
            oldTest.setIsActive(true);
        }

        if (!oldPublishedTests.isEmpty()) {
            discTestRepository.saveAll(oldPublishedTests);
        }
    }

    @Override
    public DiscTestPreviewResponse previewTemplate(Long templateId) {
        // 1. Lấy bài Test
        DiscTest test = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        // 2. Map thông tin Header
        DiscTestInfo templateInfo = DiscTestInfo.builder()
                .id(test.getId())
                .title(test.getTitle())
                .description(test.getDescription())
                .build();

        // 3. Lấy danh sách câu hỏi (Chỉ lấy câu ACTIVE)
        List<DiscQuestion> questions = discQuestionRepository.findAllByDiscTestIdOrderByIdAsc(templateId);

        // 4. Map sang DTO và Filter dữ liệu rác
        List<DiscQuestionResponse> questionResponses = questions.stream()
                // LOGIC QUAN TRỌNG: Chỉ lấy câu hỏi ACTIVE cho Preview
                .filter(q -> q.getStatus() == DiscQuestionStatus.ACTIVE)
                .map(q -> {
                    // Lấy options
                    List<DiscOption> options = discOptionRepository.findAllByQuestionId(q.getId());

                    List<DiscOptionResponse> optionResponses = options.stream()
                            // LOGIC QUAN TRỌNG: Chỉ lấy option chưa bị xóa
                            .filter(opt -> !Boolean.TRUE.equals(opt.getIsDeleted()))
                            .map(opt -> DiscOptionResponse.builder()
                                    .id(opt.getId())
                                    .content(opt.getContent())
                                    .discFactor(opt.getDiscFactor())
                                    // Preview có thể ẩn weight đi nếu không muốn lộ điểm,
                                    // nhưng Admin thì nên thấy.
                                    .weight(opt.getWeight())
                                    .build())
                            .toList();

                    return DiscQuestionResponse.builder()
                            .id(q.getId())
                            .content(q.getContent())
                            .orderIndex(q.getOrderIndex())
                            .required(q.getRequired())
                            .status(q.getStatus())
                            .options(optionResponses)
                            .build();
                }).toList();

        // 5. Trả về kết quả
        return DiscTestPreviewResponse.builder()
                .template(templateInfo)
                .questions(questionResponses)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveTemplate(Long templateId, ApprovalRequest request) {
        // 1. Tìm bài test
        DiscTest discTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        // 2. Validate: ĐÃ SỬA - Cho phép duyệt bài đang CHỜ DUYỆT (PENDING_REVIEW) hoặc BẢN NHÁP (DRAFT)
        if (discTest.getStatus() != DiscTestStatus.PENDING_REVIEW && discTest.getStatus() != DiscTestStatus.DRAFT) {
            throw new AppException(ErrorCode.DISC_TEST_NOT_PENDING); // Lưu ý: Lỗi này báo "Không tìm thấy bài test pending"
        }

        // --- TRƯỜNG HỢP TỪ CHỐI ---
        if (!request.isApproved()) {
            DiscTestStatus oldStatus = discTest.getStatus();
            discTest.setStatus(DiscTestStatus.DRAFT);
            // Có thể lưu rejectReason vào log hoặc gửi email thông báo cho người tạo
            auditlogService.logAction(null, "REJECT_TEMPLATE", "DiscTest", templateId, oldStatus.name(), "draft");
            discTestRepository.save(discTest);
            return;
        }

        // --- TRƯỜNG HỢP ĐỒNG Ý (PUBLISH) ---

        // Logic "Độc tôn": Nếu là bài OPEN hoặc INTERNAL, phải gỡ bài cũ
        if (discTest.getAccessLevel() == AccessLevel.OPEN || discTest.getAccessLevel() == AccessLevel.INTERNAL) {
            deprecateOldVersions(discTest);
        }

        DiscTestStatus oldStatus = discTest.getStatus();
        discTest.setStatus(DiscTestStatus.PUBLISHED);
        discTest.setIsActive(true); // Đảm bảo bài mới được active

        discTestRepository.save(discTest);

        auditlogService.logAction(null, "APPROVE_TEMPLATE", "DiscTest", templateId, oldStatus.name(), "published");
    }

    /**
     * Hàm private xử lý việc tìm và gỡ bỏ các bài test cũ đang chạy
     */
    private void deprecateOldVersions(DiscTest newTest) {
        // Sử dụng hàm có sẵn trong Repository bạn đã gửi
        List<DiscTest> oldActiveTests = discTestRepository.findAllByTargetTypeAndAccessLevelAndStatusAndIdNot(
                newTest.getTargetType(),
                newTest.getAccessLevel(),
                DiscTestStatus.PUBLISHED,
                newTest.getId() // Trừ chính bài hiện tại ra (đề phòng)
        );

        if (!oldActiveTests.isEmpty()) {
            for (DiscTest oldTest : oldActiveTests) {
                // Chuyển sang deprecated (Hết hạn sử dụng) thay vì draft
                // Để lưu lại lịch sử là bài này đã từng chạy
                oldTest.setStatus(DiscTestStatus.DEPRECATED);
            }
            discTestRepository.saveAll(oldActiveTests);

            // Log lại việc hệ thống tự động gỡ bài
            auditlogService.logAction(null, "AUTO_DEPRECATE_OLD_VERSIONS", "DiscTest", null, "published", "deprecated");
        }
    }

    private Map<String, Object> convertToFullMap(DiscQuestion question) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", question.getId());
        map.put("code", question.getCode());
        map.put("content", question.getContent());
        map.put("orderIndex", question.getOrderIndex());
        map.put("isRequired", question.getRequired());

        // Map options
        if (question.getOptions() != null) {
            List<Map<String, Object>> options = question.getOptions().stream().map(opt -> {
                Map<String, Object> optMap = new HashMap<>();
                optMap.put("id", opt.getId()); // Quan trọng: Trả về ID thật của option
                optMap.put("content", opt.getContent());
                optMap.put("discFactor", opt.getDiscFactor());
                optMap.put("weight", opt.getWeight());
                return optMap;
            }).collect(Collectors.toList());
            map.put("options", options);
        }
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createQuestion(Long templateId, CreateDiscQuestionRequest request) {
        // 1. Tìm Template
        DiscTest discTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        // 2. Validate (Giữ nguyên logic tốt của bạn)
        if (request.getOptions() == null || request.getOptions().size() != 4) {
            throw new AppException(ErrorCode.INVALID_DISC_STRUCTURE); // Phải đủ 4 đáp án
        }

        // Check trùng Factor (D, I, S, C)
        Set<String> factors = request.getOptions().stream()
                .map(CreateDiscOptionRequest::getDiscFactor)
                .collect(Collectors.toSet());
        if (factors.size() != 4) {
            throw new AppException(ErrorCode.INVALID_DISC_STRUCTURE); // Trùng factor
        }

        // 3. Tạo Question
        DiscQuestion question = DiscQuestion.builder()
                .discTest(discTest)
                .code(request.getCode())
                .content(request.getContent())
                .orderIndex(request.getOrderIndex())
                .required(true)
                .status(DiscQuestionStatus.ACTIVE)
                .build();

        question = discQuestionRepository.save(question);

        // 4. Tạo Options (Tối ưu dùng saveAll)
        List<DiscOption> optionEntities = new ArrayList<>();
        for (CreateDiscOptionRequest optReq : request.getOptions()) {
            DiscOption option = DiscOption.builder()
                    .question(question) // Quan trọng: Link ID
                    .content(optReq.getContent())
                    .discFactor(optReq.getDiscFactor()) // Enum hoặc String
                    .weight(optReq.getWeight() != null ? optReq.getWeight() : 1)
                    .isDeleted(false)
                    .build();
            optionEntities.add(option);
        }
        discOptionRepository.saveAll(optionEntities); // 1 Lệnh Insert Batch tốt hơn

        // B1: Gán danh sách options vừa lưu (đã có ID) vào object question trong bộ nhớ
        question.setOptions(optionEntities);

        // B2: Gọi hàm convert để trả về đầy đủ dữ liệu (ID, Content, Options...)
        return convertToFullMap(question);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuestion(Long questionId, UpdateDiscQuestionRequest request) {
        // 1. Tìm câu hỏi
        DiscQuestion question = discQuestionRepository.findById(questionId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_QUESTION_NOT_FOUND));

        // 2. Cập nhật thông tin cơ bản của Question
        if (request.getContent() != null) question.setContent(request.getContent());
        if (request.getOrderIndex() != null) question.setOrderIndex(request.getOrderIndex());
        if (request.getCode() != null) question.setCode(request.getCode());
        if (request.getRequired() != null) question.setRequired(request.getRequired()); // Cập nhật thêm nếu cần

        // 3. CẬP NHẬT OPTIONS (Xử lý toàn diện: Thêm - Sửa - Xóa)
        if (request.getOptions() != null) { // Bỏ check !isEmpty() để cho phép xóa hết option nếu gửi mảng rỗng

            // A. Lấy danh sách hiện tại trong DB (Nên dùng getOptions() từ entity nếu có quan hệ @OneToMany)
            List<DiscOption> currentOptions = question.getOptions();
            // Hoặc: discOptionRepository.findAllByQuestionId(questionId);

            // B. Lấy danh sách ID từ Frontend gửi lên (chỉ lấy những cái có ID - tức là cần giữ lại)
            Set<Long> keptIds = request.getOptions().stream()
                    .map(UpdateDiscOptionRequest::getId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            // C. [QUAN TRỌNG] XÓA các option có trong DB nhưng KHÔNG có trong danh sách mới
            List<DiscOption> toDelete = currentOptions.stream()
                    .filter(opt -> !keptIds.contains(opt.getId()))
                    .collect(Collectors.toList());

            if (!toDelete.isEmpty()) {
                currentOptions.removeAll(toDelete);       // Xóa khỏi danh sách liên kết
                discOptionRepository.deleteAll(toDelete); // Xóa cứng khỏi Database
            }

            // D. DUYỆT ĐỂ THÊM MỚI HOẶC CẬP NHẬT
            for (UpdateDiscOptionRequest optReq : request.getOptions()) {
                if (optReq.getId() == null) {
                    // --- TRƯỜNG HỢP 1: THÊM MỚI (ID là null) ---
                    DiscOption newOpt = DiscOption.builder()
                            .question(question) // Quan trọng: Phải set cha
                            .content(optReq.getContent())
                            .discFactor(optReq.getDiscFactor())
                            .weight(optReq.getWeight())
                            .build();
                    currentOptions.add(newOpt);
                } else {
                    // --- TRƯỜNG HỢP 2: CẬP NHẬT (ID tồn tại) ---
                    DiscOption existingOpt = currentOptions.stream()
                            .filter(o -> o.getId().equals(optReq.getId()))
                            .findFirst()
                            .orElse(null);

                    if (existingOpt != null) {
                        existingOpt.setContent(optReq.getContent());
                        existingOpt.setDiscFactor(optReq.getDiscFactor());
                        existingOpt.setWeight(optReq.getWeight());
                    }
                }
            }
        }

        // 4. Lưu Question (Cascade sẽ tự lưu các option mới/sửa trong currentOptions)
        discQuestionRepository.save(question);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateQuestionStatus(Long questionId, DiscQuestionStatus status) {
        // 1. Tìm câu hỏi
        DiscQuestion question = discQuestionRepository.findById(questionId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_QUESTION_NOT_FOUND));

        // 2. Cập nhật trạng thái
        // (active, disabled / draft tùy vào Enum của bạn)
        question.setStatus(status);

        // 3. Lưu xuống DB
        discQuestionRepository.save(question);
    }

    @Override
    @Transactional(readOnly = true) // Tối ưu hiệu năng cho thao tác đọc
    public List<DiscQuestionResponse> getQuestionsByTemplateId(Long templateId) {
        // 1. Kiểm tra Template tồn tại (Tuỳ chọn, để báo lỗi rõ ràng hơn)
        if (!discTestRepository.existsById(templateId)) {
            throw new RuntimeException("Bài test không tồn tại với ID: " + templateId);
        }

        // 2. Lấy danh sách câu hỏi từ DB (đã sort theo OrderIndex)
        List<DiscQuestion> questions = discQuestionRepository.findAllByDiscTestIdOrderByIdAsc(templateId);

        // 3. Map Entity -> DTO Response
        return questions.stream().map(question -> {

            // 3.1 Map danh sách Options con (Entity -> DTO)
            List<DiscOptionResponse> optionResponses = question.getOptions().stream()
                    .map(opt -> DiscOptionResponse.builder()
                            .id(opt.getId())
                            .content(opt.getContent())
                            .discFactor(opt.getDiscFactor()) // Enum -> String
                            .weight(opt.getWeight())
                            .build())
                    .collect(Collectors.toList());

            // 3.2 Map Question (Khớp với DiscQuestionResponse của bạn)
            return DiscQuestionResponse.builder()
                    .id(question.getId())
                    .code(question.getCode())          // Map trường code
                    .content(question.getContent())
                    .orderIndex(question.getOrderIndex())
                    .required(question.getRequired()) // Map isRequired (Entity) -> required (DTO)
                    .status(question.getStatus())      // Map trường status
                    .options(optionResponses)          // Gán danh sách options đã map ở trên
                    .build();

        }).collect(Collectors.toList());
    }


    @Override
    @Transactional // QUAN TRỌNG: Phải có @Transactional để thực hiện rollback nếu lỗi
    public DiscImportResponse importQuestions(User user, Long templateId, MultipartFile file, String mode) {
        // 1. Lấy thông tin bài Test
        DiscTest discTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        // [LOGIC MỚI]: Nếu người dùng chọn GHI ĐÈ (OVERWRITE), dọn sạch dữ liệu cũ
        if ("OVERWRITE".equalsIgnoreCase(mode)) {
            List<DiscQuestion> oldQuestions = discQuestionRepository.findAllByDiscTestIdOrderByIdAsc(templateId);
            for (DiscQuestion q : oldQuestions) {
                List<DiscOption> oldOptions = discOptionRepository.findAllByQuestionId(q.getId());
                if (!oldOptions.isEmpty()) {
                    discOptionRepository.deleteAll(oldOptions);
                }
            }
            if (!oldQuestions.isEmpty()) {
                discQuestionRepository.deleteAll(oldQuestions);
            }
        }

        int total = 0;
        int success = 0;
        int failed = 0;
        List<String> errorLogs = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Bỏ qua Header

                total++; // Tổng số dòng đã quét qua (trừ header)
                try {
                    String qCode = getCellValue(row, 0);
                    String qContent = getCellValue(row, 1);
                    String optD = getCellValue(row, 2);
                    String optI = getCellValue(row, 3);
                    String optS = getCellValue(row, 4);
                    String optC = getCellValue(row, 5);

                    if (qContent.isEmpty() || optD.isEmpty() || optI.isEmpty() || optS.isEmpty() || optC.isEmpty()) {
                        throw new Exception("Thiếu dữ liệu bắt buộc");
                    }

                    DiscQuestion question = DiscQuestion.builder()
                            .discTest(discTest)
                            .code(qCode.isEmpty() ? "AUTO-" + System.currentTimeMillis() + "-" + total : qCode)
                            .content(qContent)
                            .orderIndex(total)
                            .required(true)
                            .status(DiscQuestionStatus.ACTIVE)
                            .build();

                    discQuestionRepository.save(question);

                    saveImportOption(question, optD, "D");
                    saveImportOption(question, optI, "I");
                    saveImportOption(question, optS, "S");
                    saveImportOption(question, optC, "C");

                    success++;

                } catch (Exception e) {
                    failed++;
                    errorLogs.add("Dòng " + (row.getRowNum() + 1) + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }

        // --- LƯU LOG VÀO DB ---
        DiscQuestionImportLog importLog = DiscQuestionImportLog.builder()
                .discTest(discTest)
                .fileName(file.getOriginalFilename()) // Tên file Excel
                .importedBy(user)              // User thực hiện
                .totalQuestions(total)
                .successCount(success)
                .failedCount(failed)
                .build();

        discQuestionImportLogRepository.save(importLog);

        Map<String, Object> details = Map.of(
                "fileName", file.getOriginalFilename(),
                "success", success,
                "failed", failed,
                "mode", mode
        );
        auditlogService.logAction(user.getId(), "IMPORT_DISC_QUESTIONS", "DiscTest", templateId, null, details);

        return DiscImportResponse.builder()
                .total(total)
                .success(success)
                .failed(failed)
                .errors(errorLogs)
                .build();
    }

    // --- Helper Methods ---

    // Hàm đọc giá trị Cell an toàn
    private String getCellValue(Row row, int index) {
        Cell cell = row.getCell(index);
        if (cell == null) return "";

        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue().trim();
            case NUMERIC: return String.valueOf((int) cell.getNumericCellValue());
            default: return "";
        }
    }

    // Hàm lưu Option nhanh
    private void saveImportOption(DiscQuestion question, String content, String factor) {
        DiscOption option = DiscOption.builder()
                .question(question)
                .content(content)
                .discFactor(factor)
                .weight(1) // Mặc định là 1 cho bài test chuẩn
                .isDeleted(false)
                .build();
        discOptionRepository.save(option);
    }

    @Override
    @Transactional
    public Map<String, Object> createScoringRule(User user, Long templateId, CreateDiscScoringRuleRequest request) {
        // 1. Tìm bài Test
        DiscTest discTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        // 2. Logic TỰ ĐỘNG TÍNH VERSION
        Integer currentMaxVersion = discScoringRuleRepository.findMaxVersionByTestId(templateId);
        int nextVersion = (currentMaxVersion != null) ? currentMaxVersion + 1 : 1;

        // 3. Logic kích hoạt
        boolean isActive = request.getIsActive() != null ? request.getIsActive() : false;

        if (isActive) {
            List<DiscScoringRule> activeRules = discScoringRuleRepository.findAllByDiscTestIdAndIsActiveTrue(templateId);
            if (!activeRules.isEmpty()) {
                activeRules.forEach(r -> r.setIsActive(false));
                discScoringRuleRepository.saveAll(activeRules);
            }
        }

        // 4. Tạo Rule mới
        DiscScoringRule rule = DiscScoringRule.builder()
                .discTest(discTest)
                .name(request.getName())
                .description(request.getDescription())
                .version(nextVersion)
                .type(request.getType() != null ? request.getType() : "28_POINTS")
                .ruleConfig(request.getRuleConfig())
                .isActive(isActive)
                .createdBy(user)
                .build();

        rule = discScoringRuleRepository.save(rule);

        // [LOGGING] Ghi log hành động tạo mới
        // oldVal = null, newVal = thông tin rule vừa tạo (dùng toString hoặc ghép chuỗi)
        String newVal = String.format("Version: %d, Name: %s, Active: %s", rule.getVersion(), rule.getName(), rule.getIsActive());
        auditlogService.logAction(null, "CREATE_DISC_SCORING_RULE", "DiscScoringRule", rule.getId(), null, newVal);

        // 5. Trả về kết quả
        Map<String, Object> result = new HashMap<>();
        result.put("id", rule.getId());
        result.put("version", rule.getVersion());

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateScoringRule(User user, Long templateId, Long ruleId, UpdateDiscScoringRuleRequest request) {
        // 1. Tìm Rule cần sửa
        DiscScoringRule rule = discScoringRuleRepository.findById(ruleId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_RULE_NOT_FOUND));

        // [QUAN TRỌNG] Kiểm tra xem Rule có thuộc Template này không
        if (!rule.getDiscTest().getId().equals(templateId)) {
            throw new AppException(ErrorCode.RULE_INVALID_TEMPLATE); // "Rule không thuộc template này"
        }

        // [LOGGING] Snapshot trạng thái cũ (nếu cần audit log)
        // String oldVal = rule.toString();

        // 2. Cập nhật thông tin cơ bản
        if (request.getName() != null && !request.getName().isBlank()) {
            rule.setName(request.getName());
        }

        if (request.getDescription() != null) {
            rule.setDescription(request.getDescription());
        }

        if (request.getRuleConfig() != null) {
            // (Optional) Nên validate chuỗi JSON này có đúng format không trước khi lưu
            rule.setRuleConfig(request.getRuleConfig());
        }

        // 3. Logic xử lý isActive (Độc quyền)
        if (request.getIsActive() != null) {
            boolean newActiveStatus = request.getIsActive();

            // Nếu user muốn BẬT rule này lên -> Phải TẮT các rule khác đi
            if (newActiveStatus) {
                // Sử dụng luôn tham số templateId đã truyền vào (Không cần lấy lại từ rule)
                List<DiscScoringRule> activeRules = discScoringRuleRepository.findAllByDiscTestIdAndIsActiveTrue(templateId);

                List<DiscScoringRule> rulesToDeactivate = activeRules.stream()
                        .filter(r -> !r.getId().equals(ruleId)) // Trừ chính nó ra (dù nó chưa active nhưng cứ lọc cho chắc)
                        .peek(r -> r.setIsActive(false))
                        .toList();

                if (!rulesToDeactivate.isEmpty()) {
                    discScoringRuleRepository.saveAll(rulesToDeactivate);
                }
            }
            // Nếu user muốn TẮT rule này đi -> Thì cứ tắt thôi, không ảnh hưởng ai

            rule.setIsActive(newActiveStatus);
        }

        // 4. Lưu thay đổi
        discScoringRuleRepository.save(rule);
    }

    @Override
    @Transactional
    public void activateScoringRule(User user, Long templateId, Long ruleId) {
        // 1. Tìm Rule
        DiscScoringRule rule = discScoringRuleRepository.findById(ruleId)
                .orElseThrow(() -> new AppException(ErrorCode.RULE_NOT_FOUND));

        // 2. [AN TOÀN] Validate xem Rule này có đúng là con của Template kia không
        if (!rule.getDiscTest().getId().equals(templateId)) {
            throw new AppException(ErrorCode.RULE_INVALID_TEMPLATE); // "Rule không thuộc template này"
        }

        // 3. Deactivate tất cả các rule khác CÙNG template
        List<DiscScoringRule> allRules = discScoringRuleRepository.findAllByDiscTestIdOrderByIdAsc(templateId);
        for (DiscScoringRule r : allRules) {
            r.setIsActive(false); // Tắt hết
        }

        // 4. Activate rule hiện tại
        rule.setIsActive(true);
        discScoringRuleRepository.saveAll(allRules); // Lưu lại
    }

    @Override
    public List<DiscScoringRuleResponse> getScoringRules(Long templateId) {
        // 1. Kiểm tra Template có tồn tại không
        if (!discTestRepository.existsById(templateId)) {
            throw new AppException(ErrorCode.DISC_TEST_NOT_FOUND);
        }

        // 2. Lấy danh sách Rule từ DB
        // (Cần đảm bảo Repository có hàm findAllByDiscTestId hoặc dùng JpaSort)
        // Ở đây tôi dùng stream sorted để code demo cho gọn, tối ưu thì sort trong DB nhé.
        List<DiscScoringRule> rules = discScoringRuleRepository.findAllByDiscTestIdOrderByIdAsc(templateId);

        // 3. Map sang DTO và Sort (Active lên đầu, sau đó đến Version cao nhất)
        return rules.stream().map(rule -> DiscScoringRuleResponse.builder()
                .id(rule.getId())
                .name(rule.getName())
                .description(rule.getDescription())
                .version(rule.getVersion())
                .type(rule.getType())
                .isActive(rule.getIsActive())
                .createdAt(rule.getCreatedAt())

                // --- [THÊM DÒNG NÀY] ---
                .ruleConfig(rule.getRuleConfig()) // Map từ Entity sang DTO
                // -----------------------

                .build()
        ).collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "template_stats", key = "#templateId", unless = "#result == null")
    public DiscTestStatsResponse getTemplateStats(Long templateId) {
        // 1. Lấy tổng số lượt thi (Dựa trên bảng DiscTestAttempt)
        long totalAttempts = discTestAttemptRepository.countByDiscTestId(templateId);

        // 2. Lấy số lượt hoàn thành
        long completed = discTestAttemptRepository.countByDiscTestIdAndStatus(templateId, DiscAttemptStatus.SUBMITTED);

        // 3. Tính tỷ lệ (Tránh chia cho 0)
        double rate = (totalAttempts == 0) ? 0 : ((double) completed / totalAttempts) * 100;
        // Làm tròn 1 chữ số thập phân
        double roundedRate = Math.round(rate * 10.0) / 10.0;

        // 4. Tìm nhóm tính cách phổ biến nhất
        // Logic: Query bảng Result, Group by type, Order by count DESC, Limit 1
        String popularType = discResultRepository.findMostPopularTypeByTemplateId(templateId);
        if (popularType == null) {
            popularType = "Chưa có dữ liệu";
        }

        return DiscTestStatsResponse.builder()
                .totalAttempts(totalAttempts)
                .completed(completed)
                .completionRate(roundedRate)
                .popularType(translateDiscType(popularType)) // Hàm dịch D,I,S,C sang tiếng Việt
                .build();
    }

    // Hàm phụ trợ dịch (nếu cần)
    private String translateDiscType(String type) {
        switch (type) {
            case "D": return "D (Người thống trị)";
            case "I": return "I (Người ảnh hưởng)";
            case "S": return "S (Người kiên định)";
            case "C": return "C (Người tuân thủ)";
            default: return type;
        }
    }

    @Override
    public Page<DiscTestAttemptResponse> filterAttempts(DiscAttemptFilterRequest request, Pageable pageable) {

        // 1. Xử lý Logic tìm kiếm User ID trước (Workaround cho việc không Join bảng)
        List<Long> matchedUserIds = null;
        if (request.getKeyword() != null && !request.getKeyword().trim().isEmpty()) {
            // Tìm tất cả user id có email khớp keyword
            matchedUserIds = userService.findUserIdsByEmailContaining(request.getKeyword().trim());

            // Nếu tìm theo từ khóa mà không thấy user nào -> Trả về rỗng luôn (khỏi query attempt làm gì)
            if (matchedUserIds.isEmpty()) {
                return Page.empty(pageable);
            }
        }

        // 2. Xây dựng Specification (Bộ lọc động)
        // Biến final để dùng trong lambda
        List<Long> finalMatchedUserIds = matchedUserIds;

        Specification<DiscTestAttempt> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // A. Lọc theo User ID (Chính xác) - Ưu tiên cao nhất
            if (request.getUserId() != null) {
                predicates.add(cb.equal(root.get("userId"), request.getUserId()));
            }
            // B. Lọc theo Keyword (Danh sách ID tìm được ở bước 1)
            else if (finalMatchedUserIds != null) {
                predicates.add(root.get("userId").in(finalMatchedUserIds));
            }

            // C. Lọc theo Template ID
            if (request.getTemplateId() != null) {
                predicates.add(cb.equal(root.get("discTest").get("id"), request.getTemplateId()));
            }

            // D. Lọc theo Status (Khắc phục lỗi 42P18 ở đây)
            // Chỉ khi status KHÁC NULL thì mới add điều kiện -> Postgres không bao giờ bị lỗi type
            if (request.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), request.getStatus()));
            }

            // E. Lọc theo Ngày tháng
            if (request.getDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), request.getDateFrom().atStartOfDay()));
            }
            if (request.getDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), request.getDateTo().atTime(23, 59, 59)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // 3. Gọi Repository với Specification
        Page<DiscTestAttempt> pageResult = discTestAttemptRepository.findAll(spec, pageable);

        if (pageResult.isEmpty()) {
            return Page.empty(pageable);
        }

        // 4. Lấy thông tin User chi tiết để hiển thị (Giữ nguyên code tối ưu cũ)
        List<Long> userIdsToFetch = pageResult.getContent().stream()
                .map(DiscTestAttempt::getUserId)
                .distinct()
                .toList();

        Map<Long, User> userMap = userService.findAllById(userIdsToFetch).stream()
                .collect(Collectors.toMap(User::getId, user -> user));

        // 5. Map Entity -> Response DTO (Giữ nguyên)
        return pageResult.map(attempt -> {
            User user = userMap.get(attempt.getUserId());
            String displayEmail = (user != null) ? user.getEmail() : "Unknown";

            return DiscTestAttemptResponse.builder()
                    .id(attempt.getId())
                    .templateId(attempt.getDiscTest().getId())
                    .templateTitle(attempt.getDiscTest().getTitle())
                    .userId(attempt.getUserId())
                    .email(displayEmail)
                    .status(attempt.getStatus())
                    .dominantFactor(getDominantFactorFromJson(attempt.getBasicResult()))
                    .resultLevel(attempt.getResultLevel() != null ? attempt.getResultLevel().name() : null)
                    .createdAt(attempt.getCreatedAt())
                    .updatedAt(attempt.getUpdatedAt())
                    .build();
        });
    }

    // Helper method (đã viết ở bước trước)
    private String getDominantFactorFromJson(Map<String, Object> json) {
        if (json == null || !json.containsKey("dominant")) return null;
        return String.valueOf(json.get("dominant"));
    }

    @Override
    public DiscTestAttemptDetailResponse getAttemptDetail(Long attemptId) {
        // 1. Tìm bài làm gốc
        DiscTestAttempt attempt = discTestAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new AppException(ErrorCode.ATTEMPT_NOT_FOUND));

        // 2. Lấy User Email/Info
        String email = "Unknown";
        // Giả sử bạn có userService hoặc userRepository inject vào
        try {
            if (userService.existsById(attempt.getUserId())) {
                email = userService.findById(attempt.getUserId()).getEmail();
            }
        } catch (Exception e) {
            log.warn("Cannot fetch user email for attempt {}", attemptId);
        }

        // =================================================================
        // PHẦN 1: LẤY DỮ LIỆU BỔ TRỢ (HOLLAND & SURVEY)
        // =================================================================

        // A. Lấy Holland Code
        String hollandCode = null;
        if (Boolean.TRUE.equals(attempt.getDiscTest().getHasHollandTest())) {
            var hollandOpt = hollandResultRepository.findByDiscAttemptId(attemptId);
            if (hollandOpt.isPresent()) {
                hollandCode = hollandOpt.get().getHollandCode();
            }
        }

        // B. Lấy Survey Chi Tiết (Ghép Câu hỏi + Câu trả lời)
        List<SurveyDetailDto> surveyDetails = new ArrayList<>();
        if (attempt.getDiscTest().getLinkedSurveyId() != null) {
            Long surveyId = attempt.getDiscTest().getLinkedSurveyId();

            // B.1 Lấy câu trả lời của User (JSON -> Map)
            Map<String, Object> userAnswersMap = new HashMap<>();
            var surveyResOpt = surveyResponseRepository.findByDiscAttemptId(attemptId);

            if (surveyResOpt.isPresent()) {
                try {
                    userAnswersMap = objectMapper.readValue(
                            surveyResOpt.get().getAnswersJson(),
                            new TypeReference<Map<String, Object>>() {}
                    );
                } catch (Exception e) {
                    log.error("Lỗi parse JSON Survey của attempt {}", attemptId, e);
                }
            }

            // B.2 Lấy danh sách câu hỏi gốc từ DB (Để lấy được cái Title câu hỏi)
            // Quan trọng: Phải sort theo orderIndex để hiển thị đúng thứ tự
            List<SurveyQuestion> questions = surveyQuestionRepository.findBySurveyIdOrderByOrderIndexAsc(surveyId);

            // B.3 Ghép (Mapping)
            for (SurveyQuestion q : questions) {
                // Lấy câu trả lời tương ứng với ID câu hỏi (ép về String để so khớp Key JSON)
                Object answer = userAnswersMap.get(q.getId().toString());

                // Chỉ add vào list nếu user có trả lời (hoặc add hết tùy nhu cầu)
                if (answer != null) {
                    surveyDetails.add(SurveyDetailDto.builder()
                            .questionId(q.getId())
                            .questionText(q.getQuestionText()) // <--- Lấy được tiêu đề rồi!
                            .answerContent(answer)
                            .build());
                }
            }
        }

        // =================================================================
        // PHẦN 2: LẤY DỮ LIỆU CÂU TRẢ LỜI DISC (BULK FETCH OPTIMIZATION)
        // =================================================================

        // Lấy danh sách câu trả lời thô (chỉ có ID)
        List<DiscAnswer> answers = discAnswerRepository.findAllByDiscTestAttemptId(attemptId);

        // B2.1: Gom tất cả questionId cần lấy
        Set<Long> questionIds = answers.stream().map(DiscAnswer::getQuestionId).collect(Collectors.toSet());

        // B2.2: Gom tất cả optionId (cả most và least) cần lấy
        Set<Long> optionIds = answers.stream()
                .flatMap(a -> Stream.of(a.getMostOptionId(), a.getLeastOptionId()))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // B2.3: Query DB 1 lần để lấy Map dữ liệu (Tránh query trong vòng lặp)
        Map<Long, DiscQuestion> questionMap = discQuestionRepository.findAllById(questionIds).stream()
                .collect(Collectors.toMap(DiscQuestion::getId, q -> q));

        Map<Long, DiscOption> optionMap = discOptionRepository.findAllById(optionIds).stream()
                .collect(Collectors.toMap(DiscOption::getId, o -> o));

        // B2.4: Map sang DTO chi tiết
        List<DiscAnswerResponse> answerResponses = answers.stream()
                .map(ans -> {
                    DiscQuestion q = questionMap.get(ans.getQuestionId());
                    DiscOption most = optionMap.get(ans.getMostOptionId());
                    DiscOption least = optionMap.get(ans.getLeastOptionId());

                    return DiscAnswerResponse.builder()
                            .questionId(ans.getQuestionId())
                            .questionContent(q != null ? q.getContent() : "Câu hỏi đã bị xóa")

                            .mostOptionId(ans.getMostOptionId())
                            .mostOptionContent(most != null ? most.getContent() : null)
                            .mostFactor(most != null ? most.getDiscFactor().toString() : null)

                            .leastOptionId(ans.getLeastOptionId())
                            .leastOptionContent(least != null ? least.getContent() : null)
                            .leastFactor(least != null ? least.getDiscFactor().toString() : null)
                            .build();
                })
                .toList();

        // =================================================================
        // PHẦN 3: TRẢ VỀ KẾT QUẢ CUỐI CÙNG
        // =================================================================
        return DiscTestAttemptDetailResponse.builder()
                .id(attempt.getId())
                .userId(attempt.getUserId())
                .email(email)
                .templateId(attempt.getDiscTest().getId())
                .templateTitle(attempt.getDiscTest().getTitle())
                .status(attempt.getStatus())
                .resultLevel(attempt.getResultLevel())
                .createdAt(attempt.getCreatedAt())

                // Các kết quả tính toán
                .rawScore(attempt.getRawScore())
                .basicResult(attempt.getBasicResult())

                // Các dữ liệu chi tiết vừa lấy được
                .answers(answerResponses)       // Chi tiết trắc nghiệm DISC
                .hollandCode(hollandCode)       // Mã Holland
                .surveyDetails(surveyDetails)   // List câu hỏi & trả lời Survey (Có tiêu đề)

                .build();
    }

    @Override
    @Transactional
    public void unlockResult(Long attemptId, DiscUnlockResultRequest request) {
        // 1. Tìm & Update trạng thái Attempt
        DiscTestAttempt attempt = discTestAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new AppException(ErrorCode.ATTEMPT_NOT_FOUND));

        var oldLevel = attempt.getResultLevel();
        attempt.setResultLevel(request.getLevel());
        discTestAttemptRepository.save(attempt);

        // 2. TRIGGER AI: Chỉ chạy khi nâng cấp lên FULL
        if (request.getLevel() == DiscResultLevel.FULL) {
            // Gọi Service chạy ngầm (Fire-and-forget)
            discAiGenerationService.generateReportAsync(attemptId);
        }

        // 3. Log Audit
        auditlogService.logAction(null, "UNLOCK_DISC_RESULT", "DiscTestAttempt", attemptId, oldLevel, request.getLevel());
    }

    @Override
    @Transactional // Để lưu token nếu phải tạo mới
    public String getShareToken(Long templateId) {
        DiscTest test = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        // Chỉ cho phép bài PRIVATE_LINK
        if (test.getAccessLevel() != AccessLevel.PRIVATE_LINK) {
            throw new AppException(ErrorCode.DISC_NOT_PRIVATE); // Bạn cần define thêm ErrorCode này
        }

        // Lazy generation: Nếu chưa có thì tạo mới
        if (test.getShareToken() == null || test.getShareToken().isEmpty()) {
            test.setShareToken(UUID.randomUUID().toString());
            discTestRepository.save(test);
        }

        return test.getShareToken();
    }

    @Override
    @Transactional // Quan trọng: Để đảm bảo dữ liệu được commit xuống DB
    public String regenerateShareToken(Long templateId) {
        // 1. Tìm bài test
        DiscTest test = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));


        // 2. Chỉ cho phép làm mới nếu là bài PRIVATE_LINK
        // (Nếu bài OPEN hoặc INTERNAL thì không cần token làm gì)
        if (test.getAccessLevel() != AccessLevel.PRIVATE_LINK) {
            throw new AppException(ErrorCode.DISC_NOT_PRIVATE);
        }
        String oldToken = test.getShareToken();
        // 3. Tạo Token mới (Ghi đè token cũ)
        String newToken = UUID.randomUUID().toString();
        test.setShareToken(newToken);

        // 4. Lưu xuống DB
        discTestRepository.save(test);

        auditlogService.logAction(null, "REGENERATE_SHARE_TOKEN", "DiscTest", templateId, oldToken, test.getShareToken());

        return newToken;
    }

    @Override
    @Transactional
    public void deleteQuestion(Long templateId, Long questionId) {
        // 1. Tìm câu hỏi cần xóa
        DiscQuestion question = discQuestionRepository.findById(questionId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_QUESTION_NOT_FOUND));

        // 2. [AN TOÀN] Kiểm tra xem câu hỏi này có đúng là thuộc về bài test templateId kia không
        // Tránh trường hợp người dùng đoán ID và xóa câu hỏi của bài test khác
        if (!question.getDiscTest().getId().equals(templateId)) {
            throw new AppException(ErrorCode.DISC_QUESTION_INVALID); // Hoặc lỗi: Câu hỏi không thuộc bài test này
        }

        // 3. Thực hiện xóa
        discQuestionRepository.delete(question);

        // (Tùy chọn) Nếu bạn muốn đánh lại số thứ tự (Order Index) sau khi xóa thì làm ở đây
        // Nhưng thường không cần thiết lắm, để lỗ hổng index cũng được.
    }

    @Override
    public Page<DiscReportListResponse> getReports(String statusStr, String keyword, String fromDateStr, String toDateStr, int page, int size, Long currentUserId) {

        Pageable pageable = PageRequest.of(page, size);

        // 1. Xử lý Status
        ReportStatus statusEnum = safeConvertEnum(statusStr, ReportStatus.class);
        String statusDbValue = (statusEnum != null) ? statusEnum.name() : null;

        // 2. Xử lý Keyword (Thêm % để dùng toán tử LIKE trong SQL)
        String keywordParam = (keyword != null && !keyword.trim().isEmpty())
                ? "%" + keyword.trim().toLowerCase() + "%"
                : null;

        // 3. Xử lý Ngày tháng
        LocalDateTime fromDate = null;
        LocalDateTime toDate = null;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        try {
            if (fromDateStr != null && !fromDateStr.trim().isEmpty()) {
                fromDate = LocalDate.parse(fromDateStr, formatter).atStartOfDay(); // Lấy 00:00:00
            }
            if (toDateStr != null && !toDateStr.trim().isEmpty()) {
                toDate = LocalDate.parse(toDateStr, formatter).atTime(LocalTime.MAX); // Lấy 23:59:59
            }
        } catch (Exception e) {
            // Log lỗi nhưng không làm chết chương trình nếu parse sai
            System.out.println("Lỗi parse ngày tháng: " + e.getMessage());
        }

        // 4. Tính thời gian hết hạn khóa (15 phút trước)
        LocalDateTime expiryTime = LocalDateTime.now().minusMinutes(15);

        // 5. Gọi Query có chứa tham số lọc mới
        Page<DiscReportProjection> projPage = detailedReportRepository.findAvailableReportsWithFilters(
                statusDbValue,
                keywordParam,
                fromDate,
                toDate,
                currentUserId,
                expiryTime,
                pageable
        );

        // 6. Map Projection -> DTO Response
        return projPage.map(p -> new DiscReportListResponse(
                p.getReportId(),
                p.getAttemptId(),
                p.getUserName(),
                p.getEmail(),
                p.getDominantType(),
                safeConvertEnum(p.getTargetType(), DiscTargetType.class),
                safeConvertEnum(p.getStatus(), ReportStatus.class),
                p.getCreatedAt()
        ));
    }

    private <T extends Enum<T>> T safeConvertEnum(String value, Class<T> enumClass) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Enum.valueOf(enumClass, value);
        } catch (IllegalArgumentException e) {
            // Log warning nếu cần: log.warn("Invalid enum value: {}", value);
            return null;
        }
    }

    @Override
    public AdminDiscReportDetailResponse getReportDetail(Long reportId) {
        // 1. Tìm Report
        DiscDetailedReport report = detailedReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        // 2. Lấy thông tin Attempt gốc
        Long attemptId = report.getDiscTestAttemptId();
        DiscTestAttempt attempt = discTestAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        // 3. Lấy tên User (Giữ nguyên logic của bạn)
        String userName = "Unknown User";
        try {
            var user = userService.findById(attempt.getUserId());
            if (user != null) {
                userName = user.getFullName(); // Hoặc userService.getMyInfo(user).getFullName();
            }
        } catch (Exception e) {
            log.warn("Cannot fetch user name: {}", e.getMessage());
        }

        String dominantType = null;
        Map<String, Object> discScores = null;

        if (attempt.getBasicResult() != null) {
            // Lấy dominant_type từ trong JSON basicResult
            // Key có thể là "dominant_type" hoặc "dominant" tùy lúc bạn lưu
            if (attempt.getBasicResult().containsKey("dominant_type")) {
                dominantType = (String) attempt.getBasicResult().get("dominant_type");
            } else if (attempt.getBasicResult().containsKey("dominant")) {
                dominantType = (String) attempt.getBasicResult().get("dominant");
            }

            // Lấy điểm số biểu đồ từ trong JSON basicResult
            if (attempt.getBasicResult().containsKey("chart_scores")) {
                discScores = (Map<String, Object>) attempt.getBasicResult().get("chart_scores");
            }
        }

        // --- [THÊM MỚI] LẤY DỮ LIỆU CONTEXT (HOLLAND & SURVEY) ---

        // A. Lấy mã Holland
        String hollandCode = null;
        if (Boolean.TRUE.equals(attempt.getDiscTest().getHasHollandTest())) {
            var hollandOpt = hollandResultRepository.findByDiscAttemptId(attemptId);
            if (hollandOpt.isPresent()) {
                hollandCode = hollandOpt.get().getHollandCode();
            }
        }

        // B. Lấy câu trả lời Survey
        Map<String, Object> surveyAnswers = null;
        if (attempt.getDiscTest().getLinkedSurveyId() != null) {
            var surveyOpt = surveyResponseRepository.findByDiscAttemptId(attemptId);
            if (surveyOpt.isPresent()) {
                try {
                    // Parse JSON String trong DB thành Map để trả về Frontend
                    surveyAnswers = objectMapper.readValue(
                            surveyOpt.get().getAnswersJson(),
                            new TypeReference<Map<String, Object>>() {}
                    );
                } catch (Exception e) {
                    log.error("Lỗi parse Survey JSON: {}", e.getMessage());
                }
            }
        }
        // ---------------------------------------------------------

        // 4. Xử lý logic "Pre-fill" (Giữ nguyên)
        Map<String, Object> humanContent = report.getHumanEditedContent();
        if (humanContent == null || humanContent.isEmpty()) {
            humanContent = report.getAiGeneratedContent();
        }

        // 5. Trả về DTO (Map thêm các trường mới)
        return AdminDiscReportDetailResponse.builder()
                .id(report.getId())
                .attemptId(attempt.getId())
                .userName(userName)
                .status(report.getStatus().toString())

                // Map dữ liệu Context
                .targetType(attempt.getDiscTest().getTargetType().toString())
                .dominantType(dominantType) // <--- Đã lấy từ JSON
                .discScores(discScores)     // <--- Đã lấy từ JSON
                .hollandCode(hollandCode)
                .surveyAnswers(surveyAnswers)

                .aiGeneratedContent(report.getAiGeneratedContent())
                .humanEditedContent(report.getHumanEditedContent() != null ? report.getHumanEditedContent() : report.getAiGeneratedContent())
                .build();
    }

    @Override
    @Transactional
    public void updateReport(Long reportId, AdminUpdateReportRequest request, Long adminId) {
        // 1. Tìm bản ghi Report
        DiscDetailedReport report = detailedReportRepository.findById(reportId)
                .orElseThrow(() -> new AppException(ErrorCode.REPORT_NOT_FOUND));

        // 2. Cập nhật nội dung (Human Edit)
        if (request.getHumanEditedContent() != null) {
            report.setHumanEditedContent(request.getHumanEditedContent());
        }

        // 3. Xử lý Action
        String action = request.getAction() != null ? request.getAction().toLowerCase() : "save_draft";

        if ("publish".equals(action)) {
            log.warn("Vao day roi");
            // --- A. LOGIC PUBLISH ---
            report.setStatus(ReportStatus.PUBLISHED);
            report.setReviewedBy(adminId);
            report.setReviewedAt(LocalDateTime.now());

            detailedReportRepository.save(report);


            // --- B. INVALIDATE CACHE CLOUD (QUAN TRỌNG NHẤT) ---
            // Lấy Attempt liên quan
            var attempt = discTestAttemptRepository.findById(report.getDiscTestAttemptId())
                    .orElseThrow(() -> new RuntimeException("Data integrity error: Attempt not found"));

            // Kiểm tra và xóa file cũ (Đã sửa logic cho Cloud)
            if (attempt.getReportPdfPath() != null) {
                // Đường dẫn lúc này là URL Cloudinary (http...), nên không dùng java.nio.file.Paths nữa
                log.info("Admin updated report -> Removing old PDF cloud URL cache: " + attempt.getReportPdfPath());

                // Ghi chú: Nếu sau này Interface FileStorageService của bạn viết thêm hàm xóa file (deleteFile),
                // bạn có thể gọi ở đây để dọn rác trên Cloudinary:
                // fileStorageService.deleteFile(attempt.getReportPdfPath());

                // Xóa đường dẫn trong Database để lần sau ClientService tự tạo lại bản mới nhất
                attempt.setReportPdfPath(null);
                discTestAttemptRepository.save(attempt);
            }
            log.warn("Vao day roi 2");
            // --- C. GỬI EMAIL ---
            clientDiscTestService.sendReportToEmail(attempt.getUserId(), attempt.getId());


        } else {
            // --- LOGIC SAVE DRAFT ---
            report.setStatus(ReportStatus.PENDING_REVIEW);
            detailedReportRepository.save(report);
        }
    }

    @Override
    @Transactional
    public void regenerateReport(Long reportId) {
        // 1. Tìm bản ghi Report
        DiscDetailedReport report = detailedReportRepository.findById(reportId)
                .orElseThrow(() -> new AppException(ErrorCode.REPORT_NOT_FOUND));

        // 2. Reset trạng thái về GENERATING
        // Để Admin thấy giao diện loading ngay lập tức
        report.setStatus(ReportStatus.GENERATING);
        report.setErrorLog(null); // Xóa log lỗi cũ (nếu có)
        // Lưu ý: Không xóa human_edited_content để tránh mất dữ liệu nếu Admin lỡ tay bấm nhầm

        detailedReportRepository.save(report);

        // 3. Kích hoạt Job AI (Chạy ngầm)
        // Hàm này cần attemptId, ta lấy từ report ra
        Long attemptId = report.getDiscTestAttemptId(); // Hoặc report.getDiscTestAttempt().getId() tùy entity của bạn

        discAiGenerationService.generateReportAsync(attemptId);
    }

    @Override
    public List<DiscTemplateResponse> getInternalTemplates() {
        // 1. Lấy tất cả bài test có access_level = INTERNAL và status = PUBLISHED
        List<DiscTest> tests = discTestRepository.findAllByAccessLevelAndStatus(
                AccessLevel.INTERNAL,
                DiscTestStatus.PUBLISHED
        );

        // 2. Map sang DTO
        return tests.stream()
                .map(discTestMapper::toDiscTemplateResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void acquireLock(Long reportId, Long adminId) {
        var report = detailedReportRepository.findById(reportId)
                .orElseThrow(() -> new AppException(ErrorCode.REPORT_NOT_FOUND));

        // Nếu đã có người khóa VÀ người đó không phải tôi VÀ khóa chưa hết hạn (ví dụ 15 phút)
        if (report.getLockedBy() != null
                && !report.getLockedBy().equals(adminId)
                && report.getLockedAt() != null
                && report.getLockedAt().isAfter(LocalDateTime.now().minusMinutes(15))) {

            // Tìm tên người đang khóa để báo lỗi chi tiết
            var locker = userService.getMyInfo(userService.findById(report.getLockedBy()));
            String lockerName = (locker != null) ? locker.getFullName() : "Admin khác";

            throw new RuntimeException("Báo cáo đang được chỉnh sửa bởi: " + lockerName);
        }

        // Thực hiện khóa
        report.setLockedBy(adminId);
        log.info("Admin acquired report -> Acquired locker: " + adminId);
        report.setLockedAt(LocalDateTime.now());
        detailedReportRepository.save(report);
    }

    @Override
    public void releaseLock(Long reportId, Long adminId) {
        var report = detailedReportRepository.findById(reportId)
                .orElseThrow(() -> new AppException(ErrorCode.REPORT_NOT_FOUND));

        // Chỉ người đang khóa mới được mở (hoặc admin cấp cao - tùy logic)
        if (report.getLockedBy() != null && report.getLockedBy().equals(adminId)) {
            log.info("Admin release locker -> Released locker: " + adminId);
            report.setLockedBy(null);
            report.setLockedAt(null);
            detailedReportRepository.save(report);
        }
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTemplate(Long templateId) {
        DiscTest test = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        if (test.getStatus() != DiscTestStatus.DRAFT) {
            throw new AppException(ErrorCode.DISC_ACTION_NOT_ALLOWED);
        }

        // [FIX LỖI fk_dt_parent] 0. Gỡ liên kết của các bài test con (được clone từ bài này)
        List<DiscTest> childTests = discTestRepository.findAllByParentTemplateId(templateId);
        if (childTests != null && !childTests.isEmpty()) {
            for (DiscTest child : childTests) {
                child.setParentTemplateId(null); // Cắt đứt liên kết cha-con
            }
            discTestRepository.saveAll(childTests);
        }

        // 1. Xóa các lịch sử Import Excel (Fix lỗi fk_dqil_dt)
        var importLogs = discQuestionImportLogRepository.findByDiscTestId(templateId);
        if (importLogs != null && !importLogs.isEmpty()) {
            discQuestionImportLogRepository.deleteAll(importLogs);
        }

        // 2. Xóa các Scoring Rule
        var rules = discScoringRuleRepository.findAllByDiscTestIdOrderByIdAsc(templateId);
        if (!rules.isEmpty()) discScoringRuleRepository.deleteAll(rules);

        // 3. Xóa các Câu hỏi và Đáp án
        var questions = discQuestionRepository.findAllByDiscTestIdOrderByIdAsc(templateId);
        for (DiscQuestion q : questions) {
            var options = discOptionRepository.findAllByQuestionId(q.getId());
            if (!options.isEmpty()) discOptionRepository.deleteAll(options);
        }
        if (!questions.isEmpty()) discQuestionRepository.deleteAll(questions);

        // 4. Xóa bài Test gốc
        discTestRepository.delete(test);
        auditlogService.logAction(null, "DELETE_DISC_TEMPLATE", "DiscTest", templateId, test.getCode(), "DELETED");
    }
}