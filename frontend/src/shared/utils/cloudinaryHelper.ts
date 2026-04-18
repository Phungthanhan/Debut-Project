// @/shared/utils/cloudinaryHelper.ts

/**
 * Hàm biến đổi URL Cloudinary nguyên bản thành URL ảnh được tối ưu (Cắt tròn, resize chuẩn, nén dung lượng)
 * @param originalUrl URL Cloudinary nguyên bản trả về từ BE
 * @param size Kích thước vuông mong muốn (ví dụ: 150 cho avatar 150px)
 * @returns URL ảnh đã qua xử lý
 */
export const optimizeCloudinaryAvatar = (
  originalUrl: string | null | undefined,
  size: number = 150,
): string => {
  // 1. Trả về ảnh placeholder mặc định nếu không có URL
  if (!originalUrl || !originalUrl.startsWith("http")) {
    return `https://placehold.co/${size}x${size}/e2e8f0/64748b?text=No+AVT`;
  }

  // 2. Nếu không phải link Cloudinary (ví dụ link local cũ), trả về nguyên bản
  if (!originalUrl.includes("res.cloudinary.com")) {
    return originalUrl;
  }

  // 3. Chèn logic biến đổi (Transformation) vào URL
  // Cú pháp Cloudinary: .../upload/[THAM_SỐ_BIẾN_ĐỔI]/...
  // Ta sẽ chèn các tham số sau:
  // - w_size,h_size: Resize vuông đúng kích thước mong muốn (ví dụ w_150,h_150)
  // - c_fill: Cắt ảnh theo kiểu 'fill' (điền đầy khung, tránh bị bóp méo)
  // - g_face: Tự động nhận diện khuôn mặt để cắt tập trung vào mặt
  // - r_max: Cắt bo tròn tối đa (Cloudinary tự xử lý tròn xoe luôn)
  // - f_auto: Tự động chuyển đổi định dạng tối ưu nhất (ví dụ webp cho Chrome, png cho Safari)
  // - q_auto: Tự động nén dung lượng ảnh mà vẫn đảm bảo mắt thường nhìn rõ (Best practice)

  const transformation = `w_${size},h_${size},c_fill,g_face,r_max/f_auto,q_auto`;

  // Thực hiện chèn vào giữa "/upload/" và tên thư mục
  return originalUrl.replace("/upload/", `/upload/${transformation}/`);
};
