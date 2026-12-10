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
  ) {
    super(problem.title);
    this.name = "ApiError";
  }

  /** `error.is("out-of-stock")` */
  is(type: string): boolean {
    return this.problem.type.endsWith(`/${type}`);
  }

  static async fromResponse(response: Response): Promise<ApiError> {
    const contentType = response.headers.get("content-type") ?? "";
    if (contentType.includes("application/problem+json")) {
      return new ApiError(response.status, (await response.json()) as Problem);
    }
    return new ApiError(response.status, {
      type: "about:blank",
      title: response.statusText || "Lỗi không xác định",
      status: response.status,
      requestId: response.headers.get("x-request-id") ?? undefined,
    });
  }
}
