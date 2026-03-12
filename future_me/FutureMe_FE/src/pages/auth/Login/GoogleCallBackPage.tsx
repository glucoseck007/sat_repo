import { useEffect } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { useDispatch } from "react-redux";
import { handleGoogleCallback } from "../../../redux/slices/authSlice";
import { AppDispatch } from "../../../redux/store";
import SpinnerComponent from "../../../components/common/spinner/spinner";
import { toast } from "react-toastify";
import { useTranslation } from "react-i18next";

const GoogleCallbackPage = () => {
  const [searchParams] = useSearchParams();
  const dispatch = useDispatch<AppDispatch>();
  const navigate = useNavigate();
  const { t } = useTranslation();

  useEffect(() => {
    const handleCallback = async () => {
      const code = searchParams.get("code");
      if (code) {
        try {
          const resultAction = await dispatch(handleGoogleCallback(code));
          if (handleGoogleCallback.fulfilled.match(resultAction)) {
            toast.success(t("Đăng nhập Google thành công!"), {
              /* options */
            });
            await new Promise((resolve) => setTimeout(resolve, 1500));
            navigate("/");
          } else {
            throw new Error(resultAction.payload as string);
          }
        } catch (error: any) {
          toast.error(t("Đã xảy ra lỗi khi đăng nhập Google:", { message: error.message }), {
            /* options */
          });
          await new Promise((resolve) => setTimeout(resolve, 1500));
          navigate("/login");
        }
      }
    };
    handleCallback();
  }, [searchParams, dispatch, navigate, t]);

  return (
    <div style={{ height: "100vh" }}>
      <SpinnerComponent />
    </div>
  );
};

export default GoogleCallbackPage;
