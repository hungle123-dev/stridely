"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { useRouter } from "next/navigation";
import { useForm } from "react-hook-form";

import { FormError } from "@/components/form-error";
import { SubmitButton } from "@/components/submit-button";
import { TextField } from "@/components/text-field";
import { applyProblemToForm } from "@/lib/apply-problem-to-form";

import { useLogIn } from "../api/log-in";
import { nextPathFromUrl } from "../lib/next-path-from-url";
import { logInSchema, type LogInInput } from "../schemas/log-in.schema";

export function LogInForm() {
  const router = useRouter();
  const logIn = useLogIn();
  const {
    register,
    handleSubmit,
    setError,
    formState: { errors },
  } = useForm<LogInInput>({
    resolver: zodResolver(logInSchema),
    defaultValues: { email: "", password: "" },
  });

  const onSubmit = handleSubmit((values) =>
    logIn.mutate(values, {
      onSuccess: () => router.replace(nextPathFromUrl()),
      onError: (error) => applyProblemToForm(error, setError),
    }),
  );

  return (
    <form onSubmit={onSubmit} noValidate className="flex flex-col gap-4">
      <FormError message={errors.root?.message} />
      <TextField
        label="Email"
        type="email"
        autoComplete="email"
        error={errors.email?.message}
        {...register("email")}
      />
      <TextField
        label="Mật khẩu"
        type="password"
        autoComplete="current-password"
        error={errors.password?.message}
        {...register("password")}
      />
      <SubmitButton pending={logIn.isPending} pendingLabel="Đang đăng nhập...">
        Đăng nhập
      </SubmitButton>
    </form>
  );
}
