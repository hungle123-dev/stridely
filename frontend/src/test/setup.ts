import "@testing-library/jest-dom/vitest";

import { cleanup } from "@testing-library/react";
import { afterAll, afterEach, beforeAll } from "vitest";

import { server } from "./msw/server";

// Request không có handler là lỗi: test không được lặng lẽ gọi ra mạng thật
beforeAll(() => server.listen({ onUnhandledFrame: "error" }));

afterEach(() => {
  cleanup();
  // Giỏ tạm của khách lưu ở localStorage (features/cart): không để lọt sang test sau
  localStorage.clear();
  server.resetHandlers();
});

afterAll(() => server.close());
