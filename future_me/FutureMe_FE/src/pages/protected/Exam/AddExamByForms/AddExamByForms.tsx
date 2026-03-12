import axios from "axios";
import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { Col, Container, Row } from 'react-bootstrap';

interface FormData {
    title?: string;
    description?: string;
    responses?: any[];
}

const AddExamByForms: React.FC = () => {
    const { id } = useParams();
    const [data, setData] = useState<FormData | null>(null);
    const [loading, setLoading] = useState<boolean>(true);
    const [error, setError] = useState<string | null>(null);

    const formId = id ?? '1gIPWoe5DAUOKBkERIXtmMo5LBD0m5a8rzmCdR5WvihE';

    const fetchData = async () => {

        try {
            setLoading(true);
            const response = await axios.get(
                `https://forms.googleapis.com/v1/forms/${formId}`,
            );

            console.log("Response data:", response.data);
            setData(response.data);
            setError(null);
        } catch (err: any) {
            console.error("Error fetching data:", err);
            setError(err.message || 'An error occurred while fetching data');
            setData(null);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchData();
    }, [formId]);

    if (loading) return (
        <Container>
            <Row className="justify-content-end">
                <Col md={8}>
                    <div className="bg-white rounded-4 p-4 mt-4">
                        <div>Loading data...</div>
                    </div>
                </Col>
            </Row>
        </Container>
    );

    if (error) return (
        <Container>
            <Row className="justify-content-end">
                <Col md={8}>
                    <div className="bg-white rounded-4 p-4 mt-4">
                        <div className="text-danger">Error: {error}</div>
                    </div>
                </Col>
            </Row>
        </Container>
    );

    return (
        <Container>
            <Row className="justify-content-end">
                <Col md={8}>
                    <div className="bg-white rounded-4 p-4 mt-4">
                        <div className="py-3">
                            <h3 className="text-primary">Google Form Data</h3>
                            <span className="text-secondary">Form ID: {formId}</span>
                        </div>
                        <div className="bg-light p-3 rounded-3">
                            <pre style={{ margin: 0, whiteSpace: 'pre-wrap', wordBreak: 'break-word' }}>
                                {JSON.stringify(data, null, 2)}
                            </pre>
                        </div>
                    </div>
                </Col>
            </Row>
        </Container>
    );
};

export default AddExamByForms;