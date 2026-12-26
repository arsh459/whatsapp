import LoginForm from "../components/auth/LoginForm"

export default function Login() {
  return (
    <div className="min-h-dvh dark:bg-dark_bg_1 flex items-center justify-center px-4 py-[19px]">
      <div className="flex w-full max-w-[1600px] mx-auto">
        {/* Login form */}
        <LoginForm />
      </div>
    </div>
  )
}
