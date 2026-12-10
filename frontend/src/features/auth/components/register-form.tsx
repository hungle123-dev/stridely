"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { useRouter } from "next/navigation";
import { useForm } from "react-hook-form";

import { Button } from "@/components/ui/button";
import { FormError } from "@/components/ui/form-error";
import { TextField } from "@/components/ui/text-field";
import { applyProblemToForm } from "@/lib/apply-problem-to-form";

import { useRegister } from "../api/register";
import { nextPathFromUrl } from "../lib/next-path";
import { PASSWORD_MAX_LENGTH, PASSWORD_MIN_LENGTH } from "../schemas/credentials.schema";
import { registerSchema, type RegisterInput } from "../schemas/register.schema";

export function RegisterForm() {
  const router = useRouter();
  const register = useRegister();
  const form = useForm<RegisterInput>({
    resolver: zodResolver(registerSchema),
    defaultValues: { fullName: "", email: "", password: "" },
  });
  const { errors } = form.formState;

  const onSubmit = form.handleSubmit((values) =>
    register.mutate(values, {
      onSuccess: () => router.replace(nextPathFromUrl()),
      onError: (error) => applyProblemToForm(error, form.setError),
    }),
  );

  return (
    <form onSubmit={onSubmit} noValidate className="flex flex-col gap-4">
      <FormError message={errors.root?.message} />
      <TextField
        label="Họ tên"
        autoComplete="name"
        error={errors.fullName?.message}
        {...form.register("fullName")}
      />
      <TextField
        label="Email"
        type="email"
        autoComplete="email"
        error={errors.email?.message}
        {...form.register("email")}
      />
      <TextField
        label="Mật khẩu"
        type="password"
        autoComplete="new-password"
        hint={`Từ ${PASSWORD_MIN_LENGTH} đến ${PASSWORD_MAX_LENGTH} ký tự.`}
        error={errors.password?.message}
        {...form.register("password")}
      />
      <Button type="submit" disabled={register.isPending}>
        {register.isPending ? "Đang tạo tài khoản..." : "Tạo tài khoản"}
      </Button>
    </form>
  );
}
