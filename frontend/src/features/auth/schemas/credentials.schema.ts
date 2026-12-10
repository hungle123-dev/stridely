import { z } from "zod";

// Chép từ backend (Email.MAX_LENGTH, RegisterUserCommand) để báo lỗi sớm; backend vẫn kiểm lại
const EMAIL_MAX_LENGTH = 254;
export const PASSWORD_MIN_LENGTH = 8;
export const PASSWORD_MAX_LENGTH = 128;

export const emailSchema = z
  .string()
  .trim()
  .min(1, "Nhập email.")
  .max(EMAIL_MAX_LENGTH, `Email tối đa ${EMAIL_MAX_LENGTH} ký tự.`)
  .pipe(z.email("Email không hợp lệ."));
