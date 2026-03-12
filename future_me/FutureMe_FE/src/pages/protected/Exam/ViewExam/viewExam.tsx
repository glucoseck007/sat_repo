import { Card, Col, Row } from "react-bootstrap";
import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import axios from "axios";
import './viewExam.scss';

type QuestionType = 'text' | 'multipleChoice';

interface Question {
    id: string;
    type: QuestionType;
    content: string;
    required: boolean;
    options?: string[];
    images?: string[];
};

const ViewForm = () => {
    const { id } = useParams<{ id: string }>();
    const [formTitle, setFormTitle] = useState<string>('');
    const [formDescription, setFormDescription] = useState<string>('');
    const [questions, setQuestions] = useState<Question[]>([]);

    // Sample mock API data for display purposes
    const mockAPI = {
        title: 'My Sample Form',
        description: 'This is a sample description for the form.',
        questions: [
            {
                id: 'q1',
                type: 'text' as QuestionType,
                content: 'What is your name?',
                required: true,
                images: []
            },
            {
                id: 'q2',
                type: 'multipleChoice' as QuestionType,
                content: 'Select your favorite fruits:',
                required: false,
                options: ['Apple', 'Banana', 'Orange'],
                images: []
            }
        ]
    };

    const fetchExam = async () => {
        try {
            const response = await axios.get(`${import.meta.env.VITE_API_URL}/exam/${id}`);
            const { title, description, questions } = response.data;

            // Use mock data if any field is missing or questions array is empty
            if (!title || !description || !questions || questions.length === 0) {
                setFormTitle(mockAPI.title);
                setFormDescription(mockAPI.description);
                setQuestions(mockAPI.questions);
            } else {
                setFormTitle(title);
                setFormDescription(description);
                setQuestions(questions);
            }
        } catch (error) {
            console.error(error);
            setFormTitle(mockAPI.title);
            setFormDescription(mockAPI.description);
            setQuestions(mockAPI.questions);
        }
    };

    useEffect(() => {
        fetchExam();
    }, []);

    const QuestionItem: React.FC<{ question: Question; index: number }> = ({ question, index }) => {
        return (
            <div className="question-wrapper my-3">
                <Card className="question-card">
                    <Card.Body>
                        <h5 className="mb-2">Question {index + 1}</h5>
                        <p>{question.content}</p>
                        {question.images && question.images.length > 0 && (
                            <Row className="mt-3">
                                {question.images.map((img, idx) => (
                                    <Col key={idx} xs={6} md={4}>
                                        <img
                                            src={img}
                                            alt={`Question ${index + 1} image ${idx + 1}`}
                                            style={{ width: '100%', marginBottom: '5px' }}
                                        />
                                    </Col>
                                ))}
                            </Row>
                        )}
                        {question.type === 'multipleChoice' && question.options && (
                            <ul>
                                {question.options.map((option, idx) => (
                                    <li key={idx}>{option}</li>
                                ))}
                            </ul>
                        )}
                        <p>
                            <strong>Answer Type:</strong> {question.type === 'text' ? 'Short answer' : 'Multiple choice'}
                        </p>
                    </Card.Body>
                </Card>
            </div>
        );
    };

    return (
        <div className="form-builder my-4">
            <Card className="form-header">
                <Card.Body>
                    <h3>{formTitle}</h3>
                    <p>{formDescription}</p>
                </Card.Body>
            </Card>
            {questions.map((question, index) => (
                <QuestionItem key={question.id} question={question} index={index} />
            ))}
        </div>
    );
};

export default ViewForm;
