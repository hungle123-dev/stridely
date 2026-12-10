import { z } from "zod";

/**
 * Biến môi trường công khai, dùng được ở trình duyệt. Có tiền tố NEXT_PUBLIC_ nên Next.js chép giá trị vào bundle lúc
 * build: không bao giờ đặt secret ở đây (coding-conventions mục 14). Phải đọc đúng tên tĩnh `process.env.NEXT_PUBLIC_X`
 * thì Next.js mới thay được.
 */
const publicEnvSchema = z.object({
  NEXT_PUBLIC_API_URL: z.url().default("http://localhost:8080"),
});

export const publicEnv = publicEnvSchema.parse({
  NEXT_PUBLIC_API_URL: process.env.NEXT_PUBLIC_API_URL,
});
