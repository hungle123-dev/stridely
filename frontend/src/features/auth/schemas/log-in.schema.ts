import { z } from "zod";

import { emailSchema } from "./email.schema";
import { PASSWORD_MAX_LENGTH } from "./register.schema";

/** Đăng nhập không kiểm độ dài tối thiểu: báo "mật khẩu ngắn" chỉ giúp kẻ dò mật khẩu, không giúp người dùng. */
export const logInSchema = z.object({
  email: emailSchema,
  password: z
    .string()
    .min(1, "Nhập mật khẩu.")
    .max(PASSWORD_MAX_LENGTH, `Mật khẩu tối đa ${PASSWORD_MAX_LENGTH} ký tự.`),
});

export type LogInInput = z.infer<typeof logInSchema>;
