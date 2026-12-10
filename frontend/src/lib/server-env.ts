import "server-only";

import { z } from "zod";

/**
 * Biến môi trường phía server, kiểm bằng Zod lúc khởi động: sai thì lỗi ngay, không đợi tới request đầu tiên.
 * Không có tiền tố NEXT_PUBLIC_ nên không bao giờ lọt xuống trình duyệt (coding-conventions mục 14).
 */
const serverEnvSchema = z.object({
  STRIDELY_API_URL: z.url().default("http://localhost:8080"),
});

export const serverEnv = serverEnvSchema.parse({
  STRIDELY_API_URL: process.env.STRIDELY_API_URL,
});
