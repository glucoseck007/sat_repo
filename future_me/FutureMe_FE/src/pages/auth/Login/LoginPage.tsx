import React, { useState } from "react";
import { Form, Button, Row, Col, Spinner, Alert } from "react-bootstrap";
import { FaCheckCircle, FaExclamationTriangle } from "react-icons/fa";
import { useNavigate } from "react-router-dom";
import { useAppDispatch, useAppSelector } from "../../../redux/hooks";
import { login } from "../../../redux/slices/authSlice";
import logo from "../../../assets/images/header_logo.png";
import "./LoginPage.scss";
import LoadingLink from "../../../components/common/links/LoadingLink";
import HCaptcha from "@hcaptcha/react-hcaptcha";

const LoginPage = () => {
  const [formData, setFormData] = useState({ email: "", password: "" });
  const [localError, setLocalError] = useState<string | null>(null); // Local error state
  const [successMessage, setSuccessMessage] = useState<string | null>(null); // Success message state
  const dispatch = useAppDispatch();
  const { isLoading, error: reduxError } = useAppSelector(
    (state) => state.auth
  );
  const navigate = useNavigate();

  const [captchaToken, setCaptchaToken] = useState<string | null>(null);
  const [captchaError, setCaptchaError] = useState<string | null>(null);

  const handleValidateEmail = (email: string) => {
    const regexEmail = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return regexEmail.test(email);
  };

  const handleValidatePhoneNumber = (phone: string) => {
    const regexPhoneNumber = /(84|0[3|5|7|8|9])+([0-9]{8})\b/g;

    return phone.match(regexPhoneNumber) ? true : false;
  };

  const handleCaptchaVerify = (token: string) => {
    setCaptchaToken(token);
    setCaptchaError(null); // Clear any previous captcha errors
  };

  const handleCaptchaExpire = () => {
    setCaptchaToken(null);
    setCaptchaError("Captcha expired, please complete it again.");
  };

  const handleLogin = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    if (!captchaToken) {
      setCaptchaError("Please complete the captcha verification.");
      return;
    }

    if (!formData.email.trim() || !formData.password.trim()) {
      setLocalError("Email/Phone and Password are both required!");
      setSuccessMessage(null);
      return;
    }

    const isEmail = handleValidateEmail(formData.email.trim());
    const isPhone = handleValidatePhoneNumber(formData.email.trim());
    if (!isEmail && !isPhone) {
      setLocalError(
        "Credentials must be a valid email address or Vietnamese phone number."
      );
      return;
    }

    setLocalError(null);
    setSuccessMessage(null);

    try {
      const result = await dispatch(login(formData)).unwrap();
      if (result) {
        setSuccessMessage("Login successful!");
        setTimeout(() => {
          navigate("/");
        }, 1000);
      }
    } catch (err) {
      // Redux error will be set in the store, no need to handle it here
    }
  };

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const renderAlertIcon = (isSuccess: boolean) => {
    return isSuccess ? (
      <FaCheckCircle className="alert-icon" />
    ) : (
      <FaExclamationTriangle className="alert-icon" />
    );
  };

  return (
    <div className="login-container">
      <LoadingLink to="/" className="logo-container">
        <img src={logo} alt="FutureMe Logo" style={{height: "60px"}}/>
      </LoadingLink>

      <Row className="login-form">
        <Col md={6} className="d-flex flex-column align-items-start">
          <h4>Đăng nhập tài khoản</h4>
        </Col>

        <Col md={6}>
          <Form onSubmit={handleLogin}>
            <Form.Group controlId="formEmail">
              <Form.Label>Email/Số điện thoại</Form.Label>
              <Form.Control
                type="text"
                placeholder="Nhập email hoặc số điện thoại"
                name="email"
                value={formData.email}
                onChange={handleChange}
                required
              />
            </Form.Group>

            <Form.Group controlId="formPassword" className="mt-3">
              <Form.Label>Mật khẩu</Form.Label>
              <Form.Control
                type="password"
                placeholder="Nhập mật khẩu"
                name="password"
                value={formData.password}
                onChange={handleChange}
                required
              />
            </Form.Group>

            <div className="mt-3">
              <HCaptcha
                sitekey={import.meta.env.VITE_HCAPTCHA_SITEKEY}
                onVerify={handleCaptchaVerify}
                onExpire={handleCaptchaExpire}
              />
              {captchaError && (
                <Alert variant="danger" className="w-100 my-2">
                  {renderAlertIcon(false)}
                  {captchaError}
                </Alert>
              )}
            </div>

            {/* Show local error (validation), Redux error, or success message */}
            {(localError || reduxError || successMessage) && (
              <Alert
                variant={successMessage ? "success" : "danger"}
                className="w-100 my-3"
              >
                {renderAlertIcon(!!successMessage)}
                {localError || reduxError || successMessage}
              </Alert>
            )}

            <div className="form-navigation">
              <Button
                variant="primary"
                type="submit"
                className="w-100"
                disabled={isLoading}
              >
                {isLoading ? (
                  <Spinner animation="border" size="sm" />
                ) : (
                  "Đăng nhập"
                )}
              </Button>
            </div>

            <div className="form-footer text-center">
              <LoadingLink to="/register" className="mx-2">
                Đăng ký
              </LoadingLink>
              |
              <LoadingLink to="/forgot-password" className="mx-2">
                Quên mật khẩu?
              </LoadingLink>
              |
              <LoadingLink to="/change-password" className="mx-2">
                Đổi mật khẩu
              </LoadingLink>
            </div>
          </Form>
        </Col>
      </Row>
    </div>
  );
};

export default LoginPage;
