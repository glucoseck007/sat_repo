import { useState } from "react";
import { useNavigate } from "react-router-dom";
import {
  Container,
  Row,
  Col,
  Card,
  Button,
  Badge,
  Modal,
  Form,
  Alert,
} from "react-bootstrap";
import { useDispatch, useSelector } from "react-redux";
import { AppDispatch, RootState } from "../../../../redux/store";
import { AlertTriangle } from "lucide-react";

const TestList: React.FC = () => {
  // @ts-ignore
  const dispatch = useDispatch<AppDispatch>();
  // @ts-ignore
  const auth = useSelector((state: RootState) => state.auth);
  // @ts-ignore
  const [tests] = useState(
    Array.from({ length: 10 }, (_, index) => ({
      id: index + 1,
      title: `DSAT Practice Test ${index + 1}`,
      isFree: index === 0,
    }))
  );
  const [showPaymentModal, setPaymentModal] = useState<boolean>(false);
  // @ts-ignore
  const [paymentValid, setPaymentValid] = useState<boolean>(false);
  const navigate = useNavigate();

  const handleNavigate = () => {
    navigate(`/test`);
  };

  return (
    <div className="min-vh-100">
      <Container className="my-4">
        <h2>Practise Test</h2>
        <Row xs={1} md={2} className="g-4">
          {tests.map((test) => (
            <Col key={test.id}>
              <Card>
                <Card.Body>
                  <Card.Title>{test?.title}</Card.Title>
                  <Card.Text>
                    <Badge
                      pill
                      bg={test.isFree ? "success" : "danger"}
                      className="px-3 py-2"
                      style={{ fontSize: "12px" }}
                    >
                      {test.isFree ? "Free" : "Paid"}
                    </Badge>
                  </Card.Text>
                  <div className="d-flex justify-content-end">
                    {test.isFree ? (
                      <Button
                        variant="primary"
                        onClick={() => handleNavigate()}
                      >
                        Start
                      </Button>
                    ) : (
                      <Button
                        variant="secondary"
                        onClick={() => setPaymentModal(true)}
                      >
                        Buy Now
                      </Button>
                    )}
                  </div>
                </Card.Body>
              </Card>
            </Col>
          ))}
        </Row>
        <Modal
          show={showPaymentModal}
          onHide={() => setPaymentModal(false)}
          centered
        >
          <Modal.Header closeButton>
            <Modal.Title>
              {paymentValid ? "Choose Payment Method" : "In development"}
            </Modal.Title>
          </Modal.Header>
          <Modal.Body>
            {paymentValid ? (
              <Form>
                <Form.Group className="mb-3">
                  <Form.Label>Select a Payment Method</Form.Label>
                  <Form.Select>
                    <option>Credit Card</option>
                    <option>PayPal</option>
                    <option>Google Pay</option>
                    <option>Apple Pay</option>
                    <option>Bank Transfer</option>
                  </Form.Select>
                </Form.Group>
                <Form.Group className="mb-3">
                  <Form.Label>Enter Payment Details</Form.Label>
                  <Form.Control
                    type="text"
                    placeholder="Card Number or Account ID"
                  />
                </Form.Group>
              </Form>
            ) : (
              <Alert
                key="danger"
                variant="danger"
                className="d-flex align-items-center"
              >
                <AlertTriangle className="me-2" size={24} />
                <strong>Warning:</strong> Payment service is still under
                development!
              </Alert>
            )}
          </Modal.Body>
          <Modal.Footer>
            <Button variant="secondary" onClick={() => setPaymentModal(false)}>
              Cancel
            </Button>
            {paymentValid && (
              <Button
                variant="primary"
                onClick={() => alert("Payment Processed!")}
              >
                Confirm Payment
              </Button>
            )}
          </Modal.Footer>
        </Modal>
      </Container>
    </div>
  );
};

export default TestList;
