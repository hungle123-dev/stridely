import type { FieldValues, Path, UseFormSetError } from "react-hook-form";

import { ApiError } from "./api-error";
import { problemMessage } from "./problem-messages";

/**
 * Đưa lỗi từ API vào form (coding-conventions mục 12): `422 validation-error` hiện dưới đúng ô theo `errors[].field`,
 * lỗi khác hiện ở đầu form (`root`).
 */
export function applyProblemToForm<T extends FieldValues>(
  error: unknown,
  setError: UseFormSetError<T>,
): void {
  if (error instanceof ApiError && error.is("validation-error") && error.problem.errors?.length) {
    for (const fieldError of error.problem.errors) {
      setError(fieldError.field as Path<T>, { message: fieldError.message });
    }
    return;
  }
  setError("root", { message: problemMessage(error) });
}
