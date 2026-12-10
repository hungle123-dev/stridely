/** Problem Details (RFC 9457) như backend trả về (api.md mục 1.3). */
export type Problem = {
  type: string;
  title: string;
  status: number;
  detail?: string;
  instance?: string;
  requestId?: string;
  errors?: { field: string; code: string; message: string }[];
};

/**
 * Lỗi từ API. Code rẽ nhánh theo `problem.type` (slug), không theo `title` hay `detail`
 * (coding-conventions mục 13).
 */
export class ApiError extends Error {
  constructor(
    readonly status: number,
    readonly problem: Problem,
    /** Từ header `Retry-After` (ví dụ `429 login-locked`), tính bằng giây. */
    readonly retryAfterSeconds?: number,
  ) {
    super(problem.title);
    this.name = "ApiError";
  }

  /** Phần cuối của `problem.type`: `https://stridely.dev/problems/out-of-stock` → `out-of-stock`. */
  get slug(): string {
    return this.problem.type.slice(this.problem.type.lastIndexOf("/") + 1);
  }

  /** `error.is("out-of-stock")` */
  is(type: string): boolean {
    return this.slug === type;
  }

  static async fromResponse(response: Response): Promise<ApiError> {
    const retryAfterSeconds = parseRetryAfter(response.headers.get("retry-after"));
    const contentType = response.headers.get("content-type") ?? "";
    if (contentType.includes("application/problem+json")) {
      return new ApiError(response.status, (await response.json()) as Problem, retryAfterSeconds);
    }
    return new ApiError(
      response.status,
      {
        type: "about:blank",
        title: response.statusText || "Lỗi không xác định",
        status: response.status,
        requestId: response.headers.get("x-request-id") ?? undefined,
      },
      retryAfterSeconds,
    );
  }
}

/** Backend chỉ gửi dạng số giây (api.md mục 1.3); dạng ngày giờ của HTTP không dùng nên bỏ qua. */
function parseRetryAfter(value: string | null): number | undefined {
  if (value === null || !/^\d+$/.test(value.trim())) {
    return undefined;
  }
  return Number(value);
}
