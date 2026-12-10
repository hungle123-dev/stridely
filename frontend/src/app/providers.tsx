"use client";

import { QueryClientProvider } from "@tanstack/react-query";
import { useState, type ReactNode } from "react";

import { makeQueryClient } from "@/lib/query-client";

/**
 * Mỗi lần mount tạo một QueryClient riêng (không dùng biến toàn cục): trên server, biến toàn cục bị dùng chung giữa
 * các request, dữ liệu của người này có thể lọt sang người khác.
 */
export function Providers({ children }: { children: ReactNode }) {
  const [queryClient] = useState(makeQueryClient);
  return <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>;
}
