import {
  Button,
  Col,
  Container,
  Row,
  Image
} from "react-bootstrap";
import { ChevronRight } from "lucide-react";
import TestOverviewCard, {
  OverviewElement,
} from "../../../../components/common/card/testOverviewCard";
import { useParams } from "react-router-dom";
import axios from "axios";
import { useEffect, useState } from "react";

const loadingGif = "https://testooslab105.oss-cn-hongkong.aliyuncs.com/assets/loading.gif";

const TestResultScreen: React.FC = () => {
  const { id } = useParams();
  const [examData, setExamData] = useState<any>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchResult = async () => {
    try {
      setLoading(true);
      const response = await axios.get(
        `${import.meta.env.VITE_BACKEND_API}/ex/sat/${id}/report`,
        {
          withCredentials: true,
          headers: {
            "x-event-time": "2025-02-27T12:00:00Z",
            "x-one-time-uuid": "550e8400-e29b-41d4-a716-446655440000",
          },
        }
      );
      setExamData(response.data.data);
    } catch (err) {
      setError("Failed to fetch exam results");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (id) fetchResult();
  }, [id]);

  if (loading) {
    return (
      <Container className="d-flex justify-content-center align-items-center" style={{ height: "300px" }}>
        <Image src={loadingGif} alt="Loading..." fluid />
      </Container>
    );
  }

  if (error) {
    return <Container className="text-danger my-4">{error}</Container>;
  }

  if (!examData) {
    return <Container className="my-4">No data available</Container>;
  }

  // Transform the modules data to match OverviewElement interface
  const transformedModules: OverviewElement[] = examData.modules.map((module: any) => ({
    testModule: module.moduleName,
    correctAnswers: module.finalScore, // adjust if needed
    totalScore: 800,                    // adjust per module if needed
    score: [
      {
        moduleName: module.moduleName,
        totalQuestions: module.moduleName === "Math" ? 58 : 66,
        correctAnswer: module.finalScore,
      },
    ],
  }));

  return (
    <Container className="my-4">
      <Row>
        <Col md={2} className="d-flex my-2 flex-column gap-2 w-40">
          <Button
            variant="outline-primary"
            className="d-flex justify-content-between align-items-center py-2 px-4 rounded-pill"
          >
            <span>Test results</span>
            <ChevronRight size={20} />
          </Button>
        </Col>
        <Col md={8}>
          <div className="py-3">
            <h3 className="text-primary">{examData.examTitle || "SAT Exam"}</h3>
            <span className="text-secondary">
              {new Date(examData.startTime).toLocaleDateString()}
            </span>
          </div>
          <div
            className="d-flex justify-content-between border rounded-pill px-4 py-2"
            style={{ borderRadius: "50px" }}
          >
            <h3 className="me-3">Final Score</h3>
            <h3>{examData.finalScore}/1600</h3>
          </div>
        </Col>
      </Row>

      <Row className="my-4 gap-5">
        {transformedModules.map((module, index) => (
          <Col key={index}>
            <TestOverviewCard {...module} />
          </Col>
        ))}
      </Row>
    </Container>
  );
};

export default TestResultScreen;
