"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { useRouter } from "next/navigation";
import { useForm } from "react-hook-form";

import { FormError } from "@/components/form-error";
import { SubmitButton } from "@/components/submit-button";
import { TextField } from "@/components/text-field";
import { applyProblemToForm } from "@/lib/apply-problem-to-form";

import { useRegister } from "../api/register";
import { nextPathFromUrl } from "../lib/next-path-from-url";
import {
  PASSWORD_MAX_LENGTH,
  PASSWORD_MIN_LENGTH,
  registerSchema,
  type RegisterInput,
} from "../schemas/register.schema";

export function RegisterForm() {
  const router = useRouter();
  const registerUser = useRegister();
  const {
    register,
    handleSubmit,
    setError,
    formState: { errors },
  } = useForm<RegisterInput>({
    resolver: zodResolver(registerSchema),
    defaultValues: { fullName: "", email: "", password: "" },
  });

  const onSubmit = handleSubmit((values) =>
    registerUser.mutate(values, {
      onSuccess: () => router.replace(nextPathFromUrl()),
      onError: (error) => applyProblemToForm(error, setError),
    }),
  );

  return (
    <form onSubmit={onSubmit} noValidate className="flex flex-col gap-4">
      <FormError message={errors.root?.message} />
      <TextField
        label="Họ tên"
        autoComplete="name"
        error={errors.fullName?.message}
        {...register("fullName")}
      />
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
        autoComplete="new-password"
        hint={`Từ ${PASSWORD_MIN_LENGTH} đến ${PASSWORD_MAX_LENGTH} ký tự.`}
        error={errors.password?.message}
        {...register("password")}
      />
      <SubmitButton pending={registerUser.isPending} pendingLabel="Đang tạo tài khoản...">
        Tạo tài khoản
      </SubmitButton>
    </form>
  );
}
