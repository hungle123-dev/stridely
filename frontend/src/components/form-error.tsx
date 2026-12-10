type FormErrorProps = {
  message?: string;
};

/** Lỗi chung của form (không thuộc ô nào). `role="alert"` để trình đọc màn hình đọc ngay khi lỗi hiện ra. */
export function FormError({ message }: FormErrorProps) {
  if (!message) {
    return null;
  }
  return (
    <p role="alert" className="rounded bg-red-50 px-3 py-2 text-sm text-red-700">
      {message}
    </p>
  );
}
