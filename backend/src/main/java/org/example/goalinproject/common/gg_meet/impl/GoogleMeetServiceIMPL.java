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
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoogleMeetServiceIMPL implements GoogleMeetService {
    // 1. Dùng file JSON của Service Account tải từ Google Cloud
    private static final String CREDENTIALS_FILE_PATH = "/google-credentials.json";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final String APPLICATION_NAME = "Goalin System";
    private static final String MEET_SCOPE = "https://www.googleapis.com/auth/calendar";
    private static final String WORKSPACE_ADMIN_EMAIL = "thanhan@goalin.online";

    // =======================================================
    // HÀM LÕI: Lấy Calendar Service bằng quyền của Service Account
    // =======================================================
    private Calendar getCalendarService() throws Exception {
        InputStream in = GoogleMeetServiceIMPL.class.getResourceAsStream(CREDENTIALS_FILE_PATH);
        if (in == null) throw new RuntimeException("Không tìm thấy file google-credentials.json");

        // 🔥 Chìa khóa ăn tiền: createDelegated giúp Bot giả danh Admin
        GoogleCredential credential = GoogleCredential.fromStream(in)
                .createScoped(Collections.singletonList(MEET_SCOPE))
                .createDelegated(WORKSPACE_ADMIN_EMAIL);

        return new Calendar.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JSON_FACTORY,
                credential)
                .setApplicationName(APPLICATION_NAME)
                .build();
    }

    // =======================================================
    // 1. TẠO PHÒNG MEET (LUÔN YÊU CẦU NGÀY GIỜ THỰC TẾ)
    // =======================================================
    @Override
    public MeetingInfoRequest createMeetingForAdmin(Long adminId, String classTitle, List<String> guestEmails, LocalDateTime startTime, LocalDateTime endTime) throws Exception {
        Calendar service = getCalendarService();

        Event event = new Event()
                .setSummary("Lớp học: " + (classTitle != null ? classTitle : "Chưa đặt tên"))
                .setDescription("Sự kiện lớp học được tạo tự động từ GoalIn.");

        if (guestEmails != null && !guestEmails.isEmpty()) {
            List<EventAttendee> attendees = new java.util.ArrayList<>();
            for (String email : guestEmails) {
                attendees.add(new EventAttendee().setEmail(email));
            }
            event.setAttendees(attendees);
        }

        // 🌟 CHUYỂN ĐỔI LOCALDATETIME TỪ DATABASE SANG GOOGLE CALENDAR
        java.time.ZoneId zoneId = java.time.ZoneId.of("Asia/Ho_Chi_Minh");
        long startMillis = startTime.atZone(zoneId).toInstant().toEpochMilli();
        long endMillis = endTime.atZone(zoneId).toInstant().toEpochMilli();

        EventDateTime start = new EventDateTime().setDateTime(new com.google.api.client.util.DateTime(startMillis)).setTimeZone("Asia/Ho_Chi_Minh");
        event.setStart(start);

        EventDateTime end = new EventDateTime().setDateTime(new com.google.api.client.util.DateTime(endMillis)).setTimeZone("Asia/Ho_Chi_Minh");
        event.setEnd(end);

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
                .setSendUpdates("all")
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

        MeetingInfoRequest meetingInfo = new MeetingInfoRequest();
        meetingInfo.setLink(link);
        meetingInfo.setGoogleEventId(createdEvent.getId());
        return meetingInfo;
    }

    // =======================================================
    // 2. THÊM NGƯỜI VÀO SỰ KIỆN
    // =======================================================
    @Override
    public void addAttendeeToEvent(Long adminId, String eventId, String attendeeEmail) throws Exception {
        Calendar service = getCalendarService();

        Event event = service.events().get("primary", eventId).execute();
        List<EventAttendee> attendees = event.getAttendees();
        if (attendees == null) {
            attendees = new java.util.ArrayList<>();
        }

        boolean alreadyExists = attendees.stream().anyMatch(a -> attendeeEmail.equals(a.getEmail()));

        if (!alreadyExists) {
            attendees.add(new EventAttendee().setEmail(attendeeEmail).setResponseStatus("needsAction"));
            event.setAttendees(attendees);

            service.events().patch("primary", eventId, event)
                    .setSendUpdates("all")
                    .execute();
        }
    }

    // =======================================================
    // 3. LẤY LINK RECORD
    // =======================================================
    @Override
    public String getRecordingUrlFromEvent(Long adminId, String eventId) {
        try {
            Calendar service = getCalendarService();
            Event event = service.events().get("primary", eventId).execute();

            if (event.getAttachments() != null) {
                for (EventAttachment attachment : event.getAttachments()) {
                    if (attachment.getMimeType() != null && attachment.getMimeType().contains("video")) {
                        return attachment.getFileUrl();
                    }
                }
            }
        } catch (Exception e) {
            log.error("Lỗi khi lấy file Record từ Event ID: " + eventId, e);
        }
        return null;
    }

    // =======================================================
    // 4. LẤY TẤT CẢ LINK RECORD
    // =======================================================
    @Override
    public List<String> getAllRecordingUrlsFromEvent(Long adminId, String eventId) {
        List<String> videoUrls = new java.util.ArrayList<>();
        try {
            Calendar service = getCalendarService();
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
    }
}
