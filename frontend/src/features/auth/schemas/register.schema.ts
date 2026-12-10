import { z } from "zod";

import { emailSchema } from "./email.schema";

// Chép từ backend (RegisterUserCommand, User.MAX_FULL_NAME_LENGTH) để báo lỗi sớm; backend vẫn kiểm lại
export const PASSWORD_MIN_LENGTH = 8;
export const PASSWORD_MAX_LENGTH = 128;
const FULL_NAME_MAX_LENGTH = 100;

export const registerSchema = z.object({
  email: emailSchema,
  password: z
    .string()
    .min(PASSWORD_MIN_LENGTH, `Mật khẩu tối thiểu ${PASSWORD_MIN_LENGTH} ký tự.`)
    .max(PASSWORD_MAX_LENGTH, `Mật khẩu tối đa ${PASSWORD_MAX_LENGTH} ký tự.`),
  fullName: z
    .string()
    .trim()
    .min(1, "Nhập họ tên.")
    .max(FULL_NAME_MAX_LENGTH, `Họ tên tối đa ${FULL_NAME_MAX_LENGTH} ký tự.`),
});

export type RegisterInput = z.infer<typeof registerSchema>;
