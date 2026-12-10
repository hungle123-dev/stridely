import { http, HttpResponse } from "msw";

/** Problem Details như backend trả (api.md mục 1.3). */
export function problem(
  status: number,
  slug: string,
  init: {
    headers?: Record<string, string>;
    errors?: { field: string; code: string; message: string }[];
  } = {},
) {
  return HttpResponse.json(
    { type: `https://stridely.dev/problems/${slug}`, title: slug, status, errors: init.errors },
    { status, headers: { "content-type": "application/problem+json", ...init.headers } },
  );
}

/** Mặc định là khách. Test cần khác thì `server.use(...)` để ghi đè trong test đó. */
export const handlers = [http.get("*/api/v1/me", () => problem(401, "unauthorized"))];
