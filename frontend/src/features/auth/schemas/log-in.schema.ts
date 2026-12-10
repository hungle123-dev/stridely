import { z } from "zod";

import { emailSchema, PASSWORD_MAX_LENGTH } from "./credentials.schema";

/** Không kiểm độ dài tối thiểu: báo "mật khẩu quá ngắn" lúc đăng nhập chỉ giúp kẻ dò mật khẩu. */
export const logInSchema = z.object({
  email: emailSchema,
  password: z
    .string()
    .min(1, "Nhập mật khẩu.")
    .max(PASSWORD_MAX_LENGTH, `Mật khẩu tối đa ${PASSWORD_MAX_LENGTH} ký tự.`),
});

export type LogInInput = z.infer<typeof logInSchema>;
