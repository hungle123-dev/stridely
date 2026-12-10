type FormErrorProps = {
  message?: string;
};

/** Lỗi chung của form, không thuộc ô nào. */
export function FormError({ message }: FormErrorProps) {
  if (!message) {
    return null;
  }
  return (
    <p role="alert" className="rounded bg-red-50 px-3 py-2 text-sm text-red-600">
      {message}
    </p>
  );
}
