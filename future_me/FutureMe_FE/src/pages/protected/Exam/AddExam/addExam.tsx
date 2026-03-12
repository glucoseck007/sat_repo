import {
    useState,
    useRef,
    useEffect,
    DetailedHTMLProps,
} from 'react';
import * as React from 'react';
import {
    Card,
    Form,
    Button,
    Row,
    Col,
    OverlayTrigger,
    Tooltip,
    Modal,
} from 'react-bootstrap';
import './addExam.scss';
import { CheckCircle, Copy, Image, LayoutGrid, PlusCircle } from 'lucide-react';
import 'mathlive';
import { DragDropContext, Droppable, Draggable, DropResult } from 'react-beautiful-dnd';

interface MathFieldElement extends HTMLElement {
    value: string;
}

// Định nghĩa interface cho phần tử MathField
interface MathFieldElement extends HTMLElement {
    value: string;
}

// Module augmentation cho phần tử math-field với kiểu MathFieldElement
declare module 'react' {
    interface IntrinsicElements {
        'math-field': DetailedHTMLProps<HTMLAttributes<MathFieldElement>, MathFieldElement>;
    }
}

type AnswerType = 'text' | 'multipleChoice';
type LevelType = 'easy' | 'medium' | 'hard';
type PartType = 'readingAndWriting' | 'math';
type RWDomainType =
    | 'craftAndStructure'
    | 'informationAndIdeas'
    | 'standardEnglishConventions'
    | 'expressionOfIdeas';
type MathDomainType =
    | 'algebra'
    | 'advancedMath'
    | 'problemSolvingAndDataAnalysis'
    | 'geometryAndTrigonometry';
type QuestionType =
    | 'wordsInContext'
    | 'textStructureAndPurpose'
    | 'crossTextConnections'
    | 'centralIdeasAndDetails'
    | 'CommandOfTextualEvidance'
    | 'commandOfQuantitativeEvidence'
    | 'inferences'
    | 'formStructureAndSense'
    | 'boundaries'
    | 'transistions'
    | 'rhetoricalSynthesis'
    | 'linearEquationsInOneVariable'
    | 'linearEquationsInTwoVariables'
    | 'linearFunctions'
    | 'linearInOneOrTwoEquations'
    | 'equivalentExpressions'
    | 'nonlinearEquationsInOneVariableAndSystemsOfEquationsInTwoVariables'
    | 'nonlinearFunctions'
    | 'ratiosRatesProportionalRelationshipsAndUnits'
    | 'percentages'
    | 'oneVriableDataDistributionsAndMeasuresOfCenterAndSpread'
    | 'twoVariableDataModelsAndScatterplots'
    | 'probabilityAndConditionalProbability'
    | 'inferenceFromSampleStatisticsAndMarginOfError'
    | 'evaluatingStatisticalClaimsObservationalStudiesAndExperiments'
    | 'areaAndVolume'
    | 'linesAnglesAndTriagles'
    | 'rightTrianglesAndTrigonometry'
    | 'circles';

type QuestionTypeOption = {
    value: QuestionType;
    text: string;
};

type RelatedQuestionsMapping = {
    [key in PartType]: key extends 'readingAndWriting'
    ? { [domain in RWDomainType]?: QuestionTypeOption[] }
    : { [domain in MathDomainType]?: QuestionTypeOption[] };
};

