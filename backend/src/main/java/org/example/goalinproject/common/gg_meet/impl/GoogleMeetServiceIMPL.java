package org.example.goalinproject.common.gg_meet.impl;

import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.class_service_management.dto.request.MeetingInfoRequest;
import org.example.goalinproject.common.gg_meet.GoogleMeetService;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.entity.UserGoogleToken;
import org.example.goalinproject.repository.UserGoogleTokenRepository;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoogleMeetServiceIMPL implements GoogleMeetService {
    private static final String CREDENTIALS_FILE_PATH = "/client_secret.json";
    private static final String REDIRECT_URI = "http://localhost:8080/api/v1/google/callback";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final String APPLICATION_NAME = "Goalin System";
    // Sửa dòng này:
    private static final String MEET_SCOPE = "https://www.googleapis.com/auth/calendar.events";

    private final UserGoogleTokenRepository tokenRepo;
    private final UserRepository userRepo;

    // 1. Tạo URL để Admin bấm vào "Kết nối Google"
    public String getAuthorizationUrl(String email) throws Exception {
        GoogleAuthorizationCodeFlow flow = getFlow();
        return flow.newAuthorizationUrl()
                .setRedirectUri(REDIRECT_URI)
                .setAccessType("offline")
                .setApprovalPrompt("force")
                .setState(email)
                .build();
    }

    // 2. Lưu Token của Admin khi đăng nhập thành công
    public void saveTokenFromCode(String code, String email) throws Exception {
        GoogleAuthorizationCodeFlow flow = getFlow();
        GoogleTokenResponse response = flow.newTokenRequest(code)
                .setRedirectUri(REDIRECT_URI)
                .execute();

        User adminUser = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Admin với email này"));

        UserGoogleToken token = tokenRepo.findByUserId(adminUser.getId()).orElse(new UserGoogleToken());
        token.setUserId(adminUser.getId());
        token.setAccessToken(response.getAccessToken());

        if (response.getRefreshToken() != null) {
            token.setRefreshToken(response.getRefreshToken());
        }
        token.setExpirationTime(System.currentTimeMillis() + (response.getExpiresInSeconds() * 1000));

        tokenRepo.save(token);
    }

    // Sửa kiểu trả về thành MeetingInfoRequest
    public MeetingInfoRequest createMeetingForAdmin(Long adminId, String classTitle) throws Exception {
        UserGoogleToken token = tokenRepo.findByUserId(adminId)
                .orElseThrow(() -> new RuntimeException("Bạn (Admin) chưa kết nối Google Calendar."));

        GoogleCredential credential = new GoogleCredential.Builder()
                .setTransport(GoogleNetHttpTransport.newTrustedTransport())
                .setJsonFactory(JSON_FACTORY)
                .setClientSecrets(loadClientSecrets())
                .build()
                .setAccessToken(token.getAccessToken())
                .setRefreshToken(token.getRefreshToken());

        // Refresh token nếu cần... (Giữ nguyên đoạn check token của bạn)
        if (token.getExpirationTime() != null && token.getExpirationTime() < System.currentTimeMillis() + 300000) {
            if (credential.refreshToken()) {
                token.setAccessToken(credential.getAccessToken());
                token.setExpirationTime(System.currentTimeMillis() + 3600000);
                tokenRepo.save(token);
            }
        }

        Calendar service = new Calendar.Builder(GoogleNetHttpTransport.newTrustedTransport(), JSON_FACTORY, credential)
                .setApplicationName(APPLICATION_NAME)
                .build();

        Event event = new Event()
                .setSummary("Lớp Coaching: " + (classTitle != null ? classTitle : "Chưa đặt tên"))
                .setDescription("Lớp học Coaching 1:1 có ghi hình.");

        // Set thời gian mặc định 1 tiếng
        long startMillis = System.currentTimeMillis();
        EventDateTime start = new EventDateTime().setDateTime(new com.google.api.client.util.DateTime(startMillis)).setTimeZone("Asia/Ho_Chi_Minh");
        event.setStart(start);
        EventDateTime end = new EventDateTime().setDateTime(new com.google.api.client.util.DateTime(startMillis + 3600000)).setTimeZone("Asia/Ho_Chi_Minh");
        event.setEnd(end);

        // KHÔNG THÊM KHÁCH MỜI Ở BƯỚC NÀY NỮA

        // Cấu hình sinh Link Meet
        ConferenceSolutionKey conferenceSolutionKey = new ConferenceSolutionKey().setType("hangoutsMeet");
        CreateConferenceRequest createRequest = new CreateConferenceRequest()
                .setRequestId(UUID.randomUUID().toString())
                .setConferenceSolutionKey(conferenceSolutionKey);
        ConferenceData conferenceData = new ConferenceData().setCreateRequest(createRequest);
        event.setConferenceData(conferenceData);

        // Gọi Google tạo sự kiện
        Event createdEvent = service.events().insert("primary", event)
                .setConferenceDataVersion(1)
                .execute();

        // Trích xuất Link Meet
        String link = null;
        if (createdEvent.getConferenceData() != null && createdEvent.getConferenceData().getEntryPoints() != null) {
            for (EntryPoint ep : createdEvent.getConferenceData().getEntryPoints()) {
                if ("video".equals(ep.getEntryPointType())) {
                    link = ep.getUri();
                    break;
                }
            }
        }

        // 🛠️ Đóng gói trả về cả Link và ID Sự kiện
        MeetingInfoRequest meetingInfo = new MeetingInfoRequest();
        meetingInfo.setLink(link);
        meetingInfo.setGoogleEventId(createdEvent.getId());
        return meetingInfo;
    }

    public void addAttendeeToEvent(Long adminId, String eventId, String attendeeEmail) throws Exception {
        UserGoogleToken token = tokenRepo.findByUserId(adminId)
                .orElseThrow(() -> new RuntimeException("Admin chưa kết nối Google Calendar."));

        GoogleCredential credential = new GoogleCredential.Builder()
                .setTransport(GoogleNetHttpTransport.newTrustedTransport())
                .setJsonFactory(JSON_FACTORY)
                .setClientSecrets(loadClientSecrets())
                .build()
                .setAccessToken(token.getAccessToken())
                .setRefreshToken(token.getRefreshToken());

        Calendar service = new Calendar.Builder(GoogleNetHttpTransport.newTrustedTransport(), JSON_FACTORY, credential)
                .setApplicationName(APPLICATION_NAME)
                .build();

        // 1. Kéo sự kiện gốc trên Google về
        Event event = service.events().get("primary", eventId).execute();

        // 2. Lấy danh sách khách mời hiện tại
        List<EventAttendee> attendees = event.getAttendees();
        if (attendees == null) {
            attendees = new java.util.ArrayList<>();
        }

        // 3. Kiểm tra xem email này đã được add chưa để tránh lỗi trùng lặp
        boolean alreadyExists = attendees.stream().anyMatch(a -> attendeeEmail.equals(a.getEmail()));

        if (!alreadyExists) {
            // Thêm Operator với trạng thái needsAction để hiện lên danh sách và bắt xác nhận
            attendees.add(new EventAttendee().setEmail(attendeeEmail).setResponseStatus("needsAction"));
            event.setAttendees(attendees);

            // 4. Update lại sự kiện lên Google (Bật cờ "all" để Google tự gửi email mời gốc)
            service.events().patch("primary", eventId, event)
                    .setSendUpdates("all")
                    .execute();
        }
    }

    // 🛠️ HÀM MỚI: Trích xuất link Record từ sự kiện Calendar
    public String getRecordingUrlFromEvent(Long adminId, String eventId) {
        try {
            Calendar service = getCalendarService(adminId); // Lấy credential của Admin
            Event event = service.events().get("primary", eventId).execute();

            // Nếu sự kiện có đính kèm file (Google Meet tự nhét video vào đây)
            if (event.getAttachments() != null) {
                for (EventAttachment attachment : event.getAttachments()) {
                    // Tìm file mp4 hoặc file có MIME type là video
                    if (attachment.getMimeType() != null && attachment.getMimeType().contains("video")) {
                        return attachment.getFileUrl(); // Trả về link Google Drive
                    }
                }
            }
        } catch (Exception e) {
            log.error("Lỗi khi lấy file Record từ Event ID: " + eventId, e);
        }
        return null; // Trả về null nếu Google chưa xử lý xong video
    }

    private Calendar getCalendarService(Long adminId) throws Exception {
        // 1. Lấy Token của Admin
        UserGoogleToken token = tokenRepo.findByUserId(adminId)
                .orElseThrow(() -> new RuntimeException("Admin chưa kết nối Google Calendar."));

        // 2. Build Credential
        GoogleCredential credential = new GoogleCredential.Builder()
                .setTransport(GoogleNetHttpTransport.newTrustedTransport())
                .setJsonFactory(JSON_FACTORY)
                .setClientSecrets(loadClientSecrets())
                .build()
                .setAccessToken(token.getAccessToken())
                .setRefreshToken(token.getRefreshToken());

        // 3. Refresh token nếu sắp hết hạn (dưới 5 phút)
        if (token.getExpirationTime() != null && token.getExpirationTime() < System.currentTimeMillis() + 300000) {
            if (credential.refreshToken()) {
                token.setAccessToken(credential.getAccessToken());
                // Cập nhật lại thời gian hết hạn (thường là cộng thêm 1 tiếng)
                token.setExpirationTime(System.currentTimeMillis() + 3600000);
                tokenRepo.save(token);
            }
        }

        // 4. Trả về đối tượng Calendar
        return new Calendar.Builder(GoogleNetHttpTransport.newTrustedTransport(), JSON_FACTORY, credential)
                .setApplicationName(APPLICATION_NAME)
                .build();
    }

    private GoogleClientSecrets loadClientSecrets() throws Exception {
        InputStream in = GoogleMeetServiceIMPL.class.getResourceAsStream(CREDENTIALS_FILE_PATH);
        if (in == null) throw new RuntimeException("Không tìm thấy file client_secret.json trong resources");
        return GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));
    }

    private GoogleAuthorizationCodeFlow getFlow() throws Exception {
        NetHttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();
        return new GoogleAuthorizationCodeFlow.Builder(
                httpTransport, JSON_FACTORY, loadClientSecrets(),
                Collections.singletonList(MEET_SCOPE))
                .setAccessType("offline")
                .build();
    }
    // 🛠️ HÀM MỚI: Dành riêng cho Coaching (Lấy tất cả Video)
    public List<String> getAllRecordingUrlsFromEvent(Long adminId, String eventId) {
        List<String> videoUrls = new java.util.ArrayList<>();
        try {
            Calendar service = getCalendarService(adminId);
            Event event = service.events().get("primary", eventId).execute();

            if (event.getAttachments() != null) {
                for (EventAttachment attachment : event.getAttachments()) {
                    if (attachment.getMimeType() != null && attachment.getMimeType().contains("video")) {
                        videoUrls.add(attachment.getFileUrl());
                    }
                }
            }
        } catch (Exception e) {
            log.error("Lỗi khi lấy danh sách Record từ Event ID: " + eventId, e);
        }
        return videoUrls;
    }}
