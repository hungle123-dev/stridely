import { z } from "zod";

import { emailSchema, PASSWORD_MAX_LENGTH, PASSWORD_MIN_LENGTH } from "./credentials.schema";

// Chép từ backend (User.MAX_FULL_NAME_LENGTH)
const FULL_NAME_MAX_LENGTH = 100;

export const registerSchema = z.object({
  fullName: z
    .string()
    .trim()
    .min(1, "Nhập họ tên.")
    .max(FULL_NAME_MAX_LENGTH, `Họ tên tối đa ${FULL_NAME_MAX_LENGTH} ký tự.`),
  email: emailSchema,
  password: z
    .string()
    .min(PASSWORD_MIN_LENGTH, `Mật khẩu tối thiểu ${PASSWORD_MIN_LENGTH} ký tự.`)
    .max(PASSWORD_MAX_LENGTH, `Mật khẩu tối đa ${PASSWORD_MAX_LENGTH} ký tự.`),
});

export type RegisterInput = z.infer<typeof registerSchema>;
