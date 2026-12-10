import type { ComponentProps } from "react";

const FIELD_CLASS = "rounded border border-neutral-300 px-3 py-2 aria-invalid:border-red-600";

export function Input({ className = "", ...props }: ComponentProps<"input">) {
  return <input className={`${FIELD_CLASS} ${className}`} {...props} />;
}

export function Select({ className = "", ...props }: ComponentProps<"select">) {
  return <select className={`${FIELD_CLASS} ${className}`} {...props} />;
}
