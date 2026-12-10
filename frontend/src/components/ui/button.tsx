import type { ComponentProps } from "react";

const VARIANTS = {
  primary: "rounded bg-neutral-900 font-semibold text-white hover:bg-neutral-700 disabled:bg-neutral-300",
  link: "underline-offset-4 hover:underline disabled:opacity-60",
};

const SIZES = {
  md: "px-4 py-2",
  lg: "px-6 py-3",
};

type ButtonProps = ComponentProps<"button"> & {
  variant?: keyof typeof VARIANTS;
  size?: keyof typeof SIZES;
};

export function Button({
  variant = "primary",
  size = "md",
  type = "button",
  className = "",
  ...props
}: ButtonProps) {
  const sizeClass = variant === "link" ? "" : SIZES[size];
  return <button type={type} className={`${VARIANTS[variant]} ${sizeClass} ${className}`} {...props} />;
}
