type LoadingProps = {
  label: string;
};

export function Loading({ label }: LoadingProps) {
  return (
    <p role="status" className="text-sm text-neutral-500">
      {label}
    </p>
  );
}
