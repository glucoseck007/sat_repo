import React from "react";
import {
    Col,
    Container,
    Row,
    Tab,
    Nav,
    Figure,
    Card,
    ProgressBar,
    Button,
    Form,
} from "react-bootstrap";
import { CircularProgressbar, buildStyles } from "react-circular-progressbar";
import "react-circular-progressbar/dist/styles.css";
import "./UserProfilePage.scss";
import { FaClipboardList, FaEdit, FaUser } from "react-icons/fa";

const UserProfilePage: React.FC = () => {
    const mockAPI = {
        username: "JohnDoe",
        firstName: "John",
        lastName: "Doe",
        gender: 1,
        avatar: "https://xsgames.co/randomusers/avatar.php?g=male",
        dob: "01/01/1990",
        phoneNumber: "1234567890",
        testProgress: 50, // 50% for the progress bar
        lessonsCompleted: 6,
        lessonsTotal: 28,
        testsCompleted: 3,
        testsTotal: 10,
        testPerformance: [
            // A 12x7 grid (12 months, 7 days/week)
            [0, 1, 0, 0, 1, 0, 0],
            [0, 1, 0, 1, 1, 0, 0],
            [0, 0, 1, 1, 0, 0, 0],
            [1, 0, 0, 1, 0, 1, 1],
            [1, 1, 0, 0, 0, 1, 0],
            [0, 0, 1, 1, 1, 0, 0],
            [1, 0, 1, 1, 0, 1, 1],
            [0, 1, 0, 1, 1, 0, 0],
            [1, 0, 0, 1, 1, 0, 0],
            [1, 1, 0, 0, 0, 1, 0],
            [0, 1, 1, 0, 1, 0, 0],
            [1, 0, 1, 0, 1, 1, 1],
        ],
        calendarStatus: "Not implemented", // Placeholder
        statisticsStatus: "Not implemented", // Placeholder
    };

    const genderDisplay = mockAPI.gender === 1 ? "Male" : "Female";

    const generatePerformanceGrid = (data: number[][]) => {
        return data.map((week, weekIndex) => (
            <Row key={weekIndex}>
                {week.map((day, dayIndex) => (
                    <Col
                        key={dayIndex}
                        xs={1}
                        className={`performance-cell ${day ? "active" : "inactive"}`}
                    />
                ))}
            </Row>
        ));
    };

    return (
        <Container fluid className="user-profile-page">
            <h1 className="text-center my-4">User Profile</h1>
            <Tab.Container defaultActiveKey="details">
                <Row className="profile-wrapper">
                    {/* Left Column: Navigation & Profile Avatar */}
                    <Col
                        md={3}
                        className="profile-nav d-flex flex-column align-items-center"
                    >
                        <Figure className="mb-4 text-center profile-avatar">
                            <Figure.Image
                                width={171}
                                height={180}
                                alt={`${mockAPI.username}'s avatar`}
                                src={mockAPI.avatar}
                                roundedCircle
                            />
                            <Figure.Caption className="profile-username">
                                @{mockAPI.username}
                            </Figure.Caption>
                        </Figure>
                        <Nav variant="pills" className="flex-column w-100">
                            <Nav.Item>
                                <Nav.Link eventKey="details">
                                    <FaUser className="me-2" />
                                    User Details
                                </Nav.Link>
                            </Nav.Item>
                            <Nav.Item>
                                <Nav.Link eventKey="records">
                                    <FaClipboardList className="me-2" />
                                    Test Records
                                </Nav.Link>
                            </Nav.Item>
                            <Nav.Item>
                                <Nav.Link eventKey="update">
                                    <FaEdit className="me-2" />
                                    Update Profile
                                </Nav.Link>
                            </Nav.Item>
                        </Nav>
                    </Col>

                    {/* Right Column: Tab Content */}
                    <Col md={9} className="profile-details">
                        <Tab.Content>
                            {/* User Details Tab */}
                            <Tab.Pane eventKey="details">
                                <Card className="profile-card mb-4">
                                    <Card.Header as="h5">Profile Information</Card.Header>
                                    <Card.Body>
                                        <Card.Text>
                                            <strong>Username:</strong> {mockAPI.username}
                                        </Card.Text>
                                        <Card.Text>
                                            <strong>First Name:</strong> {mockAPI.firstName}
                                        </Card.Text>
                                        <Card.Text>
                                            <strong>Last Name:</strong> {mockAPI.lastName}
                                        </Card.Text>
                                        <Card.Text>
                                            <strong>Gender:</strong> {genderDisplay}
                                        </Card.Text>
                                        <Card.Text>
                                            <strong>Date of Birth:</strong> {mockAPI.dob}
                                        </Card.Text>
                                        <Card.Text>
                                            <strong>Phone Number:</strong> {mockAPI.phoneNumber}
                                        </Card.Text>
                                    </Card.Body>
                                </Card>
                            </Tab.Pane>

                            {/* Test Records Tab */}
                            <Tab.Pane eventKey="records">
                                <Row>
                                    {/* Writing Test Progress */}
                                    <Col md={12} className="mb-4">
                                        <Card>
                                            <Card.Body>
                                                <Card.Title>Writing Test 1</Card.Title>
                                                <ProgressBar
                                                    now={mockAPI.testProgress}
                                                    label={`${mockAPI.testProgress}%`}
                                                />
                                                <Button variant="primary" className="mt-3">
                                                    Resume
                                                </Button>
                                            </Card.Body>
                                        </Card>
                                    </Col>

                                    {/* Status Cards */}
                                    <Col md={6} className="mb-4">
                                        <Card className="status-card yellow">
                                            <Card.Body>
                                                <div className="status-circle">
                                                    <CircularProgressbar
                                                        value={(mockAPI.lessonsCompleted / mockAPI.lessonsTotal) * 100}
                                                        text={`${mockAPI.lessonsCompleted}`}
                                                        styles={buildStyles({
                                                            textColor: "#fff",
                                                            pathColor: "#f39c12",
                                                            trailColor: "#f7f7f7",
                                                        })}
                                                    />
                                                </div>
                                                <Card.Title>Lessons</Card.Title>
                                                <Card.Text>
                                                    {mockAPI.lessonsCompleted} of {mockAPI.lessonsTotal} completed
                                                </Card.Text>
                                            </Card.Body>
                                        </Card>
                                    </Col>

                                    <Col md={6} className="mb-4">
                                        <Card className="status-card red">
                                            <Card.Body>
                                                <div className="status-circle">
                                                    <CircularProgressbar
                                                        value={(mockAPI.testsCompleted / mockAPI.testsTotal) * 100}
                                                        text={`${mockAPI.testsCompleted}`}
                                                        styles={buildStyles({
                                                            textColor: "#fff",
                                                            pathColor: "#e74c3c",
                                                            trailColor: "#f7f7f7",
                                                        })}
                                                    />
                                                </div>
                                                <Card.Title>Tests</Card.Title>
                                                <Card.Text>
                                                    {mockAPI.testsCompleted} of {mockAPI.testsTotal} completed
                                                </Card.Text>
                                            </Card.Body>
                                        </Card>
                                    </Col>

                                    <Col md={12}>
                                        <Card className="performance-calendar">
                                            <Card.Header as="h5">Test Performance Calendar</Card.Header>
                                            <Card.Body>
                                                <div className="performance-grid">
                                                    {generatePerformanceGrid(mockAPI.testPerformance)}
                                                </div>
                                            </Card.Body>
                                        </Card>
                                    </Col>
                                </Row>
                            </Tab.Pane>

                            {/* Update Profile Tab */}
                            <Tab.Pane eventKey="update">
                                <Card className="profile-card">
                                    <Card.Header as="h5">Update Profile</Card.Header>
                                    <Card.Body>
                                        <Form>
                                            <Form.Group className="mb-3" controlId="formUsername">
                                                <Form.Label>Username</Form.Label>
                                                <Form.Control type="text" defaultValue={mockAPI.username} />
                                            </Form.Group>
                                            <Form.Group className="mb-3" controlId="formFirstName">
                                                <Form.Label>First Name</Form.Label>
                                                <Form.Control type="text" defaultValue={mockAPI.firstName} />
                                            </Form.Group>
                                            <Form.Group className="mb-3" controlId="formLastName">
                                                <Form.Label>Last Name</Form.Label>
                                                <Form.Control type="text" defaultValue={mockAPI.lastName} />
                                            </Form.Group>
                                            <Form.Group className="mb-3" controlId="formDob">
                                                <Form.Label>Date of Birth</Form.Label>
                                                <Form.Control type="text" defaultValue={mockAPI.dob} />
                                            </Form.Group>
                                            <Form.Group className="mb-3" controlId="formPhone">
                                                <Form.Label>Phone Number</Form.Label>
                                                <Form.Control type="text" defaultValue={mockAPI.phoneNumber} />
                                            </Form.Group>
                                            <Button variant="primary" type="submit" className="update-btn">
                                                Update Profile
                                            </Button>
                                        </Form>
                                    </Card.Body>
                                </Card>
                            </Tab.Pane>
                        </Tab.Content>
                    </Col>
                </Row>
            </Tab.Container>
        </Container>
    );
};

export default UserProfilePage;