import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";

export function TeacherResetPage() {
    const navigate = useNavigate();
    const [error, setError] = useState("");
    const [busy, setBusy] = useState(false);

    async function submit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();
        const data = new FormData(event.currentTarget);
        const loginId = String(data.get("loginId")).trim();
        const password = String(data.get("password"));
        if (password !== data.get("confirm")) return setError("새 비밀번호가 서로 다릅니다.");
        if (!/^(?=.*[a-zA-Z])(?=.*[0-9])(?=.*[!@$%^&*])[a-zA-Z0-9!@$%^&*]{8,20}$/.test(password))
            return setError("아래 비밀번호 조건을 확인해 주세요.");
        setBusy(true);
        setError("");
        try {
            const response = await fetch(`${import.meta.env.VITE_API_BASE_URL}/api/auth/teacher/reset`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ loginId, code: data.get("code"), password }),
            });
            if (response.status === 204) {
                navigate("/login", { replace: true, state: {
                    successMessage: "비밀번호를 변경했습니다. 새 비밀번호로 로그인해 주세요.",
                } });
            } else {
                setError(response.status === 404 ? "임시 재설정이 종료되었거나 비활성 상태입니다."
                    : response.status === 403 ? "선생님 아이디와 확인번호를 확인해 주세요."
                    : "변경하지 못했습니다. 서버 상태를 확인해 주세요.");
            }
        } catch {
            setError("서버에 연결할 수 없습니다.");
        } finally {
            setBusy(false);
        }
    }

    return (
        <main className="min-h-screen bg-blue-50 flex items-center justify-center p-5">
            <form onSubmit={submit} className="w-full max-w-md rounded-3xl bg-white p-8 shadow-sm space-y-5">
                <h1 className="text-xl font-bold text-gray-900">선생님 비밀번호 재설정</h1>
                {[
                    ["loginId", "선생님 아이디", "username"],
                    ["code", "확인번호", "one-time-code"],
                    ["password", "새 비밀번호", "new-password"],
                    ["confirm", "새 비밀번호 확인", "new-password"],
                ].map(([name, label, completion]) => (
                    <label key={name} className="block text-sm font-semibold text-gray-700">
                        {label}
                        <input required name={name} autoComplete={completion}
                            type={name === "loginId" ? "text" : "password"}
                            inputMode={name === "code" ? "numeric" : undefined}
                            className="mt-2 block w-full rounded-xl border border-gray-200 px-4 py-3 focus:ring-2 focus:ring-blue-400"/>
                    </label>
                ))}
                <p className="text-sm text-gray-600">영문, 숫자, 특수문자(!@$%^&amp;*)를 모두 포함해 8~20자로 입력하세요.</p>
                {error && <p role="alert" className="text-sm text-red-600">{error}</p>}
                <button disabled={busy} className="w-full rounded-2xl bg-blue-500 py-4 font-bold text-white disabled:opacity-50">
                    {busy ? "변경 중…" : "비밀번호 변경"}
                </button>
                <Link to="/login" className="block text-center text-sm text-blue-600">로그인으로 돌아가기</Link>
            </form>
        </main>
    );
}