const relatedQuestions: RelatedQuestionsMapping = {
    readingAndWriting: {
        craftAndStructure: [
            { value: 'wordsInContext', text: 'Words In Context' },
            { value: 'textStructureAndPurpose', text: 'Text Structure And Purpose' },
            { value: 'crossTextConnections', text: 'Cross Text Connections' },
        ],
        informationAndIdeas: [
            { value: 'centralIdeasAndDetails', text: 'Central Ideas And Details' },
            { value: 'CommandOfTextualEvidance', text: 'Command Of Textual Evidance' },
            {
                value: 'commandOfQuantitativeEvidence',
                text: 'Command Of Quantitative Evidence',
            },
            { value: 'inferences', text: 'Inferences' },
        ],
        standardEnglishConventions: [
            { value: 'formStructureAndSense', text: 'Form, Structure And Sense' },
            { value: 'boundaries', text: 'Boundaries' },
        ],
        expressionOfIdeas: [
            { value: 'transistions', text: 'Transistions' },
            { value: 'rhetoricalSynthesis', text: 'Rhetorical Synthesis' },
        ],
    },
    math: {
        algebra: [
            { value: 'linearEquationsInOneVariable', text: 'Linear Equations In One Variable' },
            { value: 'linearEquationsInTwoVariables', text: 'Linear Equations In Two Variables' },
            { value: 'linearFunctions', text: 'Linear Functions' },
            { value: 'linearInOneOrTwoEquations', text: 'Linear In One Or Two Equations' },
        ],
        advancedMath: [
            { value: 'equivalentExpressions', text: 'Equivalent Expressions' },
            {
                value: 'nonlinearEquationsInOneVariableAndSystemsOfEquationsInTwoVariables',
                text: 'Nonlinear Equations In One Variable And Systems Of Equations In Two Variables',
            },
            { value: 'nonlinearFunctions', text: 'Nonlinear Functions' },
        ],
        problemSolvingAndDataAnalysis: [
            {
                value: 'ratiosRatesProportionalRelationshipsAndUnits',
                text: 'Ratios, Rates, Proportional Relationships And Units',
            },
            { value: 'percentages', text: 'Percentages' },
            {
                value: 'oneVriableDataDistributionsAndMeasuresOfCenterAndSpread',
                text: 'One Variable Data Distributions And Measures Of Center And Spread',
            },
            {
                value: 'twoVariableDataModelsAndScatterplots',
                text: 'Two Variable Data Models And Scatterplots',
            },
            {
                value: 'probabilityAndConditionalProbability',
                text: 'Probability And Conditional Probability',
            },
            {
                value: 'inferenceFromSampleStatisticsAndMarginOfError',
                text: 'Inference From Sample Statistics And Margin Of Error',
            },
            {
                value: 'evaluatingStatisticalClaimsObservationalStudiesAndExperiments',
                text: 'Evaluating Statistical Claims, Observational Studies And Experiments',
            },
        ],
        geometryAndTrigonometry: [
            { value: 'areaAndVolume', text: 'Area And Volume' },
            { value: 'linesAnglesAndTriagles', text: 'Lines, Angles And Triangles' },
            { value: 'rightTrianglesAndTrigonometry', text: 'Right Triangles And Trigonometry' },
            { value: 'circles', text: 'Circles' },
        ],
    },
};

interface Question {
    id: string;
    answerType: AnswerType;
    content: string;
    required: boolean;
    options?: string[];
    images?: string[];
    answer: string;
    part?: PartType;
    level?: LevelType;
    domain?: RWDomainType | MathDomainType;
    questionType?: QuestionType;
    explanation?: string;
}

