package org.example.goalinproject.disc.admin.service.impl;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.disc.admin.dto.request.*;
import org.example.goalinproject.disc.admin.dto.response.*;
import org.example.goalinproject.disc.admin.service.DiscTestService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.disc.enums.AccessLevel;
import org.example.goalinproject.disc.enums.DiscQuestionStatus;
import org.example.goalinproject.disc.enums.DiscTestStatus;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.repository.DiscOptionRepository;
import org.example.goalinproject.repository.DiscQuestionRepository;
import org.example.goalinproject.repository.DiscScoringRuleRepository;
import org.example.goalinproject.repository.DiscTestRepository;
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

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DiscTestServiceImpl implements DiscTestService {

    private final DiscTestRepository discTestRepository;
    private final DiscQuestionRepository discQuestionRepository;
    private final DiscOptionRepository discOptionRepository;
    private final DiscScoringRuleRepository discScoringRuleRepository;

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

        return discTestRepository.save(discTest);
    }

    @Override
    @Transactional
    public DiscTest updateTemplate(Long templateId, UpdateDiscTestRequest request) {
        DiscTest discTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        discTest.setTitle(request.getTitle());
        discTest.setDescription(request.getDescription());
        discTest.setTargetType(request.getTargetType());

        return discTestRepository.save(discTest);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> cloneTemplate(Long templateId) {
        // ... (Giữ nguyên logic clone cũ của bạn, nó đã ổn)
        DiscTest oldTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        int newVersion = (oldTest.getVersion() == null ? 0 : oldTest.getVersion()) + 1;
        String newCode = oldTest.getCode() + "-v" + newVersion;

        DiscTest newTest = DiscTest.builder()
                .code(newCode)
                .title(oldTest.getTitle() + " (Copy v" + newVersion + ")")
                .description(oldTest.getDescription())
                .targetType(oldTest.getTargetType())
                .accessLevel(oldTest.getAccessLevel())
                .price(oldTest.getPrice())
                .version(newVersion)
                .parentTemplateId(oldTest.getId())
                .status(DiscTestStatus.draft)
                .isActive(true)
                .build();

        newTest = discTestRepository.save(newTest);

        // ... (Phần clone Question/Option/Rule giữ nguyên như code cũ) ...
        // Để tiết kiệm không gian tôi ẩn bớt phần này vì bạn đã làm đúng
        this.cloneQuestionsAndRules(oldTest, newTest);

        Map<String, Object> result = new HashMap<>();
        result.put("oldTemplateId", oldTest.getId());
        result.put("newTemplateId", newTest.getId());
        result.put("version", newVersion);
        result.put("newCode", newCode);

        return result;
    }

    // Hàm tách ra để code gọn hơn (Optional)
    private void cloneQuestionsAndRules(DiscTest oldTest, DiscTest newTest) {
        List<DiscQuestion> oldQuestions = discQuestionRepository.findAllByDiscTestIdOrderByOrderIndexAsc(oldTest.getId());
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

        List<DiscScoringRule> oldRules = discScoringRuleRepository.findAllByDiscTestId(oldTest.getId());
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

        currentTest.setStatus(newStatus);
        currentTest.setIsActive(true);

        // Nếu status mới là Published, chạy logic check trùng
        if (newStatus == DiscTestStatus.published) {
            enforceUniqueness(currentTest);
        }

        discTestRepository.save(currentTest);
    }

    @Override
    public Page<DiscTestResponse> getTemplates(int page, int limit, DiscTestStatus status, String keyword) {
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
        List<DiscQuestion> questions = discQuestionRepository.findAllByDiscTestIdOrderByOrderIndexAsc(templateId);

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
        List<DiscQuestion> questions = discQuestionRepository.findAllByDiscTestIdOrderByOrderIndexAsc(templateId);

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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createQuestion(Long templateId, CreateDiscQuestionRequest request) {
        // 1. Tìm Template cha
        DiscTest discTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        // 2. (Optional) Check trùng mã câu hỏi trong cùng 1 bài test
        // Cần viết thêm hàm existsByDiscTestIdAndCode trong Repository nếu muốn check kỹ
        // if (discQuestionRepository.existsByDiscTestIdAndCode(templateId, request.getCode())) { ... }

        if (request.getOptions() != null) {
            // 1. Check số lượng: Phải đủ 4
//            if (request.getOptions().size() != 4) {
//                throw new AppException(ErrorCode.INVALID_DISC_STRUCTURE);
//            }

            // 2. Check trùng nhóm tính cách (D, I, S, C)
            Set<String> factors = new HashSet<>();
            for (CreateDiscOptionRequest opt : request.getOptions()) {
                if (!factors.add(opt.getDiscFactor())) { // Nếu add thất bại nghĩa là đã trùng
                    throw new AppException(ErrorCode.INVALID_DISC_STRUCTURE);
                }
            }
        }
        // 3. Tạo và Lưu Question
        DiscQuestion question = DiscQuestion.builder()
                .discTest(discTest) // Link với Template
                .code(request.getCode())
                .content(request.getContent())
                .orderIndex(request.getOrderIndex())
                .required(request.getRequired() != null ? request.getRequired() : true)
                .status(DiscQuestionStatus.active) // Mặc định Active khi tạo mới
                .build();

        question = discQuestionRepository.save(question);

        // 4. Tạo và Lưu Options
        int optionsCount = 0;
        if (request.getOptions() != null) {
            for (CreateDiscOptionRequest optReq : request.getOptions()) {
                DiscOption option = DiscOption.builder()
                        .question(question) // Link với Question vừa tạo
                        .content(optReq.getContent())
                        .discFactor(optReq.getDiscFactor())
                        .weight(optReq.getWeight())
                        .isDeleted(false)
                        .build();

                discOptionRepository.save(option);
                optionsCount++;
            }
        }

        // 5. Trả về kết quả rút gọn
        Map<String, Object> result = new HashMap<>();
        result.put("id", question.getId());
        result.put("optionsCount", optionsCount);

        return result;
    }

    @Override
    @Transactional
    public void updateQuestion(Long questionId, UpdateDiscQuestionRequest request) {
        // 1. Tìm câu hỏi
        DiscQuestion question = discQuestionRepository.findById(questionId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_QUESTION_NOT_FOUND));

        // 2. Cập nhật thông tin
        question.setContent(request.getContent());
        question.setOrderIndex(request.getOrderIndex());

        if (request.getRequired() != null) {
            question.setRequired(request.getRequired());
        }

        // Nếu cho phép sửa code
        if (request.getCode() != null && !request.getCode().isBlank()) {
            question.setCode(request.getCode());
        }

        // 3. Lưu xuống DB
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
    @Transactional
    public Map<String, Object> createOption(Long questionId, CreateDiscOptionRequest request) {
        // 1. Tìm câu hỏi cha
        DiscQuestion question = discQuestionRepository.findById(questionId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_QUESTION_NOT_FOUND));

        // 2. Lấy danh sách option hiện có (để validate)
        // Chỉ lấy những cái chưa xóa (isDeleted = false)
        List<DiscOption> currentOptions = discOptionRepository.findAllByQuestionId(questionId)
                .stream()
                .filter(opt -> !Boolean.TRUE.equals(opt.getIsDeleted()))
                .toList();

        // VALIDATE 1: Chặn nếu đã đủ 4 option (Chuẩn DISC Most/Least)
        if (currentOptions.size() >= 4) {
            throw new AppException(ErrorCode.DISC_OPTION_LIMIT_EXCEEDED);
        }

        // VALIDATE 2: Chặn nếu trùng nhóm tính cách (VD: Đã có D rồi thì ko thêm D nữa)
        boolean isFactorExist = currentOptions.stream()
                .anyMatch(opt -> opt.getDiscFactor().equalsIgnoreCase(request.getDiscFactor()));

        if (isFactorExist) {
            throw new AppException(ErrorCode.DISC_FACTOR_DUPLICATED);
        }

        // 3. Nếu hợp lệ thì tạo Option mới
        DiscOption option = DiscOption.builder()
                .question(question)
                .content(request.getContent())
                .discFactor(request.getDiscFactor().toUpperCase()) // Luôn lưu chữ hoa cho chuẩn
                .weight(request.getWeight())
                .isDeleted(false)
                .build();

        option = discOptionRepository.save(option);

        Map<String, Object> result = new HashMap<>();
        result.put("id", option.getId());

        return result;
    }

    @Override
    @Transactional
    public void updateOption(Long optionId, UpdateDiscOptionRequest request) {
        // 1. Tìm Option cần sửa
        DiscOption option = discOptionRepository.findById(optionId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_OPTION_NOT_FOUND));

        Long questionId = option.getQuestion().getId();
        String newFactor = request.getDiscFactor().toUpperCase();

        // 2. CHECK LOGIC: Nếu người dùng thay đổi nhóm tính cách (VD: D -> I)
        if (!option.getDiscFactor().equals(newFactor)) {
            // Phải kiểm tra xem trong câu hỏi này đã có thằng nào là "I" chưa (trừ chính nó ra)
            boolean isFactorExist = discOptionRepository.findAllByQuestionId(questionId).stream()
                    .filter(opt -> !opt.getId().equals(optionId)) // Loại trừ chính nó
                    .filter(opt -> !Boolean.TRUE.equals(opt.getIsDeleted())) // Chỉ check cái chưa xóa
                    .anyMatch(opt -> opt.getDiscFactor().equals(newFactor));

            if (isFactorExist) {
                throw new AppException(ErrorCode.DISC_FACTOR_DUPLICATED);
            }
        }

        // 3. Cập nhật dữ liệu
        option.setContent(request.getContent());
        option.setDiscFactor(newFactor);
        option.setWeight(request.getWeight());

        // 4. Lưu xuống DB
        discOptionRepository.save(option);
    }

    @Override
    @Transactional
    public void deleteOption(Long optionId) {
        // 1. Tìm Option
        DiscOption option = discOptionRepository.findById(optionId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_OPTION_NOT_FOUND));

        // 2. Thực hiện xóa mềm
        option.setIsDeleted(true);

        // 3. Lưu lại
        discOptionRepository.save(option);

        // (Lưu ý: Bạn có thể muốn kiểm tra xem sau khi xóa, câu hỏi có bị thiếu option không.
        // Nhưng ở mức API xóa đơn thuần, ta cứ xóa đã. Việc validate số lượng option
        // sẽ do Admin tự quản lý hoặc check lúc Active câu hỏi).
    }

    @Override
    @Transactional // Transactional ở mức method để nếu lỗi hệ thống thì rollback, nhưng ta sẽ xử lý try-catch từng dòng
    public DiscImportResponse importQuestions(Long templateId, MultipartFile file) {
        DiscTest discTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        int total = 0;
        int success = 0;
        int failed = 0;
        List<String> errorLogs = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0); // Lấy sheet đầu tiên

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Bỏ qua dòng Header

                total++;
                try {
                    // 1. Đọc dữ liệu từ Cell (Hàm getCellValue helper ở dưới)
                    String qCode = getCellValue(row, 0); // Cột A
                    String qContent = getCellValue(row, 1); // Cột B
                    String optD = getCellValue(row, 2); // Cột C
                    String optI = getCellValue(row, 3); // Cột D
                    String optS = getCellValue(row, 4); // Cột E
                    String optC = getCellValue(row, 5); // Cột F

                    // 2. Validate cơ bản (Bắt buộc phải có nội dung và đủ 4 options)
                    if (qContent.isEmpty() || optD.isEmpty() || optI.isEmpty() || optS.isEmpty() || optC.isEmpty()) {
                        throw new Exception("Thiếu dữ liệu bắt buộc (Content hoặc Options)");
                    }

                    // 3. Tạo Question
                    DiscQuestion question = DiscQuestion.builder()
                            .discTest(discTest)
                            .code(qCode.isEmpty() ? "AUTO-" + System.currentTimeMillis() : qCode)
                            .content(qContent)
                            .orderIndex(total) // Tạm lấy số thứ tự dòng làm index
                            .required(true)
                            .status(DiscQuestionStatus.active)
                            .build();

                    discQuestionRepository.save(question);

                    // 4. Tạo 4 Options (D, I, S, C) - Hardcode weight = 1 (mặc định)
                    saveImportOption(question, optD, "D");
                    saveImportOption(question, optI, "I");
                    saveImportOption(question, optS, "S");
                    saveImportOption(question, optC, "C");

                    success++;

                } catch (Exception e) {
                    failed++;
                    errorLogs.add("Dòng " + (row.getRowNum() + 1) + ": " + e.getMessage());
                    // Log lỗi ra console nếu cần: e.printStackTrace();
                }
            }

        } catch (IOException e) {
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }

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

        // 2. Logic: Nếu rule mới là Active -> Disable tất cả rule cũ của bài này
        // (Để đảm bảo tính nhất quán: 1 bài test chỉ có 1 cách chấm điểm hiện hành)
        boolean isActive = request.getIsActive() != null ? request.getIsActive() : false;

        if (isActive) {
            List<DiscScoringRule> activeRules = discScoringRuleRepository.findAllByDiscTestIdAndIsActiveTrue(templateId);
            for (DiscScoringRule r : activeRules) {
                r.setIsActive(false);
            }
            discScoringRuleRepository.saveAll(activeRules);
        }

        // 3. Tạo Rule mới
        DiscScoringRule rule = DiscScoringRule.builder()
                .discTest(discTest)
                .version(request.getVersion() != null ? request.getVersion() : 1)
                .ruleConfig(request.getRuleConfig()) // Map sẽ tự động được convert sang JSONB nếu Entity cấu hình đúng
                .isActive(isActive)
                .createdBy(user)
                .build();

        rule = discScoringRuleRepository.save(rule);

        // 4. Trả về ID
        Map<String, Object> result = new HashMap<>();
        result.put("id", rule.getId());

        return result;
    }
}