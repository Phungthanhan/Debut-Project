package org.example.goalinproject.common.payment.vnpay.service;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.payment.vnpay.config.VnPayConfig;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@RequiredArgsConstructor
public class VnPayService {

    private final VnPayConfig vnPayConfig;

    public String createPaymentUrl(long amount, String txnRef, String ipAddress, String specificReturnUrl) {
        long amountInCents = amount * 100; // VNPAY BẮT BUỘC nhân 100, gửi 3000000 cho 30k là ĐÚNG

        Map<String, String> vnp_Params = vnPayConfig.getVnPayConfig();

        // 1. Return URL
        if (specificReturnUrl != null && !specificReturnUrl.isEmpty()) {
            vnp_Params.put("vnp_ReturnUrl", specificReturnUrl);
        } else {
            vnp_Params.put("vnp_ReturnUrl", vnPayConfig.getVnp_ReturnUrl());
        }

        vnp_Params.put("vnp_Amount", String.valueOf(amountInCents));
        vnp_Params.put("vnp_TxnRef", txnRef);

        // Làm sạch OrderInfo, chỉ giữ lại chữ và số (Tránh triệt để lỗi URL Encode của VNPAY)
        String safeTxnRef = txnRef.replaceAll("[^a-zA-Z0-9]", "");
        vnp_Params.put("vnp_OrderInfo", "ThanhToanGoalin" + safeTxnRef);

        // 2. Xử lý IP Localhost và Proxy (Rất hay gây lỗi chữ ký)
        if (ipAddress == null || ipAddress.isEmpty() || ipAddress.equals("0:0:0:0:0:0:0:1")) {
            ipAddress = "127.0.0.1";
        }
        // Nếu qua proxy/load balancer có nhiều IP, chỉ lấy IP đầu tiên
        if (ipAddress.contains(",")) {
            ipAddress = ipAddress.split(",")[0].trim();
        }
        vnp_Params.put("vnp_IpAddr", ipAddress);

        // 3. Múi giờ chuẩn Việt Nam
        Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");

        String vnp_CreateDate = formatter.format(cld.getTime());
        vnp_Params.put("vnp_CreateDate", vnp_CreateDate);

        cld.add(Calendar.MINUTE, 15);
        String vnp_ExpireDate = formatter.format(cld.getTime());
        vnp_Params.put("vnp_ExpireDate", vnp_ExpireDate);

        // 4. Build URL và Hash Data
        List<String> fieldNames = new ArrayList<>(vnp_Params.keySet());
        Collections.sort(fieldNames);
        StringBuilder hashData = new StringBuilder();
        StringBuilder query = new StringBuilder();

        try {
            Iterator<String> itr = fieldNames.iterator();
            while (itr.hasNext()) {
                String fieldName = itr.next();
                String fieldValue = vnp_Params.get(fieldName);
                if ((fieldValue != null) && (fieldValue.length() > 0)) {

                    // BẮT BUỘC: Encode bằng UTF-8 và đổi khoảng trắng thành %20
                    String encodedFieldName = URLEncoder.encode(fieldName, StandardCharsets.UTF_8.toString());
                    String encodedFieldValue = URLEncoder.encode(fieldValue, StandardCharsets.UTF_8.toString()).replace("+", "%20");

                    // Build hash data
                    hashData.append(encodedFieldName);
                    hashData.append('=');
                    hashData.append(encodedFieldValue);

                    // Build query
                    query.append(encodedFieldName);
                    query.append('=');
                    query.append(encodedFieldValue);

                    if (itr.hasNext()) {
                        query.append('&');
                        hashData.append('&');
                    }
                }
            }
            String queryUrl = query.toString();
            String vnp_SecureHash = hmacSHA512(vnPayConfig.getSecretKey(), hashData.toString());
            queryUrl += "&vnp_SecureHash=" + vnp_SecureHash;

            System.out.println("========== VNPAY RAW HASH DATA ==========");
            System.out.println(hashData.toString());
            System.out.println("=========================================");

            return vnPayConfig.getVnp_PayUrl() + "?" + queryUrl;

        } catch (Exception e) {
            throw new RuntimeException("Lỗi tạo URL VNPAY: " + e.getMessage());
        }
    }

    public boolean validateSignature(HttpServletRequest request) {
        try {
            Map<String, String> fields = new HashMap<>();
            for (Enumeration<String> params = request.getParameterNames(); params.hasMoreElements(); ) {
                String fieldName = params.nextElement();
                String fieldValue = request.getParameter(fieldName);
                if ((fieldValue != null) && (fieldValue.length() > 0)) {
                    fields.put(fieldName, fieldValue);
                }
            }

            String vnp_SecureHash = request.getParameter("vnp_SecureHash");
            if (fields.containsKey("vnp_SecureHashType")) {
                fields.remove("vnp_SecureHashType");
            }
            if (fields.containsKey("vnp_SecureHash")) {
                fields.remove("vnp_SecureHash");
            }

            return hashAllFields(fields).equals(vnp_SecureHash);
        } catch (Exception e) {
            return false;
        }
    }

    private String hashAllFields(Map<String, String> fields) {
        List<String> fieldNames = new ArrayList<>(fields.keySet());
        Collections.sort(fieldNames);
        StringBuilder sb = new StringBuilder();
        Iterator<String> itr = fieldNames.iterator();
        while (itr.hasNext()) {
            String fieldName = itr.next();
            String fieldValue = fields.get(fieldName);
            if ((fieldValue != null) && (fieldValue.length() > 0)) {

                try {
                    String encodedFieldName = URLEncoder.encode(fieldName, StandardCharsets.UTF_8.toString());
                    String encodedFieldValue = URLEncoder.encode(fieldValue, StandardCharsets.UTF_8.toString()).replace("+", "%20");

                    sb.append(encodedFieldName);
                    sb.append("=");
                    sb.append(encodedFieldValue);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            if (itr.hasNext()) {
                sb.append("&");
            }
        }
        return hmacSHA512(vnPayConfig.getSecretKey(), sb.toString());
    }

    private String hmacSHA512(String key, String data) {
        try {
            if (key == null || data == null) throw new NullPointerException();
            Mac hmac512 = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            hmac512.init(secretKey);
            byte[] bytes = hmac512.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();

            for (byte b : bytes) {
                // CHÚ Ý: Ép byte không dấu để tránh lỗi ffffff
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (Exception ex) {
            return "";
        }
    }
}