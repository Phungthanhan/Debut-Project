package org.example.goalinproject.common.gg_meet;


public interface GoogleMeetService {
    String getAuthorizationUrl(String email) throws Exception;
    void saveTokenFromCode(String code, String email) throws Exception;
    String createMeetingForAdmin(Long adminId) throws Exception;
}
