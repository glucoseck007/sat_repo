// RegisterForm.tsx
import { useEffect, useState } from "react";
import {
  Form,
  Button,
  Row,
  Col,
  Spinner,
  OverlayTrigger,
  Tooltip,
} from "react-bootstrap";
import logo from "../../../assets/images/header_logo.png";
import "./RegisterForm.scss";
import axios from "axios";
import { toast } from "react-toastify";
import { useNavigate } from "react-router-dom";
import LoadingLink from "../../../components/common/links/LoadingLink";

interface FormDataType {
  firstName: string;
  lastName: string;
  dob: string;
  gender: string;
  password: string;
  confirmPassword: string;
  email: string;
  phoneNumber: string;
  province: string;
  district: string;
  ward: string;
  educationLevel: string;
  agreeTerms: boolean;
}

interface Ward {
  id: string;
  full_name: string;
}

interface District {
  id: string;
  full_name: string;
  data3?: Ward[];
}

interface Province {
  id: string;
  full_name: string;
  data2?: District[];
  data3?: Ward[];
}

const RegisterForm = () => {
  const [formData, setFormData] = useState<FormDataType>({
    firstName: "",
    lastName: "",
    dob: "",
    gender: "",
    password: "",
    confirmPassword: "",
    email: "",
    phoneNumber: "",
    province: "",
    district: "",
    ward: "",
    educationLevel: "",
    agreeTerms: false,
  });

  const [formErrors, setFormErrors] = useState<
    Partial<Record<keyof FormDataType, string>>
  >({});
  const [isLoading, setIsLoading] = useState(false);
  const [provinces, setProvinces] = useState<Province[]>([]);
  const [districts, setDistricts] = useState<District[]>([]);
  const [wards, setWards] = useState<Ward[]>([]);

  const navigate = useNavigate();

  const fetchProvince = async () => {
    try {
      const response = await axios.get(
        "https://esgoo.net/api-tinhthanh/4/0.htm"
      );
      const data = response.data.data;
      setProvinces(data);
    } catch (error) {
      console.error("Error fetching provinces:", error);
    }
  };

  useEffect(() => {
    fetchProvince();
  }, []);

  const handleChange = (
    e: React.ChangeEvent<
      HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement
    >
  ) => {
    const { name, value, type, checked } = e.target as any;
    const newValue = type === "checkbox" ? checked : value;
    const newFormData = { ...formData, [name]: newValue };

    // Update districts/wards when province changes
    if (name === "province") {
      const selectedProvince = provinces.find((p) => p.full_name === value);
      if (selectedProvince) {
        if (selectedProvince.data2) {
          setDistricts(selectedProvince.data2);
          setWards([]);
        } else if (selectedProvince.data3) {
          setDistricts([]);
          setWards(selectedProvince.data3);
        } else {
          setDistricts([]);
          setWards([]);
        }
      }
      newFormData.district = "";
      newFormData.ward = "";
    }

    // Update wards when district changes from district's data3
    if (name === "district") {
      const selectedDistrict = districts.find((d) => d.full_name === value);
      if (selectedDistrict && selectedDistrict.data3) {
        setWards(selectedDistrict.data3);
      } else {
        setWards([]);
      }
      newFormData.ward = "";
    }

    setFormData(newFormData);

    // Clear error for the changed field during validation
    if (formErrors[name as keyof FormDataType]) {
      setFormErrors({ ...formErrors, [name]: "" });
    }
  };

  const validateDob = (dob: string): string => {
    if (!dob) return "Trường này là bắt buộc";

    const birthDate = new Date(dob);
    const currentDate = new Date();
    const minYear = 1950;
    const birthYear = birthDate.getFullYear();
    const age = currentDate.getFullYear() - birthYear;

    if (birthYear < minYear) {
      return `Năm sinh phải từ ${minYear} trở lên`;
    }
    if (age < 10) {
      return "Bạn phải từ 10 tuổi trở lên";
    }
    return "";
  };

  const validateForm = () => {
    const errors: Partial<Record<keyof FormDataType, string>> = {};
    const fields: (keyof FormDataType)[] = [
      "firstName",
      "lastName",
      "dob",
      "educationLevel",
      "gender",
      "password",
      "confirmPassword",
      "email",
      "phoneNumber",
      "province",
      "district",
      "ward",
      "agreeTerms",
    ];

    fields.forEach((field) => {
      if (field === "dob") {
        const dobError = validateDob(formData.dob);
        if (dobError) {
          errors[field] = dobError;
          toast.error(dobError);
        }
      } else if (field === "agreeTerms") {
        if (!formData.agreeTerms) {
          const errorMsg = "Bạn phải chấp nhận điều khoản sử dụng";
          errors[field] = errorMsg;
          toast.error(errorMsg);
        }
      } else if (!formData[field]) {
        const errorMsg = "Trường này là bắt buộc";
        errors[field] = errorMsg;
        toast.error(errorMsg);
      } else {
        switch (field) {
          case "firstName":
          case "lastName":
            if (!/^[\p{L}\s]+$/u.test(formData[field])) {
              const errorMsg = "Chỉ được chứa ký tự chữ cái và khoảng trắng";
              errors[field] = errorMsg;
              toast.error(errorMsg);
            }
            break;
          case "password":
            if (
              formData.password.length < 8 ||
              !/[A-Z]/.test(formData.password) ||
              !/[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>/?]/.test(formData.password) ||
              /\s/.test(formData.password)
            ) {
              const errorMsg =
                "Mật khẩu phải có ít nhất 8 ký tự, 1 chữ in hoa, 1 ký tự đặc biệt, không chứa khoảng trắng";
              errors[field] = errorMsg;
              toast.error(errorMsg);
            }
            break;
          case "confirmPassword":
            if (formData.password !== formData.confirmPassword) {
              const errorMsg = "Mật khẩu không khớp";
              errors[field] = errorMsg;
              toast.error(errorMsg);
            } else if (
              formData.confirmPassword.length < 8 ||
              !/[A-Z]/.test(formData.confirmPassword) ||
              !/[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>/?]/.test(
                formData.confirmPassword
              ) ||
              /\s/.test(formData.confirmPassword)
            ) {
              const errorMsg =
                "Mật khẩu phải có ít nhất 8 ký tự, 1 chữ in hoa, 1 ký tự đặc biệt, không chứa khoảng trắng";
              errors[field] = errorMsg;
              toast.error(errorMsg);
            }
            break;
          case "phoneNumber":
            if (!/^\d{10,11}$/.test(formData.phoneNumber)) {
              const errorMsg = "Số điện thoại phải là 10 hoặc 11 số";
              errors[field] = errorMsg;
              toast.error(errorMsg);
            }
            break;
          default:
            break;
        }
      }
    });

    setFormErrors(errors);
    return Object.keys(errors).length === 0;
  };

  const submitForm = async (formData: FormDataType) => {
    const submitData = {
      email: formData.email,
      firstName: formData.firstName,
      lastName: formData.lastName,
      password: formData.password,
      phone: formData.phoneNumber,
      address: `${formData.ward}, ${formData.district}, ${formData.province}`,
      gender: formData.gender,
      dob: formData.dob,
      education: formData.educationLevel,
    };

    try {
      setIsLoading(true);
      await axios.post(
        `${import.meta.env.VITE_BACKEND_API}/auth/register`,
        submitData,
        {
          withCredentials: true,
          headers: {
            "x-one-time-uuid": crypto.randomUUID(),
            "x-event-time": new Date().toISOString(),
          },
        }
      );
      toast.success(
        "Bạn đã đăng ký thành công! Bạn sẽ được điều hướng để xác thực tài khoản"
      );
      setTimeout(() => {
        navigate("/login");
      }, 2000);
    } catch (error: any) {
      toast.error("Lỗi khi thực hiện đăng ký tài khoản");
    } finally {
      setIsLoading(false);
    }
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (validateForm()) {
      submitForm(formData);
    } else {
      setTimeout(() => {
        const errorElem = document.querySelector(".is-invalid") as HTMLElement;
        if (errorElem) errorElem.focus();
      }, 0);
    }
  };

  useEffect(() => {
    console.log("Form data:", formData);
  }, [formData]);

  return (
    <div className="register-container">
      <LoadingLink to="/" className="logo-container">
        <img src={logo} alt="FutureMe Logo" style={{height: "60px"}} />
      </LoadingLink>

      <h4>Đăng ký tài khoản</h4>
      <Form onSubmit={handleSubmit}>
        <Row>
          <Col md={4}>
            <Form.Group controlId="formFirstName">
              <Form.Label>Họ</Form.Label>
              <Form.Control
                type="text"
                placeholder="Nhập họ"
                name="firstName"
                value={formData.firstName}
                onChange={handleChange}
                isInvalid={!!formErrors.firstName}
                required
              />
              <Form.Control.Feedback type="invalid">
                {formErrors.firstName}
              </Form.Control.Feedback>
            </Form.Group>
          </Col>
          <Col md={4}>
            <Form.Group controlId="formLastName">
              <Form.Label>Tên</Form.Label>
              <Form.Control
                type="text"
                placeholder="Nhập tên"
                name="lastName"
                value={formData.lastName}
                onChange={handleChange}
                isInvalid={!!formErrors.lastName}
                required
              />
              <Form.Control.Feedback type="invalid">
                {formErrors.lastName}
              </Form.Control.Feedback>
            </Form.Group>
          </Col>
          <Col md={4} />
        </Row>

        {/* Row 2: Username, Password & Tooltip, Confirm Password */}
        <Row className="mt-3">
          <Col md={4}>
            <Form.Group controlId="formPassword">
              <Form.Label>
                Mật khẩu{" "}
                <OverlayTrigger
                  placement="right"
                  overlay={
                    <Tooltip id="tooltip-password">
                      Mật khẩu phải có ít nhất 8 ký tự, bao gồm 1 chữ in hoa, 1
                      ký tự đặc biệt, và không chứa khoảng trắng.
                    </Tooltip>
                  }
                >
                  <span className="password-hint-icon">?</span>
                </OverlayTrigger>
              </Form.Label>
              <Form.Control
                type="password"
                placeholder="Nhập mật khẩu"
                name="password"
                value={formData.password}
                onChange={handleChange}
                isInvalid={!!formErrors.password}
                required
              />
              <Form.Control.Feedback type="invalid">
                {formErrors.password}
              </Form.Control.Feedback>
            </Form.Group>
          </Col>
          <Col md={4}>
            <Form.Group controlId="formConfirmPassword">
              <Form.Label>Xác nhận mật khẩu</Form.Label>
              <Form.Control
                type="password"
                placeholder="Nhập lại mật khẩu"
                name="confirmPassword"
                value={formData.confirmPassword}
                onChange={handleChange}
                isInvalid={!!formErrors.confirmPassword}
                required
              />
              <Form.Control.Feedback type="invalid">
                {formErrors.confirmPassword}
              </Form.Control.Feedback>
            </Form.Group>
          </Col>
        </Row>

        {/* Row 3: Email, Phone Number */}
        <Row className="mt-3">
          <Col md={4}>
            <Form.Group controlId="formEmail">
              <Form.Label>Email</Form.Label>
              <Form.Control
                type="email"
                placeholder="Nhập email"
                name="email"
                value={formData.email}
                onChange={handleChange}
                isInvalid={!!formErrors.email}
                required
              />
              <Form.Control.Feedback type="invalid">
                {formErrors.email}
              </Form.Control.Feedback>
            </Form.Group>
          </Col>
          <Col md={4}>
            <Form.Group controlId="formPhoneNumber">
              <Form.Label>Số điện thoại</Form.Label>
              <Form.Control
                type="text"
                placeholder="Nhập số điện thoại"
                name="phoneNumber"
                value={formData.phoneNumber}
                onChange={handleChange}
                isInvalid={!!formErrors.phoneNumber}
                required
              />
              <Form.Control.Feedback type="invalid">
                {formErrors.phoneNumber}
              </Form.Control.Feedback>
            </Form.Group>
          </Col>
        </Row>

        {/* Row 4: Date of Birth, Education Level */}
        <Row className="mt-3">
          <Col md={4}>
            <Form.Group controlId="formDob">
              <Form.Label>Ngày sinh</Form.Label>
              <Form.Control
                type="date"
                name="dob"
                value={formData.dob}
                onChange={handleChange}
                isInvalid={!!formErrors.dob}
                max={`${new Date().getFullYear() - 10}-12-31`}
                min="1950-01-01"
                required
              />
              <Form.Control.Feedback type="invalid">
                {formErrors.dob}
              </Form.Control.Feedback>
            </Form.Group>
          </Col>
          <Col md={4}>
            <Form.Group controlId="formEducationLevel">
              <Form.Label>Cấp độ giáo dục</Form.Label>
              <Form.Select
                name="educationLevel"
                value={formData.educationLevel}
                onChange={handleChange}
                isInvalid={!!formErrors.educationLevel}
                required
              >
                <option value="">Chọn cấp độ</option>
                <option value="Secondary School">THCS</option>
                <option value="High School">THPT</option>
                <option value="College">Đại học</option>
              </Form.Select>
              <Form.Control.Feedback type="invalid">
                {formErrors.educationLevel}
              </Form.Control.Feedback>
            </Form.Group>
          </Col>
          <Col md={4}>
            <Form.Group controlId="formGender">
              <Form.Label>Giới tính</Form.Label>
              <Form.Select
                name="gender"
                value={formData.gender}
                onChange={handleChange}
                isInvalid={!!formErrors.gender}
                required
              >
                <option value="">Chọn giới tính</option>
                <option value="male">Nam</option>
                <option value="female">Nữ</option>
              </Form.Select>
              <Form.Control.Feedback type="invalid">
                {formErrors.gender}
              </Form.Control.Feedback>
            </Form.Group>
          </Col>
        </Row>

        {/* Row 5: Province, District, Ward */}
        <Row className="mt-3">
          <Col md={4}>
            <Form.Group controlId="formProvince">
              <Form.Label>Tỉnh/Thành phố</Form.Label>
              <Form.Select
                name="province"
                value={formData.province}
                onChange={handleChange}
                isInvalid={!!formErrors.province}
                required
              >
                <option value="">Chọn tỉnh/thành phố</option>
                {provinces.map((province) => (
                  <option key={province.id} value={province.full_name}>
                    {province.full_name}
                  </option>
                ))}
              </Form.Select>
              <Form.Control.Feedback type="invalid">
                {formErrors.province}
              </Form.Control.Feedback>
            </Form.Group>
          </Col>
          <Col md={4}>
            <Form.Group controlId="formDistrict">
              <Form.Label>Quận/Huyện</Form.Label>
              <Form.Select
                name="district"
                value={formData.district}
                onChange={handleChange}
                isInvalid={!!formErrors.district}
                required
              >
                <option value="">Chọn quận/huyện</option>
                {districts.map((district) => (
                  <option key={district.id} value={district.full_name}>
                    {district.full_name}
                  </option>
                ))}
              </Form.Select>
              <Form.Control.Feedback type="invalid">
                {formErrors.district}
              </Form.Control.Feedback>
            </Form.Group>
          </Col>
          <Col md={4}>
            <Form.Group controlId="formWard">
              <Form.Label>Phường/Xã</Form.Label>
              <Form.Select
                name="ward"
                value={formData.ward}
                onChange={handleChange}
                isInvalid={!!formErrors.ward}
                required
              >
                <option value="">Chọn phường/xã</option>
                {wards.map((ward) => (
                  <option key={ward.id} value={ward.full_name}>
                    {ward.full_name}
                  </option>
                ))}
              </Form.Select>
              <Form.Control.Feedback type="invalid">
                {formErrors.ward}
              </Form.Control.Feedback>
            </Form.Group>
          </Col>
        </Row>

        {/* Row 6: Agree Terms (full width) */}
        <Row className="mt-3">
          <Col md={12}>
            <Form.Group controlId="formTerms">
              <Form.Check
                type="checkbox"
                label="Tôi đồng ý với điều khoản sử dụng và chính sách bảo mật"
                name="agreeTerms"
                checked={formData.agreeTerms}
                onChange={handleChange}
                isInvalid={!!formErrors.agreeTerms}
                required
              />
              <Form.Control.Feedback type="invalid">
                {formErrors.agreeTerms}
              </Form.Control.Feedback>
            </Form.Group>
          </Col>
        </Row>

        <Row className="mt-3">
          <Col md={12}>
            <div className="form-footer text-center">
              <LoadingLink to="/login" className="mx-2">
                Đăng nhập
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
          </Col>
        </Row>

        {/* Row 7: Submit Button */}
        <Row className="mt-4 button-container">
          <Col md={12} className="d-flex justify-content-end">
            <Button variant="primary" type="submit" disabled={isLoading}>
              {isLoading ? <Spinner animation="border" size="sm" /> : "Đăng ký"}
            </Button>
          </Col>
        </Row>
      </Form>
    </div>
  );
};

export default RegisterForm;
