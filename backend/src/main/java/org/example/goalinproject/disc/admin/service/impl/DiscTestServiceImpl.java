package org.example.goalinproject.disc.admin.service.impl;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.AuditlogService;
import org.example.goalinproject.disc.admin.dto.request.*;
import org.example.goalinproject.disc.admin.dto.response.*;
import org.example.goalinproject.disc.admin.service.DiscTestService;
import org.example.goalinproject.disc.enums.DiscAttemptStatus;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.disc.enums.AccessLevel;
import org.example.goalinproject.disc.enums.DiscQuestionStatus;
import org.example.goalinproject.disc.enums.DiscTestStatus;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.repository.*;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.cache.annotation.Cacheable;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

    @Override
    @Transactional
    public DiscTest createTemplate(CreateDiscTestRequest request) {
        // 1. Kiểm tra trùng Code
        if (discTestRepository.existsByCode(request.getCode())) {
            throw new AppException(ErrorCode.DISC_TEST_EXISTED);
        }

        // 2. Logic Giá vé vào cửa (Entry Price)
        // Với mô hình Freemium: Open và Internal thường là miễn phí vé vào.
        // Private Link có thể miễn phí hoặc thu phí tùy request.
        BigDecimal finalPrice = request.getPrice();

        if (request.getAccessLevel() == AccessLevel.internal) {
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
                .status(DiscTestStatus.draft)
                .isActive(true)
                .build();

        DiscTest savedTest = discTestRepository.save(discTest);
        auditlogService.logAction(null, "CREATE_DISC_TEMPLATE", "DiscTest", savedTest.getId(), null, savedTest);

        return savedTest;
    }

    @Override
    @Transactional
    public DiscTest updateTemplate(Long templateId, UpdateDiscTestRequest request) {
        DiscTest discTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        String oldTitle = discTest.getTitle();
        discTest.setTitle(request.getTitle());
        discTest.setDescription(request.getDescription());
        discTest.setTargetType(request.getTargetType());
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
    public Map<String, Object> cloneTemplate(Long templateId, String requestNewCode) {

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
                .status(DiscTestStatus.draft) // Luôn để Draft khi mới clone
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
            if (oldQ.getStatus() == DiscQuestionStatus.disabled) continue;
            DiscQuestion newQ = DiscQuestion.builder()
                    .discTest(newTest)
                    .content(oldQ.getContent())
                    .code(oldQ.getCode())
                    .orderIndex(oldQ.getOrderIndex())
                    .required(oldQ.getRequired())
                    .status(DiscQuestionStatus.active)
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
        DiscTestStatus oldStatus = currentTest.getStatus();
        currentTest.setStatus(newStatus);
        currentTest.setIsActive(true);

        // Nếu status mới là Published, chạy logic check trùng
        if (newStatus == DiscTestStatus.published) {
            enforceUniqueness(currentTest);
        }
        discTestRepository.save(currentTest);
        auditlogService.logAction(null, "UPDATE_DISC_STATUS", "DiscTest", templateId, oldStatus, newStatus);
    }

    @Override
    public Page<DiscTestResponse> getTemplates(int page, int limit, DiscTestStatus status, String keyword, AccessLevel accessLevel) {
        // 1. Xử lý Pageable (Lưu ý: Page trong JPA bắt đầu từ 0, còn Frontend thường gửi từ 1)
        int pageNo = (page > 0) ? page - 1 : 0;
        Pageable pageable = PageRequest.of(pageNo, limit, Sort.by("createdAt").descending());

        // 2. Tạo Specification (Bộ lọc động)
        Specification<DiscTest> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Lọc theo Status (nếu có)
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            // --- MỚI: Lọc theo AccessLevel (Thêm đoạn này) ---
            if (accessLevel != null) {
                // "accessLevel" là tên thuộc tính trong Entity DiscTest
                predicates.add(cb.equal(root.get("accessLevel"), accessLevel));
            }

            // Lọc theo Keyword (Tìm theo Code hoặc Title) - Tính năng tặng kèm để search cho tiện
            if (keyword != null && !keyword.isEmpty()) {
                String likePattern = "%" + keyword.toLowerCase() + "%";
                Predicate likeCode = cb.like(cb.lower(root.get("code")), likePattern);
                Predicate likeTitle = cb.like(cb.lower(root.get("title")), likePattern);
                predicates.add(cb.or(likeCode, likeTitle));
            }

            // Chỉ lấy bài chưa bị xóa mềm (isActive = true) - Tùy logic của bạn
            predicates.add(cb.equal(root.get("isActive"), true));

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // 3. Gọi Repository
        Page<DiscTest> pageResult = discTestRepository.findAll(spec, pageable);

        // 4. Map Entity sang DTO Response
        return pageResult.map(test -> DiscTestResponse.builder()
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
                .build());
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
        if (request.getAccessLevel() == AccessLevel.internal) {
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
        if (discTest.getStatus() == DiscTestStatus.published) {
            enforceUniqueness(discTest);
        }

        discTestRepository.save(discTest);
        Map<String, Object> newVal = Map.of("price", discTest.getPrice(), "accessLevel", discTest.getAccessLevel());
        auditlogService.logAction(null, "UPDATE_DISC_PRICING", "DiscTest", discTest.getId(), oldVal, newVal);
    }

    private void enforceUniqueness(DiscTest currentTest) {
        // Chỉ check duy nhất với OPEN và INTERNAL.
        // PRIVATE_LINK được phép chạy song song nhiều bài.
        if (currentTest.getAccessLevel() == AccessLevel.private_link) {
            return;
        }

        List<DiscTest> oldPublishedTests = discTestRepository.findAllByTargetTypeAndAccessLevelAndStatusAndIdNot(
                currentTest.getTargetType(),
                currentTest.getAccessLevel(),
                DiscTestStatus.published,
                currentTest.getId()
        );

        for (DiscTest oldTest : oldPublishedTests) {
            oldTest.setStatus(DiscTestStatus.deprecated);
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
                .filter(q -> q.getStatus() == DiscQuestionStatus.active)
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
                .status(DiscQuestionStatus.active)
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
    @Transactional
    public DiscImportResponse importQuestions(User user, Long templateId, MultipartFile file) {
        // 1. Lấy thông tin bài Test
        DiscTest discTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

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
                    // ... (LOGIC ĐỌC VÀ LƯU CÂU HỎI GIỮ NGUYÊN NHƯ CŨ) ...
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
                            .status(DiscQuestionStatus.active)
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

        // --- PHẦN BỔ SUNG: LƯU LOG VÀO DB ---
        DiscQuestionImportLog importLog = DiscQuestionImportLog.builder()
                .discTest(discTest)
                .fileName(file.getOriginalFilename()) // Tên file Excel
                .importedBy(user)              // User thực hiện
                .totalQuestions(total)
                .successCount(success)
                .failedCount(failed)
                // createdAt tự động set bởi @PrePersist hoặc DB
                .build();

        discQuestionImportLogRepository.save(importLog);
        // -------------------------------------
        Map<String, Object> details = Map.of(
                "fileName", file.getOriginalFilename(),
                "success", success,
                "failed", failed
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
        return rules.stream()
                .sorted((r1, r2) -> r2.getVersion().compareTo(r1.getVersion())) // <--- Sửa tại đây
                .map(rule -> DiscScoringRuleResponse.builder()
                        .id(rule.getId())
                        .version(rule.getVersion())
                        .name(rule.getName())
                        .type(rule.getType())
                        .isActive(rule.getIsActive())
                        .createdAt(rule.getCreatedAt())
                        .build())
                .toList();
    }

    @Override
    @Cacheable(value = "templateStats", key = "#templateId", unless = "#result == null")
    public DiscTestStatsResponse getTemplateStats(Long templateId) {
        // 1. Lấy tổng số lượt thi (Dựa trên bảng DiscTestAttempt)
        long totalAttempts = discTestAttemptRepository.countByDiscTestId(templateId);

        // 2. Lấy số lượt hoàn thành
        long completed = discTestAttemptRepository.countByDiscTestIdAndStatus(templateId, DiscAttemptStatus.submitted);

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
        // 1. Tìm bài làm
        DiscTestAttempt attempt = discTestAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new AppException(ErrorCode.ATTEMPT_NOT_FOUND));

        // 2. Lấy User Email (Bulk fetch user nếu cần, ở đây lấy lẻ 1 user cũng tạm được vì chỉ có 1 attempt)
        String email = "Unknown";
        if (userService.existsById(attempt.getUserId())) {
            // Tối ưu: Nếu UserRepository có hàm tìm ID -> trả về Email thì tốt.
            // Ở đây demo findById
            email = userService.findById(attempt.getUserId()).getEmail();
        }

        // 3. Lấy danh sách câu trả lời (Chỉ có ID)
        List<DiscAnswer> answers = discAnswerRepository.findAllByDiscTestAttemptId(attemptId);

        // --- BẮT ĐẦU KỸ THUẬT BULK FETCH ---

        // B3.1: Gom tất cả questionId cần lấy
        Set<Long> questionIds = answers.stream().map(DiscAnswer::getQuestionId).collect(Collectors.toSet());

        // B3.2: Gom tất cả optionId (cả most và least) cần lấy
        Set<Long> optionIds = answers.stream()
                .flatMap(a -> Stream.of(a.getMostOptionId(), a.getLeastOptionId()))
                .filter(Objects::nonNull) // Loại bỏ null
                .collect(Collectors.toSet());

        // B3.3: Query DB 1 lần để lấy Map dữ liệu
        Map<Long, DiscQuestion> questionMap = discQuestionRepository.findAllById(questionIds).stream()
                .collect(Collectors.toMap(DiscQuestion::getId, q -> q));

        Map<Long, DiscOption> optionMap = discOptionRepository.findAllById(optionIds).stream()
                .collect(Collectors.toMap(DiscOption::getId, o -> o));

        // -----------------------------------

        // 4. Map sang DTO (Lấy nội dung từ Map đã cache)
        List<DiscAnswerResponse> answerResponses = answers.stream()
                .map(ans -> {
                    DiscQuestion q = questionMap.get(ans.getQuestionId());
                    DiscOption most = optionMap.get(ans.getMostOptionId());
                    DiscOption least = optionMap.get(ans.getLeastOptionId());

                    return DiscAnswerResponse.builder()
                            .questionId(ans.getQuestionId())
                            .questionContent(q != null ? q.getContent() : "Deleted Question")

                            .mostOptionId(ans.getMostOptionId())
                            .mostOptionContent(most != null ? most.getContent() : null)
                            .mostFactor(most != null ? most.getDiscFactor() : null)

                            .leastOptionId(ans.getLeastOptionId())
                            .leastOptionContent(least != null ? least.getContent() : null)
                            .leastFactor(least != null ? least.getDiscFactor() : null)
                            .build();
                })
                .toList();

        // 5. Trả về
        return DiscTestAttemptDetailResponse.builder()
                .id(attempt.getId())
                .userId(attempt.getUserId())
                .email(email)
                .templateId(attempt.getDiscTest().getId()) // Entity DiscTestAttempt vẫn giữ discTest Relation nên gọi được
                .templateTitle(attempt.getDiscTest().getTitle())
                .status(attempt.getStatus())
                .resultLevel(attempt.getResultLevel())
                .createdAt(attempt.getCreatedAt())
                .rawScore(attempt.getRawScore())
                .basicResult(attempt.getBasicResult())
                .detailedResult(attempt.getDetailedResult())
                .answers(answerResponses)
                .build();
    }

    @Override
    @Transactional
    public void unlockResult(Long attemptId, DiscUnlockResultRequest request) {
        // 1. Tìm bài làm
        DiscTestAttempt attempt = discTestAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new AppException(ErrorCode.ATTEMPT_NOT_FOUND));

        var oldLevel = attempt.getResultLevel();
        // 2. Cập nhật Level mới (VD: chuyển từ BASIC -> FULL)
        attempt.setResultLevel(request.getLevel());

        // (Optional) Nếu bạn muốn lưu log ai là người mở khóa, có thể thêm logic ghi AuditLog ở đây

        // 3. Lưu lại
        discTestAttemptRepository.save(attempt);
        auditlogService.logAction(null, "UNLOCK_DISC_RESULT", "DiscTestAttempt", attemptId, oldLevel, request.getLevel());
    }

    @Override
    @Transactional // Để lưu token nếu phải tạo mới
    public String getShareToken(Long templateId) {
        DiscTest test = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        // Chỉ cho phép bài PRIVATE_LINK
        if (test.getAccessLevel() != AccessLevel.private_link) {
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
        if (test.getAccessLevel() != AccessLevel.private_link) {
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
}