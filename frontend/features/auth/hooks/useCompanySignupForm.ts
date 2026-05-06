import { useState } from "react";
import { useRouter } from "next/navigation";
import { companySignup } from "@/features/auth/api/authApi";
import type { CompanySignupRequest } from "@/features/auth/types/auth.types";

interface SignupFormState extends CompanySignupRequest {
  confirmPassword: string;
}

interface SignupErrors {
  password?: string;
  confirmPassword?: string;
  submit?: string;
}

export function useCompanySignupForm() {
  const router = useRouter();
  const [form, setForm] = useState<SignupFormState>({
    companyName: "",
    businessNumber: "",
    email: "",
    password: "",
    confirmPassword: "",
  });
  const [errors, setErrors] = useState<SignupErrors>({});
  const [isSubmitting, setSubmitting] = useState(false);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
    setErrors((prev) => ({ ...prev, [name]: undefined, submit: undefined }));
  };

  const validatePassword = (pwd: string) => {
    if (pwd.length < 8) return "비밀번호는 8자 이상이어야 합니다.";
    if (!/[A-Z]/.test(pwd)) return "영문 대문자를 최소 1개 포함해야 합니다.";
    if (!/[0-9]/.test(pwd)) return "숫자를 최소 1개 포함해야 합니다.";
    return "";
  };

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    const passwordError = validatePassword(form.password);
    const confirmError =
      form.password === form.confirmPassword
        ? ""
        : "비밀번호가 일치하지 않습니다.";

    if (passwordError || confirmError) {
      setErrors({
        password: passwordError || undefined,
        confirmPassword: confirmError || undefined,
      });
      return;
    }

    setSubmitting(true);
    try {
      const { confirmPassword, ...request } = form;
      const response = await companySignup(request);
      alert(response.message);
      router.push("/login/company");
    } catch (error: any) {
      alert(error.response?.data?.message);
    } finally {
      setSubmitting(false);
    }
  };

  return { form, errors, isSubmitting, handleChange, handleSubmit };
}
