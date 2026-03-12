import { Col, Form, Row, Button, Spinner } from "react-bootstrap";
import logo from "../../../assets/images/header_logo.png";
import "./VerifyAccount.scss";
import { useNavigate } from "react-router-dom";
import { useState } from "react";
import axios from "axios";
import { toast } from "react-toastify";

interface FormDataType {
  verifyCode: string;
}

function VerifyAccount() {
  const [isLoading, setIsLoading] = useState<boolean>(false);
  const navigate = useNavigate();
  const [formData, setFormData] = useState<FormDataType>({
    verifyCode: "",
  });

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const submitForm = async (e: React.FormEvent) => {
    e.preventDefault();
    const email = localStorage.getItem('registerAccount');

    if (!email) {
      toast.error("Không tìm thấy email đăng ký");
      return;
    }

    const submitData = {
      email: email,
      otp: formData.verifyCode,
    };

    try {
      setIsLoading(true);
      //@ts-ignore
      const response = await axios.post(
        `${import.meta.env.VITE_BACKEND_API}/auth/account/email/otp-verify`,
        submitData,
        {
          withCredentials: true,
          headers: {
            'x-one-time-uuid': crypto.randomUUID(),
            'x-event-time': new Date().toISOString(),
          },
        }
      );
      toast.success("Xác thực tài khoản thành công! Đang chuyển hướng...");
      localStorage.removeItem('registerAccount');
      setTimeout(() => {
        navigate('/login');
      }, 2000);
    } catch (error: any) {
      toast.error('Lỗi khi xác thực: ' + error.message);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="verify-container">
      <div className="logo-container">
        <img src={logo} alt="FutureMe Logo" style={{height: "60px"}}/>
      </div>

      <Row>
        <Col md={6} className="d-flex flex-column align-items-start">
          <h4>Xác thực tài khoản</h4>
          <p className="text-muted">Vui lòng nhập mã OTP đã được gửi đến email của bạn</p>
        </Col>

        <Col md={6}>
          <Form onSubmit={submitForm}>
            <Form.Group controlId="formVerifyCode" className="mb-3">
              <Form.Label>Mã OTP</Form.Label>
              <Form.Control
                type="text"
                placeholder="Nhập 6 chữ số OTP"
                name="verifyCode"
                value={formData.verifyCode}
                onChange={handleChange}
                required
                pattern="[0-9]{6}"
                maxLength={6}
                inputMode="numeric" 
              />
              <Form.Text className="text-muted">
                Vui lòng kiểm tra email và nhập mã OTP 6 chữ số
              </Form.Text>
            </Form.Group>

            <div className="form-navigation">
              <Button
                variant="primary"
                type="submit"
                className="w-100"
                disabled={isLoading || formData.verifyCode.length !== 6}
              >
                {isLoading ? (
                  <Spinner animation="border" size="sm" />
                ) : (
                  "Xác thực"
                )}
              </Button>
            </div>
          </Form>
        </Col>
      </Row>
    </div>
  );
}

export default VerifyAccount;