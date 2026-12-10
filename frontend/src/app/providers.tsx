"use client";

import { QueryClientProvider } from "@tanstack/react-query";
import { useState, type ReactNode } from "react";

import { makeQueryClient } from "@/lib/query-client";

type ProvidersProps = {
  children: ReactNode;
};

/**
 * Tạo QueryClient trong component, không dùng biến toàn cục: trên server, biến toàn cục dùng chung giữa các request
 * nên dữ liệu của người này có thể lọt sang người khác.
 */
export function Providers({ children }: ProvidersProps) {
  const [queryClient] = useState(makeQueryClient);
  return <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>;
}
