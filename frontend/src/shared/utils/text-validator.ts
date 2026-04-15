// File: src/shared/utils/text-validator.ts

// 1. Từ điển từ cấm (Starter Kit) - Bạn có thể bổ sung thêm
const BAD_WORDS = [
  // Tiếng Việt
  'đm', 'địt', 'đụ', 'lồn', 'cặc', 'buồi', 'đĩ', 'điếm', 'vcl', 'vãi lồn', 'vãi l', 
  'vl', 'đcm', 'dcm', 'tss', 'thằng chó', 'con chó', 'chó đẻ', 'ngu học', 'óc chó',
  'mẹ mày', 'bố mày', 'phò', 'cave', 'địt cụ', 'địt mẹ',
  
  // Tiếng Anh
  'fuck', 'fucking', 'shit', 'bitch', 'asshole', 'dick', 'cunt', 'pussy', 'bastard', 
  'slut', 'whore', 'motherfucker', 'bullshit', 'damn'
];

/**
 * Kiểm tra xem văn bản có chứa từ cấm không
 * Sử dụng Regex để bắt chính xác từ, tránh lỗi nhận diện nhầm (VD: từ "classic" có chữ "ass")
 */
export const containsProfanity = (text: string): boolean => {
  if (!text) return false;
  const lowerText = text.toLowerCase();
  
  // Tạo pattern dạng: (^|\s)(đm|địt|fuck|...)(?=\s|[.,!?]|$)
  // Sẽ bắt chính xác các từ đứng độc lập
  const pattern = new RegExp(`(^|\\s)(${BAD_WORDS.join('|')})(?=\\s|[.,!?]|$)`, 'i');
  
  return pattern.test(lowerText);
};

/**
 * Đếm số lượng từ trong văn bản
 */
export const getWordCount = (text: string): number => {
  if (!text) return 0;
  // Xóa khoảng trắng thừa ở đầu/cuối và tách từ bằng khoảng trắng (bao gồm cả dấu tab, xuống dòng)
  const words = text.trim().split(/\s+/).filter(word => word.length > 0);
  return words.length;
};