import type { ReactNode } from "react";

type SubmitButtonProps = {
  pending: boolean;
  pendingLabel: string;
  children: ReactNode;
};

/** Khóa nút khi đang gửi để một lần bấm không thành hai request (coding-conventions mục 12). */
export function SubmitButton({ pending, pendingLabel, children }: SubmitButtonProps) {
  return (
    <button
      type="submit"
      disabled={pending}
      className="rounded bg-neutral-900 px-4 py-2 font-semibold text-white disabled:opacity-60"
    >
      {pending ? pendingLabel : children}
    </button>
  );
}
