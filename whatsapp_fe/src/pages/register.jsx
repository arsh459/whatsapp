import RegisterForm from "../components/auth/RegisterForm"

export default function Register() {
  return (
    <div className="min-h-dvh dark:bg-dark_bg_1 flex items-center justify-center px-4 py-[19px]">
      {/* Container */}
      <div className="flex w-full max-w-[1600px] mx-auto">
        {/* Register form */}
        <RegisterForm />
      </div>
    </div>
  )
}