const AddExamNormal: React.FC = () => {
    const defaultQuestion: Question = {
        id: Date.now().toString(),
        answerType: 'text',
        content: '',
        required: false,
        options: [],
        answer: '',
        part: undefined,
        level: 'easy',
        domain: 'craftAndStructure',
        questionType: 'wordsInContext',
    };

    const [formTitle, setFormTitle] = useState<string>('Untitled Form');
    const [formDescription, setFormDescription] = useState<string>('');
    const [questions, setQuestions] = useState<Question[]>([defaultQuestion]);
    const [showImageModal, setShowImageModal] = useState(false);
    const [currentQuestionId, setCurrentQuestionId] = useState<string>('');
    const [imageURL, setImageURL] = useState<string>('');

    const addQuestion = (afterId?: string) => {
        const newQuestion: Question = {
            id: Date.now().toString(),
            answerType: 'text',
            content: '',
            required: false,
            options: [],
            answer: '',
        };
        if (afterId) {
            const index = questions.findIndex((q) => q.id === afterId);
            const newQuestions = [...questions];
            newQuestions.splice(index + 1, 0, newQuestion);
            setQuestions(newQuestions);
        } else {
            setQuestions([...questions, newQuestion]);
        }
    };

    const duplicateQuestion = (id: string) => {
        const questionToDuplicate = questions.find((q) => q.id === id);
        if (questionToDuplicate) {
            const duplicatedQuestion = {
                ...questionToDuplicate,
                id: Date.now().toString(),
            };
            const index = questions.findIndex((q) => q.id === id);
            const newQuestions = [...questions];
            newQuestions.splice(index + 1, 0, duplicatedQuestion);
            setQuestions(newQuestions);
        }
    };

    const handleImageUpload = (
        event: React.ChangeEvent<HTMLInputElement> | DragEvent
    ) => {
        let file: File | undefined;
        if ('dataTransfer' in event) {
            if (event.dataTransfer?.files && event.dataTransfer.files.length > 0) {
                file = event.dataTransfer.files[0];
            }
        } else {
            file = event.target.files?.[0];
        }
        if (file) {
            const fileUrl = URL.createObjectURL(file);
            if (currentQuestionId) {
                setQuestions(
                    questions.map((q) =>
                        q.id === currentQuestionId
                            ? { ...q, images: [...(q.images || []), fileUrl] }
                            : q
                    )
                );
            }
            setShowImageModal(false);
        }
    };

    const removeQuestion = (id: string) => {
        setQuestions(questions.filter((q) => q.id !== id));
    };

    const updateQuestion = (updates: { id: string } & Partial<Question>) => {
        setQuestions((prevQuestions) =>
            prevQuestions.map((q) =>
                q.id === updates.id
                    ? { ...q, content: updates.content !== undefined ? updates.content : q.content, ...updates }
                    : q
            )
        );
    };

    // New onDragEnd handler to update the order based on the drag result
    const handleDragEnd = (result: DropResult) => {
        const { destination, source } = result;
        if (!destination) return;
        if (destination.index === source.index) return;

        const newQuestions = Array.from(questions);
        // Remove the dragged item from its source index
        const [movedQuestion] = newQuestions.splice(source.index, 1);
        // Insert it at the destination index
        newQuestions.splice(destination.index, 0, movedQuestion);
        setQuestions(newQuestions);
    };

    const handleSumbitExam = () => {
        console.log(questions);
    };

    const QuestionItem: React.FC<{ question: Question; index: number }> = ({
        question,
        index,
    }) => {
        const localMathFieldRef = useRef<MathFieldElement | null>(null);
        const [mathFieldValue, setMathFieldValue] = useState<string>('');
        const [localContent, setLocalContent] = useState(question.content);
        const [localOptions, setLocalOptions] = useState<string[]>(question.options || []);
        const [localAnswer, setLocalAnswer] = useState<string>(question.answer);
        const [localExplanation, setLocalExplanation] = useState<string>(question.explanation || '');

        const answerTypeValue: AnswerType | undefined = index === 0 ? 'text' : question.answerType;

        useEffect(() => {
            setLocalContent(question.content);
        }, [question.content]);

        useEffect(() => {
            setLocalOptions(question.options || []);
        }, [question.options]);

        useEffect(() => {
            setLocalAnswer(question.answer);
        }, [question.answer]);

        return (
            <div className="question-wrapper position-relative">
                <div className="action-toolbar">
                    <OverlayTrigger placement="left" overlay={<Tooltip>Add question</Tooltip>}>
                        <Button
                            variant="light"
                            size="sm"
                            className="toolbar-btn"
                            onClick={() => addQuestion(question.id)}
                        >
                            <PlusCircle size={14} />
                        </Button>
                    </OverlayTrigger>

                    <OverlayTrigger placement="left" overlay={<Tooltip>Duplicate</Tooltip>}>
                        <Button
                            variant="light"
                            size="sm"
                            className="toolbar-btn"
                            onClick={() => duplicateQuestion(question.id)}
                        >
                            <Copy size={14} />
                        </Button>
                    </OverlayTrigger>

                    <OverlayTrigger placement="left" overlay={<Tooltip>Add image</Tooltip>}>
                        <Button
                            variant="light"
                            size="sm"
                            className="toolbar-btn"
                            onClick={() => {
                                setCurrentQuestionId(question.id);
                                setShowImageModal(true);
                            }}
                        >
                            <Image size={14} />
                        </Button>
                    </OverlayTrigger>

                    <OverlayTrigger placement="left" overlay={<Tooltip>Add section</Tooltip>}>
                        <Button variant="light" size="sm" className="toolbar-btn">
                            <LayoutGrid size={14} />
                        </Button>
                    </OverlayTrigger>
                </div>
                <Card className="question-card">
                    <Card.Body>
                        <div className="question-header mb-3">
                            <h5 className="question-number mb-2">Question {index + 1}</h5>
                            <Row>
                                <Col>
                                    <Form.Label>Question Content</Form.Label>
                                    <Form.Control
                                        type="text"
                                        placeholder="Enter your question"
                                        value={localContent}
                                        onChange={(e) => setLocalContent(e.target.value)}
                                        onBlur={() => updateQuestion({ id: question.id, content: localContent })}
                                    />
                                </Col>
                            </Row>
                            {
                                
                            }
                            <Row className="mt-3">
                                <Col md={12}>
                                    <Form.Label>Insert Equation</Form.Label>
                                    {/* @ts-expect-error: Property 'math-field' does not exist on type 'JSX.IntrinsicElements' */}
                                    <math-field
                                        ref={localMathFieldRef}
                                        onInput={(evt: Event) => {
                                            const target = evt.target as MathFieldElement;
                                            setMathFieldValue(target.value);
                                        }}
                                        style={{
                                            width: '100%',
                                            minHeight: '2.5rem',
                                            fontSize: '1.2rem',
                                            border: '1px solid #ccc',
                                            padding: '5px',
                                        }}
                                    />
                                    <Button
                                        variant="secondary"
                                        size="sm"
                                        className="mt-1"
                                        onClick={() => {
                                            const currentValue = localMathFieldRef.current?.value || '';
                                            updateQuestion({
                                                id: question.id,
                                                content: question.content + ` $${currentValue}$`,
                                            });
                                            if (localMathFieldRef.current) {
                                                localMathFieldRef.current.value = '';
                                            }
                                            setMathFieldValue('');
                                        }}
                                        disabled={!mathFieldValue}
                                    >
                                        Insert Equation
                                    </Button>
                                </Col>
                            </Row>
                            <Row className="mt-3">
                                <Col md={6}>
                                    <Form.Label>Answer Type</Form.Label>
                                    <Form.Select
                                        value={question.answerType || 'default'}
                                        onChange={(e) =>
                                            updateQuestion({
                                                id: question.id,
                                                answerType: e.target.value as AnswerType,
                                                options: e.target.value !== 'text' ? [''] : undefined,
                                            })
                                        }
                                    >
                                        <option value="default" disabled>
                                            Select an answer type
                                        </option>
                                        <option value="text">Short answer</option>
                                        <option value="multipleChoice">Multiple choice</option>
                                    </Form.Select>
                                </Col>
                                <Col md={6}>
                                    <Form.Label>Part</Form.Label>
                                    <Form.Select
                                        value={question.part ?? 'default'}
                                        onChange={(e) =>
                                            updateQuestion({
                                                id: question.id,
                                                part: e.target.value as PartType,
                                                domain: undefined,
                                                questionType: undefined,
                                            })
                                        }
                                        disabled={!answerTypeValue}
                                    >
                                        <option value="default" disabled>
                                            Select Part
                                        </option>
                                        <option value="readingAndWriting">Reading and Writing</option>
                                        <option value="math">Math</option>
                                    </Form.Select>
                                </Col>
                            </Row>
                            <Row className="mt-3">
                                <Col md={6}>
                                    <Form.Label>Domain Type</Form.Label>
                                    <Form.Select
                                        value={(question.domain as string) || 'default'}
                                        onChange={(e) => {
                                            const value = e.target.value;
                                            updateQuestion({
                                                id: question.id,
                                                domain: value === 'default' ? undefined : (value as RWDomainType | MathDomainType),
                                                questionType: undefined,
                                            });
                                        }}
                                        disabled={!question.part}
                                    >
                                        <option value="default" disabled>
                                            Select Domain
                                        </option>
                                        {question.part === 'readingAndWriting' && (
                                            <>
                                                <option value="craftAndStructure">Craft and Structure</option>
                                                <option value="informationAndIdeas">Information and Ideas</option>
                                                <option value="standardEnglishConventions">Standard English Conventions</option>
                                                <option value="expressionOfIdeas">Expression of Ideas</option>
                                            </>
                                        )}
                                        {question.part === 'math' && (
                                            <>
                                                <option value="algebra">Algebra</option>
                                                <option value="advancedMath">Advanced Math</option>
                                                <option value="problemSolvingAndDataAnalysis">Problem Solving And Data Analysis</option>
                                                <option value="geometryAndTrigonometry">Geometry And Trigonometry</option>
                                            </>
                                        )}
                                    </Form.Select>
                                </Col>
                                <Col md={6}>
                                    <Form.Label>Question Type</Form.Label>
                                    <Form.Select
                                        value={(question.questionType as string) || 'default'}
                                        onChange={(e) =>
                                            updateQuestion({
                                                id: question.id,
                                                questionType: e.target.value === 'default' ? undefined : (e.target.value as QuestionType),
                                            })
                                        }
                                        disabled={!question.domain}
                                    >
                                        <option value="default" disabled>
                                            Select Question Type
                                        </option>
                                        {question.part === 'readingAndWriting' &&
                                            question.domain &&
                                            relatedQuestions.readingAndWriting[question.domain as RWDomainType]?.map(
                                                (qt: QuestionTypeOption) => (
                                                    <option key={qt.value} value={qt.value}>
                                                        {qt.text}
                                                    </option>
                                                )
                                            )}
                                        {question.part === 'math' &&
                                            question.domain &&
                                            relatedQuestions.math[question.domain as MathDomainType]?.map(
                                                (qt: QuestionTypeOption) => (
                                                    <option key={qt.value} value={qt.value}>
                                                        {qt.text}
                                                    </option>
                                                )
                                            )}
                                    </Form.Select>
                                </Col>
                            </Row>
                        </div>
                        {question.answerType === 'multipleChoice' && (
                            <div className="options-container">
                                <Form.Label>Options</Form.Label>
                                {localOptions?.map((option, optIndex) => (
                                    <Row key={optIndex} className="option-row align-items-center">
                                        <Col xs={10} className="d-flex align-items-center">
                                            <Form.Check
                                                type="radio"
                                                name={`correct-answer-${question.id}`}
                                                id={`correct-answer-${question.id}-${optIndex}`}
                                                checked={option !== '' && question.answer === option}
                                                onChange={() =>
                                                    updateQuestion({
                                                        id: question.id,
                                                        answer: localOptions[optIndex],
                                                    })
                                                }
                                                className="me-2"
                                            />
                                            <Form.Control
                                                type="text"
                                                placeholder={`Option ${optIndex + 1}`}
                                                value={localOptions[optIndex] || ''}
                                                onChange={(e) => {
                                                    const newLocalOptions = [...localOptions];
                                                    newLocalOptions[optIndex] = e.target.value;
                                                    setLocalOptions(newLocalOptions);
                                                }}
                                                onBlur={() => {
                                                    updateQuestion({
                                                        id: question.id,
                                                        options: localOptions,
                                                    });
                                                }}
                                            />
                                        </Col>
                                        <Col xs={2}>
                                            <Button
                                                variant="danger"
                                                size="sm"
                                                onClick={() => {
                                                    const newOptions = localOptions.filter((_, i) => i !== optIndex);
                                                    setLocalOptions(newOptions);
                                                    updateQuestion({
                                                        id: question.id,
                                                        options: newOptions,
                                                    });
                                                }}
                                            >
                                                Remove
                                            </Button>
                                        </Col>
                                    </Row>
                                ))}
                                <Button
                                    variant="outline-primary"
                                    size="sm"
                                    className="mt-2"
                                    onClick={() => {
                                        const newOptions = [...localOptions, ''];
                                        setLocalOptions(newOptions);
                                        updateQuestion({
                                            id: question.id,
                                            options: newOptions,
                                        });
                                    }}
                                >
                                    Add Option
                                </Button>
                            </div>
                        )}
                        <Row>
                            <Col>
                                <Form.Label>Correct Answer</Form.Label>
                                {question.answerType === 'multipleChoice' ? (
                                    <div>
                                        {question.options && question.options.length > 0 ? (
                                            <Form.Control
                                                type="text"
                                                disabled
                                                value={question.answer || ''}
                                                placeholder="No option selected"
                                                className="my-2"
                                            />
                                        ) : (
                                            <p>No options available.</p>
                                        )}
                                    </div>
                                ) : (
                                    <Form.Control
                                        type="text"
                                        placeholder="Correct Answer"
                                        value={localAnswer}
                                        onChange={(e) => setLocalAnswer(e.target.value)}
                                        onBlur={() => updateQuestion({ id: question.id, answer: localAnswer })}
                                    />
                                )}
                            </Col>
                        </Row>
                        <Row className="mt-3">
                            <Col>
                                <Form.Label>Explanation</Form.Label>
                                <Form.Control
                                    type="text"
                                    placeholder="Enter explanation"
                                    value={localExplanation}
                                    onChange={(e) => setLocalExplanation(e.target.value)}
                                    onBlur={() => updateQuestion({ id: question.id, explanation: localExplanation })}
                                />
                            </Col>
                        </Row>
                        <div className="question-actions">
                            <Row>
                                <Col className="text-end">
                                    <Form.Check
                                        inline
                                        type="checkbox"
                                        label="Required"
                                        checked={question.required}
                                        onChange={(e) =>
                                            updateQuestion({ id: question.id, required: e.target.checked })
                                        }
                                    />
                                    <Button variant="danger" size="sm" onClick={() => removeQuestion(question.id)}>
                                        Delete
                                    </Button>
                                </Col>
                            </Row>
                        </div>
                    </Card.Body>
                </Card>
            </div>
        );
    };

    return (
        <>
            <div className="form-builder">
                <Card className="form-header">
                    <Card.Body>
                        <Form.Group className="mb-3">
                            <Form.Control
                                type="text"
                                value={formTitle}
                                onChange={(e) => setFormTitle(e.target.value)}
                                placeholder="Form Title"
                                className="form-control-lg"
                            />
                        </Form.Group>
                        <Form.Group>
                            <Form.Control
                                type="text"
                                value={formDescription}
                                onChange={(e) => setFormDescription(e.target.value)}
                                placeholder="Form Description"
                            />
                        </Form.Group>
                    </Card.Body>
                </Card>

                {/* Wrap the list of questions with DragDropContext and Droppable */}
                <DragDropContext onDragEnd={handleDragEnd}>
                    <Droppable droppableId="questions-droppable">
                        {(provided) => (
                            <div {...provided.droppableProps} ref={provided.innerRef}>
                                {questions.map((question, index) => (
                                    <Draggable key={question.id} draggableId={question.id} index={index}>
                                        {(provided) => (
                                            <div
                                                ref={provided.innerRef}
                                                {...provided.draggableProps}
                                                {...provided.dragHandleProps}
                                            >
                                                <QuestionItem question={question} index={index} />
                                            </div>
                                        )}
                                    </Draggable>
                                ))}
                                {provided.placeholder}
                            </div>
                        )}
                    </Droppable>
                </DragDropContext>

                <Button variant="primary" onClick={handleSumbitExam} className="add-question-btn w-100">
                    <CheckCircle size={16} className="me-2" />
                    Submit
                </Button>
            </div>

            <Modal show={showImageModal} onHide={() => setShowImageModal(false)}>
                <Modal.Header closeButton>
                    <Modal.Title>Add Image</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form>
                        <Form.Group className="mb-3">
                            <Form.Label>Upload Image File</Form.Label>
                            <Form.Control
                                type="file"
                                accept="image/*"
                                onChange={(e) =>
                                    handleImageUpload(e as React.ChangeEvent<HTMLInputElement>)
                                }
                            />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Or Enter Image URL</Form.Label>
                            <Form.Control
                                type="text"
                                placeholder="https://example.com/image.jpg"
                                value={imageURL}
                                onChange={(e) => setImageURL(e.target.value)}
                            />
                            <Button
                                variant="secondary"
                                onClick={() => {
                                    if (imageURL && currentQuestionId) {
                                        setQuestions(
                                            questions.map((q) => {
                                                if (q.id === currentQuestionId) {
                                                    return {
                                                        ...q,
                                                        images: [...(q.images || []), imageURL],
                                                    };
                                                }
                                                return q;
                                            })
                                        );
                                        setImageURL('');
                                        setShowImageModal(false);
                                    }
                                }}
                                className="mt-2"
                            >
                                Add Image URL
                            </Button>
                        </Form.Group>
                        <div
                            onDragOver={(e) => e.preventDefault()}
                            onDrop={(e) => {
                                e.preventDefault();
                                if (e.dataTransfer.files && e.dataTransfer.files.length > 0) {
                                    handleImageUpload(e as unknown as DragEvent);
                                    e.dataTransfer.clearData();
                                }
                            }}
                            style={{
                                border: '2px dashed #ccc',
                                padding: '20px',
                                textAlign: 'center',
                                cursor: 'pointer',
                            }}
                        >
                            Drag and drop an image here
                        </div>
                    </Form>
                </Modal.Body>
            </Modal>
        </>
    );
};

export default AddExamNormal;
