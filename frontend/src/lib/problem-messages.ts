import { ApiError } from "./api-error";

const SECONDS_PER_MINUTE = 60;

/**
 * Câu báo lỗi cho người dùng, chọn theo slug của `problem.type` (coding-conventions mục 13). Không hiển thị nguyên
 * `detail` của server: lỗi 500 có thể chứa chi tiết kỹ thuật (architecture.md mục 6.6).
 */
const MESSAGES: Record<string, (error: ApiError) => string> = {
  "invalid-credentials": () => "Email hoặc mật khẩu không đúng.",
  "login-locked": (error) => `Bạn đã nhập sai quá nhiều lần. Thử lại sau ${minutesUntilRetry(error)} phút.`,
  "email-already-used": () => "Email này đã có tài khoản. Hãy đăng nhập.",
  "out-of-stock": () => "Không đủ hàng cho số lượng này.",
  "cart-full": () => "Giỏ hàng đã đầy. Hãy bớt sản phẩm khác trước.",
};

export function problemMessage(error: unknown): string {
  if (!(error instanceof ApiError)) {
    return "Không kết nối được máy chủ. Kiểm tra mạng rồi thử lại.";
  }
  return MESSAGES[error.slug]?.(error) ?? "Có lỗi xảy ra. Hãy thử lại.";
}

/** Làm tròn lên: còn 30 giây vẫn báo "1 phút", không báo "0 phút". */
function minutesUntilRetry(error: ApiError): number {
  return Math.max(1, Math.ceil((error.retryAfterSeconds ?? 0) / SECONDS_PER_MINUTE));
}
