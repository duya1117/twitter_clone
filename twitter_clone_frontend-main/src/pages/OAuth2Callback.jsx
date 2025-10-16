import { useNavigate, useSearchParams } from "react-router-dom";
import useAuthStore from "../store/authStore";
import { useEffect } from "react";

function parseJwt(token) {
  try {
    const base64Url = token.split(".")[1];
    const base64 = base64Url.replace(/-/g, "+").replace(/_/g, "/");
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split("")
        .map((c) => "%" + ("00" + c.charCodeAt(0).toString(16)).slice(-2))
        .join("")
    );
    return JSON.parse(jsonPayload);
  } catch (e) {
    console.error("❌ JWT 파싱 오류:", e);
    return null;
  }
}

const OAuth2Callback = () => {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const { setAuth } = useAuthStore();

  useEffect(() => {
    const token = searchParams.get("token");
    const refreshToken = searchParams.get("refreshToken");
    const error = searchParams.get("error");

    if (error) {
      navigate("/login");
      return;
    }

    if (token && refreshToken) {
      localStorage.setItem("accessToken", token);
      localStorage.setItem("refreshToken", refreshToken);

      const payload = parseJwt(token);
      if (!payload) {
        navigate("/login");
        return;
      }

      const user = {
        id: payload.id,
        email: payload.email,
        username: payload.username,
        fullName: payload.fullName,
        profileImageUrl: payload.profileImageUrl || null,
        bio: payload.bio || null,
      };

      localStorage.setItem("user", JSON.stringify(user));

      setAuth({
        user,
        isAuthenticated: true,
        loading: false,
        error: null,
      });

      setTimeout(() => navigate("/"), 150);
    } else {
      navigate("/login");
    }
  }, [searchParams, navigate, setAuth]);

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-purple-400 via-pink-500 to-orange-400">
      <div className="text-white text-center">
        <div className="animate-spin rounded-full h-16 w-16 border-b-2 border-white mx-auto mb-4"></div>
        <p className="text-lg font-medium">로그인 중입니다...</p>
      </div>
    </div>
  );
};

export default OAuth2Callback;
