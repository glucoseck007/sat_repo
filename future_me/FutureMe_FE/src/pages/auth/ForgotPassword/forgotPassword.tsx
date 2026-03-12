import React, { useState } from 'react';
import { Form, Button, Row, Col, Spinner, Alert } from 'react-bootstrap';
import { FaCheckCircle, FaExclamationTriangle } from 'react-icons/fa';
import logo from '../../../assets/images/header_logo.png';
import './ForgotPassword.scss';

const ForgotPasswordPage = () => {
    const [formData, setFormData] = useState({
        email: '',
        newPassword: '',
        confirmNewPassword: '',
    });
    const [isEmailVerified, setIsEmailVerified] = useState(false);
    const [alert, setAlert] = useState({ show: false, variant: '', message: '' });
    const [isSubmitting, setIsSubmitting] = useState(false);

    // Simulate checking if email exists
    const handleCheckEmail = async () => {
        if (!formData.email.trim()) {
            setAlert({
                show: true,
                variant: 'danger',
                message: 'Email is required for checking.',
            });
            return;
        }
        setIsSubmitting(true);
        setAlert({ show: false, variant: '', message: '' });
        try {
            // Simulate API call delay
            await new Promise((resolve) => setTimeout(resolve, 1500));

            // For demonstration, assume only "user@example.com" exists
            if (formData.email.trim().toLowerCase() === 'user@example.com') {
                setAlert({
                    show: true,
                    variant: 'success',
                    message: 'Email found. You can now reset your password.',
                });
                setIsEmailVerified(true);
            } else {
                setAlert({
                    show: true,
                    variant: 'danger',
                    message: 'Email not found. Please check your email address.',
                });
                setIsEmailVerified(false);
            }
        } catch (error) {
            setAlert({
                show: true,
                variant: 'danger',
                message: 'Error checking email.',
            });
        } finally {
            setIsSubmitting(false);
        }
    };

    // Handle final reset password submission
    const handleResetPassword = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();

        if (!isEmailVerified) {
            setAlert({
                show: true,
                variant: 'danger',
                message: 'Please verify your email first.',
            });
            return;
        }
        if (!formData.newPassword.trim() || !formData.confirmNewPassword.trim()) {
            setAlert({
                show: true,
                variant: 'danger',
                message: 'New password fields are required.',
            });
            return;
        }
        if (formData.newPassword !== formData.confirmNewPassword) {
            setAlert({
                show: true,
                variant: 'danger',
                message: 'New password and confirmation do not match.',
            });
            return;
        }

        setIsSubmitting(true);
        setAlert({ show: false, variant: '', message: '' });
        try {
            // Simulate API call delay
            await new Promise((resolve) => setTimeout(resolve, 1500));
            // On success, show success alert
            setAlert({
                show: true,
                variant: 'success',
                message: 'Password reset successful!',
            });
        } catch (error) {
            setAlert({
                show: true,
                variant: 'danger',
                message: 'Error resetting password.',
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
        <div className="forgot-container">
            
            <div className="logo-container">
                <img src={logo} alt="FutureMe Logo" className="logo" />
            </div>

            <Row className="forgot-form">
                <Col md={6} className="d-flex flex-column align-items-start">
                    <h4>Quên mật khẩu</h4>
                </Col>

                <Col md={6}>
                    <Form onSubmit={handleResetPassword}>
                        <Form.Group controlId="formEmail">
                            <Form.Label>Email</Form.Label>
                            <Form.Control
                                type="email"
                                placeholder="Nhập email"
                                name="email"
                                value={formData.email}
                                onChange={handleChange}
                                required
                                disabled={isEmailVerified} // Disable editing once verified
                            />
                        </Form.Group>

                        {/* Button to check if email exists */}
                        {!isEmailVerified && (
                            <div className="form-navigation my-3">
                                <Button
                                    variant="secondary"
                                    type="button"
                                    onClick={handleCheckEmail}
                                    disabled={isSubmitting}
                                >
                                    {isSubmitting ? <Spinner animation="border" size="sm" /> : 'Kiểm tra Email'}
                                </Button>
                            </div>
                        )}

                        {/* Show new password fields only when email is verified */}
                        {isEmailVerified && (
                            <>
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
                            </>
                        )}

                        {alert.show && (
                            <Alert variant={alert.variant} className="w-100 my-3">
                                {renderAlertIcon()}
                                {alert.message}
                            </Alert>
                        )}

                        {isEmailVerified && (
                            <div className="form-navigation">
                                <Button variant="primary" type="submit" className="w-100" disabled={isSubmitting}>
                                    {isSubmitting ? <Spinner animation="border" size="sm" /> : 'Đặt lại mật khẩu'}
                                </Button>
                            </div>
                        )}
                    </Form>
                </Col>
            </Row>
        </div>
    );
};

export default ForgotPasswordPage;
