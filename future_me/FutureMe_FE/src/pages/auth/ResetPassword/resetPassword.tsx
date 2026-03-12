import React, { useState } from 'react';
import { Form, Button, Row, Col, Spinner, Alert } from 'react-bootstrap';
import { FaCheckCircle, FaExclamationTriangle } from 'react-icons/fa';
import logo from '../../../assets/images/header_logo.png';
import './ResetPassword.scss';

const ResetPasswordPage = () => {
    const [formData, setFormData] = useState({
        email: '',
        oldPassword: '',
        newPassword: '',
        confirmNewPassword: '',
    });
    const [alert, setAlert] = useState({ show: false, variant: '', message: '' });
    const [isSubmitting, setIsSubmitting] = useState(false);

    const handleReset = async (e: React.FormEvent<HTMLFormElement>) => {

        e.preventDefault();

        // Validate all fields are provided
        if (
            !formData.email.trim() ||
            !formData.oldPassword.trim() ||
            !formData.newPassword.trim() ||
            !formData.confirmNewPassword.trim()
        ) {
            setAlert({
                show: true,
                variant: 'danger',
                message: 'All fields are required!',
            });
            return;
        }

        // Validate new password matches confirm password
        if (formData.newPassword !== formData.confirmNewPassword) {
            setAlert({
                show: true,
                variant: 'danger',
                message: 'New password and confirmation do not match!',
            });
            return;
        }

        setIsSubmitting(true);
        setAlert({ show: false, variant: '', message: '' });

        try {
            // Simulate API call delay
            await new Promise((resolve) => setTimeout(resolve, 1500));

            // On successful password reset, show success alert.
            setAlert({
                show: true,
                variant: 'success',
                message: 'Password reset successful!',
            });
            // Add redirection logic if needed.
        } catch (error) {
            setAlert({
                show: true,
                variant: 'danger',
                message: 'An error occurred during password reset.',
            });
        } finally {
            setIsSubmitting(false);
        }
    };

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {

        const { name, value } = e.target;
        setFormData((prev) => ({ ...prev, [name]: value }));
    };

    const renderAlertIcon = () => {
        if (alert.variant === 'success') {
            return <FaCheckCircle className="alert-icon" />;
        } else if (alert.variant === 'danger') {
            return <FaExclamationTriangle className="alert-icon" />;
        }
        return null;
    };

    return (
        <div className="reset-container">
            <div className="logo-container">
                <img src={logo} alt="FutureMe Logo" className="logo" />
            </div>

            <Row className="reset-form">
                <Col md={6} className="d-flex flex-column align-items-start">
                    <h4>Đặt lại mật khẩu</h4>
                </Col>

                <Col md={6}>
                    <Form onSubmit={handleReset}>
                        <Form.Group controlId="formEmail">
                            <Form.Label>Email</Form.Label>
                            <Form.Control
                                type="email"
                                placeholder="Nhập email"
                                name="email"
                                value={formData.email}
                                onChange={handleChange}
                                required
                            />
                        </Form.Group>

                        <Form.Group controlId="formOldPassword" className="mt-3">
                            <Form.Label>Mật khẩu cũ</Form.Label>
                            <Form.Control
                                type="password"
                                placeholder="Nhập mật khẩu cũ"
                                name="oldPassword"
                                value={formData.oldPassword}
                                onChange={handleChange}
                                required
                            />
                        </Form.Group>

                        <Form.Group controlId="formNewPassword" className="mt-3">
                            <Form.Label>Mật khẩu mới</Form.Label>
                            <Form.Control
                                type="password"
                                placeholder="Nhập mật khẩu mới"
                                name="newPassword"
                                value={formData.newPassword}
                                onChange={handleChange}
                                required
                            />
                        </Form.Group>

                        <Form.Group controlId="formConfirmNewPassword" className="mt-3">
                            <Form.Label>Xác nhận mật khẩu mới</Form.Label>
                            <Form.Control
                                type="password"
                                placeholder="Xác nhận mật khẩu mới"
                                name="confirmNewPassword"
                                value={formData.confirmNewPassword}
                                onChange={handleChange}
                                required
                            />
                        </Form.Group>

                        {alert.show && (
                            <Alert variant={alert.variant} className="w-100 my-3">
                                {renderAlertIcon()}
                                {alert.message}
                            </Alert>
                        )}

                        <div className="form-navigation">
                            <Button variant="primary" type="submit" className="w-100" disabled={isSubmitting}>
                                {isSubmitting ? <Spinner animation="border" size="sm" /> : 'Đặt lại mật khẩu'}
                            </Button>
                        </div>
                    </Form>
                </Col>
            </Row>
        </div>
    );
};

export default ResetPasswordPage;