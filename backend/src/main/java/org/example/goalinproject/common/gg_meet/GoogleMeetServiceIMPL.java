package org.example.goalinproject.common.gg_meet;

import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.CalendarScopes;
import com.google.api.services.calendar.model.*;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.entity.UserGoogleToken;
import org.example.goalinproject.repository.UserGoogleTokenRepository;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Collections;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GoogleMeetServiceIMPL implements GoogleMeetService {
    private static final String CREDENTIALS_FILE_PATH = "/client_secret.json";
    private static final String REDIRECT_URI = "http://localhost:8080/api/v1/google/callback";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final String APPLICATION_NAME = "Goalin System";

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

    // 3. Tạo Meeting (Dành cho Admin)
    public String createMeetingForAdmin(Long adminId) throws Exception {
        // Tìm token của Admin đang thao tác
        UserGoogleToken token = tokenRepo.findByUserId(adminId)
                .orElseThrow(() -> new RuntimeException("Bạn (Admin) chưa kết nối Google Calendar. Vui lòng vào trang Profile để kết nối trước!"));

        // Cấu hình Credential
        GoogleCredential credential = new GoogleCredential.Builder()
                .setTransport(GoogleNetHttpTransport.newTrustedTransport())
                .setJsonFactory(JSON_FACTORY)
                .setClientSecrets(loadClientSecrets())
                .build()
                .setAccessToken(token.getAccessToken())
                .setRefreshToken(token.getRefreshToken());

        // Refresh token nếu hết hạn
        if (token.getExpirationTime() != null && token.getExpirationTime() < System.currentTimeMillis() + 300000) {
            if(credential.refreshToken()) {
                token.setAccessToken(credential.getAccessToken());
                token.setExpirationTime(System.currentTimeMillis() + 3600000);
                tokenRepo.save(token);
            }
        }

        Calendar service = new Calendar.Builder(GoogleNetHttpTransport.newTrustedTransport(), JSON_FACTORY, credential)
                .setApplicationName(APPLICATION_NAME)
                .build();

        // Tạo Event
        Event event = new Event()
                .setSummary("Goalin Coaching Session")
                .setDescription("Lớp học Coaching 1:1 (Được tạo bởi Admin)");

        long startMillis = System.currentTimeMillis() + 600000;
        EventDateTime start = new EventDateTime().setDateTime(new com.google.api.client.util.DateTime(startMillis)).setTimeZone("Asia/Ho_Chi_Minh");
        event.setStart(start);
        EventDateTime end = new EventDateTime().setDateTime(new com.google.api.client.util.DateTime(startMillis + 3600000)).setTimeZone("Asia/Ho_Chi_Minh");
        event.setEnd(end);

        ConferenceSolutionKey conferenceSolutionKey = new ConferenceSolutionKey().setType("hangoutsMeet");
        CreateConferenceRequest createRequest = new CreateConferenceRequest()
                .setRequestId(UUID.randomUUID().toString())
                .setConferenceSolutionKey(conferenceSolutionKey);

        ConferenceData conferenceData = new ConferenceData().setCreateRequest(createRequest);
        event.setConferenceData(conferenceData);

        Event createdEvent = service.events().insert("primary", event)
                .setConferenceDataVersion(1)
                .execute();

        // Lấy link
        if (createdEvent.getConferenceData() != null && createdEvent.getConferenceData().getEntryPoints() != null) {
            for (EntryPoint ep : createdEvent.getConferenceData().getEntryPoints()) {
                if ("video".equals(ep.getEntryPointType())) {
                    return ep.getUri();
                }
            }
        }
        return null;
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
                Collections.singletonList(CalendarScopes.CALENDAR))
                .setAccessType("offline")
                .build();
    }
}
