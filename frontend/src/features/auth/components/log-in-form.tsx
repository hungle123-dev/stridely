"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { useRouter } from "next/navigation";
import { useForm } from "react-hook-form";

import { Button } from "@/components/ui/button";
import { FormError } from "@/components/ui/form-error";
import { TextField } from "@/components/ui/text-field";
import { applyProblemToForm } from "@/lib/apply-problem-to-form";

import { useLogIn } from "../api/log-in";
import { nextPathFromUrl } from "../lib/next-path";
import { logInSchema, type LogInInput } from "../schemas/log-in.schema";

export function LogInForm() {
  const router = useRouter();
  const logIn = useLogIn();
  const form = useForm<LogInInput>({
    resolver: zodResolver(logInSchema),
    defaultValues: { email: "", password: "" },
  });
  const { errors } = form.formState;

  const onSubmit = form.handleSubmit((values) =>
    logIn.mutate(values, {
      onSuccess: () => router.replace(nextPathFromUrl()),
      onError: (error) => applyProblemToForm(error, form.setError),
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
        {...form.register("email")}
      />
      <TextField
        label="Mật khẩu"
        type="password"
        autoComplete="current-password"
        error={errors.password?.message}
        {...form.register("password")}
      />
      <Button type="submit" disabled={logIn.isPending}>
        {logIn.isPending ? "Đang đăng nhập..." : "Đăng nhập"}
      </Button>
    </form>
  );
}
