import React from "react";
import { Container, Row, Col, Button } from "react-bootstrap";
import { useNavigate } from "react-router-dom";
import "./notFound.scss";

const NotFound: React.FC = () => {
    const navigate = useNavigate();

    return (
        <div className="not-found-page">
            <Container>
                <Row className="justify-content-center align-items-center min-vh-100">
                    <Col md={8} lg={6} className="not-found-content">
                        <div className="error-code">
                            <h1>4<span>0</span>4</h1>
                        </div>
                        <h2>Page Not Found</h2>
                        <p className="description">
                            It seems you've wandered off the path. Don't worry, let's get you back home!
                        </p>
                        <Button 
                            variant="primary" 
                            className="home-button"
                            onClick={() => navigate("/")}
                        >
                            Return Home
                        </Button>
                    </Col>
                </Row>
            </Container>
        </div>
    );
};

export default NotFound;