package org.example.goalinproject.common.notification.email;

import org.example.goalinproject.entity.CrmTemplate;
import java.util.List;

public interface CrmTemplateService {

    /**
     * Lấy danh sách toàn bộ mẫu Email đang có trong Database
     */
    List<CrmTemplate> getAllTemplatesFromDb();

    /**
     * Gọi API lên Brevo để kéo danh sách mẫu mới nhất về và cập nhật vào Database
     */
    List<CrmTemplate> syncTemplatesFromBrevo();
}