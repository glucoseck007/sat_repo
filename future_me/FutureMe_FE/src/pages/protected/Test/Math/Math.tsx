import React, { useState, useEffect, useRef } from "react";
import {
  Container,
  Row,
  Col,
  Button,
  Modal,
  Overlay,
  Popover,
} from "react-bootstrap";
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome";
import {
  faBookmark as faBookmarkSolid,
  faCalculator,
  faChevronLeft,
  faChevronRight,
} from "@fortawesome/free-solid-svg-icons";
import { faBookmark as faBookmarkRegular } from "@fortawesome/free-regular-svg-icons";
import { numberToLetter } from "../../../../utils/Converters";
import "../Testing/Test.css";
import { Module, ModuleAnswerChoices, TIME_MATH } from "../../../../utils/Test/FormatData";
import MathInput from "../../../../components/common/input/mathInput";
import 'katex/dist/katex.min.css';
import { InlineMath } from 'react-katex'; // Thay react-latex-next bằng react-katex

interface Props {
  moduleData: Module;
  onComplete: (
    moduleAnswers: ModuleAnswerChoices[],
    autoSubmit?: boolean
  ) => Promise<void>;
}

const formatMathText = (text: string | undefined | null): JSX.Element => {
  if (!text) {
    return <></>;
  }

  const normalizedText = text.replace(/\?/g, 'x');

  if (normalizedText.match(/\\[a-zA-Z]+|[{}_^]/)) {
    return <InlineMath math={normalizedText} />;
  }

  return <span>{normalizedText}</span>;
};

const MathModule: React.FC<Props> = ({ moduleData, onComplete }) => {
  const [time, setTime] = useState<number>(TIME_MATH);
  const [currentQuestionIndex, setCurrentQuestionIndex] = useState<number>(0);
  const [answers, setAnswers] = useState<{
    [key: string]: ModuleAnswerChoices;
  }>({});
  const [bookmarkQuestions, setBookmarkQuestions] = useState<string[]>([]);
  const [showDirections, setShowDirections] = useState(false);
  // @ts-ignore
  const [showSummary, setShowSummary] = useState<boolean>(false);
  const [showPopover, setShowPopover] = useState<boolean>(false);
  const [isRunning, setIsRunning] = useState<boolean>(true);
  const target = useRef(null);

  const currentQuestion = moduleData.questions[currentQuestionIndex] || { questionId: "", answers: [], type: "RADIO" };

  useEffect(() => {
    let interval: number;
    if (isRunning && time > 0) {
      interval = window.setInterval(() => {
        setTime((prevTime) => {
          if (prevTime <= 1) {
            console.log("Time's up! Submitting answers automatically...");
            handleSubmitModule(true);
            return 0;
          }
          return prevTime - 1;
        });
      }, 1000);
    }
    return () => window.clearInterval(interval);
  }, [isRunning, time]);

  useEffect(() => {
    setTime(TIME_MATH);
    setCurrentQuestionIndex(0);
    setAnswers({});
    setBookmarkQuestions([]);
  }, [moduleData]);

  useEffect(() => {
    if (
      currentQuestionIndex === moduleData.questions.length - 1 &&
      answers[currentQuestion.questionId] !== undefined
    ) {
      setShowSummary(true);
    }
  }, [
    currentQuestionIndex,
    answers,
    currentQuestion.questionId,
    moduleData.questions.length,
  ]);

  const formatTime = (seconds: number): string => {
    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = seconds % 60;
    return `${minutes.toString().padStart(2, "0")}:${remainingSeconds
      .toString()
      .padStart(2, "0")}`;
  };

  const toggleBookmark = () => {
    const questionId = currentQuestion.questionId;
    setBookmarkQuestions((prev) =>
      prev.includes(questionId)
        ? prev.filter((qId) => qId !== questionId)
        : [...prev, questionId]
    );
  };

  const handleOptionClick = (questionId: string, choiceIndex: number) => {
    const selectedAnswer = currentQuestion.answers[choiceIndex].value;
    setAnswers((prev) => ({
      ...prev,
      [questionId]: {
        questionId,
        lstAnswerValue: [selectedAnswer],
      },
    }));
  };

  const handleTextInputChange = (questionId: string, value: string) => {
    setAnswers((prev) => ({
      ...prev,
      [questionId]: {
        questionId,
        lstAnswerValue: [value],
      },
    }));
  };

  const handleNextQuestion = () => {
    if (currentQuestionIndex < moduleData.questions.length - 1) {
      logCurrentAnswer("Next");
      setCurrentQuestionIndex((prev) => prev + 1);
    } else {
      handleSubmitModule();
    }
  };

  const handlePrevQuestion = () => {
    if (currentQuestionIndex > 0) {
      logCurrentAnswer("Back");
      setCurrentQuestionIndex((prev) => prev - 1);
    }
  };

  const changeQuestionDirectly = (index: number) => {
    logCurrentAnswer("Jump to Question");
    setCurrentQuestionIndex(index);
  };

  const handleSubmitModule = (autoSubmit: boolean = false) => {
    logCurrentAnswer("Submit");

    const moduleAnswers: ModuleAnswerChoices[] = moduleData.questions.map(
      (question) => {
        const answer = answers[question.questionId];
        return {
          questionId: question.questionId,
          lstAnswerValue: answer?.lstAnswerValue || [""],
        };
      }
    );

    console.log("Submitting all answers:", moduleAnswers);
    onComplete(moduleAnswers, autoSubmit);
  };

  const logCurrentAnswer = (action: string) => {
    const answerObj = answers[currentQuestion.questionId];
    const answerValue = answerObj
      ? answerObj.lstAnswerValue[0]
      : "No answer selected/entered";
    console.log({
      action,
      questionId: currentQuestion.questionId,
      selectedAnswer: answerValue,
      questionType: currentQuestion.type,
      moduleNo: moduleData.moduleNo,
      questionNumber: currentQuestionIndex + 1,
      totalQuestions: moduleData.questions.length,
      timeLeft: formatTime(time),
    });
  };

  const toggleTimerLocal = () => setIsRunning((prev) => !prev);

  const openDesmosCalculator = () => {
    const windowFeatures = "width=800,height=600,left=200,top=200";
    window.open(
      "https://www.desmos.com/calculator",
      "Desmos Calculator",
      windowFeatures
    );
  };

  return (
    <div className="min-vh-100 d-flex flex-column">
      <Container className="px-0">
        <header className="bg-white p-3 d-flex justify-content-between align-items-center border border-top-0 border-secondary-subtle rounded-bottom-4 border-3">
          <div>
            <h1 className="h5 mb-0 fs-6">Math: Module {moduleData.moduleNo}</h1>
            <Button
              variant="link"
              className="p-0 text-decoration-none text-secondary fs-6"
              onClick={() => setShowDirections(true)}
            >
              Directions ▼
            </Button>
          </div>
          <div
            className="d-flex flex-column align-items-center"
            style={{
              position: "absolute",
              left: "50%",
              transform: "translateX(-50%)",
            }}
          >
            <span className="fw-medium" style={{ fontSize: "1.2rem" }}>
              {formatTime(time)}
            </span>
            <Button
              variant="outline-secondary"
              size="sm"
              onClick={toggleTimerLocal}
              className="rounded-pill px-3"
              style={{ fontSize: "0.875rem", minWidth: "60px" }}
            >
              {isRunning ? "hide" : "show"}
            </Button>
          </div>
          <Button
            variant="outline-dark"
            className="rounded-pill px-4"
            onClick={() => handleSubmitModule()}
          >
            Save & Exit
          </Button>
        </header>
      </Container>

      <div
        className="rounded-start-pill d-flex align-items-center justify-content-center"
        style={{
          position: "absolute",
          top: "10%",
          left: "98.2%",
          transform: "translate(-50%, -50%)",
          zIndex: 1,
          width: "3%",
          height: "8%",
          backgroundColor: "rgba(0, 0, 0, 0.5)",
        }}
        onClick={openDesmosCalculator}
      >
        <FontAwesomeIcon icon={faCalculator} />
      </div>

      <Container className="flex-grow-1">
        <Row className="py-4">
          <Col md={6} className="border-end">
            <p className="text-dark">
              {formatMathText(currentQuestion.questionTitle)}
            </p>
            {currentQuestion.questionImage && (
              <img
                src={currentQuestion.questionImage}
                alt="Question Image"
                style={{ maxWidth: "100%" }}
              />
            )}
          </Col>
          <Col md={6} className="px-4 d-flex flex-column">
            <div className="d-flex justify-content-between align-items-center mb-3 bg-secondary-subtle rounded-pill px-3 py-2">
              <div className="d-flex align-items-center gap-2">
                <div
                  className="d-flex align-items-center justify-content-center rounded-circle bg-dark text-white"
                  style={{ width: "28px", height: "28px", fontSize: "14px" }}
                >
                  {currentQuestionIndex + 1}
                </div>
                <Button
                  variant="link"
                  className="text-dark text-decoration-none d-flex align-items-center gap-2 p-0"
                  onClick={toggleBookmark}
                >
                  <FontAwesomeIcon
                    icon={
                      bookmarkQuestions.includes(currentQuestion.questionId)
                        ? faBookmarkSolid
                        : faBookmarkRegular
                    }
                    className={
                      bookmarkQuestions.includes(currentQuestion.questionId)
                        ? "text-warning"
                        : ""
                    }
                  />
                  <span>Mark for Review</span>
                </Button>
              </div>
            </div>
            <div className="flex-grow-1">
              {currentQuestion.type === "RADIO" ? (
                <div className="mb-3 px-2">
                  {currentQuestion.answers.map((choice, index) => (
                    <div
                      key={choice.answerId}
                      className="d-flex align-items-center gap-3 mb-3"
                      onClick={() =>
                        handleOptionClick(currentQuestion.questionId, index)
                      }
                    >
                      <div
                        className={`flex-grow-1 d-flex justify-content-between align-items-center border border-3 ${
                          answers[currentQuestion.questionId]
                            ?.lstAnswerValue?.[0] === choice.value
                            ? "border-primary"
                            : "border-black"
                        } rounded-pill px-3 py-2`}
                      >
                        <div className="d-flex align-items-center gap-2">
                          <div
                            className="d-flex align-items-center justify-content-center rounded-circle bg-secondary-subtle text-dark"
                            style={{
                              width: "28px",
                              height: "28px",
                              fontSize: "14px",
                            }}
                          >
                            {numberToLetter(index + 1)}
                          </div>
                          <span>{formatMathText(choice.value)}</span>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="mb-3">
                  <MathInput
                    value={
                      (answers[currentQuestion.questionId]
                        ?.lstAnswerValue?.[0] as string) || ""
                    }
                    onChange={(value) =>
                      handleTextInputChange(currentQuestion.questionId, value)
                    }
                  />
                </div>
              )}
            </div>
          </Col>
        </Row>
      </Container>

      <div className="bg-light mt-auto">
        <Container>
          <div className="p-3 d-flex justify-content-between align-items-center">
            <span>DSAT Practice Test</span>
            <div className="d-flex align-items-center gap-2">
              <Button
                ref={target}
                variant="outline-secondary"
                size="sm"
                className="rounded-pill"
                onClick={() => setShowPopover(!showPopover)}
              >
                Question {currentQuestionIndex + 1} of{" "}
                {moduleData.questions.length} ▲
              </Button>
              <Overlay
                target={target.current}
                show={showPopover}
                placement="top"
                rootClose
                onHide={() => setShowPopover(false)}
              >
                <Popover id="question-popover" style={{ maxWidth: "500px" }}>
                  <Popover.Header
                    as="h3"
                    className="bg-light border-bottom d-flex justify-content-between align-items-center"
                  >
                    <span>Math: Module {moduleData.moduleNo}</span>
                    <button
                      className="btn-close"
                      onClick={() => setShowPopover(false)}
                    />
                  </Popover.Header>
                  <Popover.Body className="p-3">
                    <div
                      className="d-flex flex-wrap gap-2"
                      style={{
                        display: "grid",
                        gridTemplateColumns: "repeat(10, 1fr)",
                        maxWidth: "400px",
                      }}
                    >
                      {moduleData.questions.map((q, i) => (
                        <Button
                          key={q.questionId}
                          variant={
                            i === currentQuestionIndex
                              ? "primary"
                              : answers[q.questionId] !== undefined
                              ? "success"
                              : "outline-secondary"
                          }
                          size="sm"
                          className={`rounded-1 p-1 ${
                            bookmarkQuestions.includes(q.questionId)
                              ? "bookmark-indicator"
                              : ""
                          }`}
                          style={{ minWidth: "32px", aspectRatio: "1" }}
                          onClick={() => changeQuestionDirectly(i)}
                        >
                          {bookmarkQuestions.includes(q.questionId) && (
                            <FontAwesomeIcon
                              icon={faBookmarkSolid}
                              className="text-warning"
                              style={{
                                position: "absolute",
                                top: "-4px",
                                right: "-4px",
                                fontSize: "12px",
                              }}
                            />
                          )}
                          <span>{i + 1}</span>
                        </Button>
                      ))}
                    </div>
                  </Popover.Body>
                </Popover>
              </Overlay>
            </div>
            <div className="d-flex gap-3">
              {currentQuestionIndex > 0 && (
                <Button
                  variant="secondary"
                  className="rounded-pill px-4 d-flex align-items-center gap-2"
                  onClick={handlePrevQuestion}
                >
                  <FontAwesomeIcon icon={faChevronLeft} />
                  <span>Back</span>
                </Button>
              )}
              <Button
                variant="primary"
                className="rounded-pill px-4 d-flex align-items-center gap-2"
                onClick={
                  currentQuestionIndex === moduleData.questions.length - 1
                    ? () => handleSubmitModule()
                    : handleNextQuestion
                }
              >
                <span>
                  {currentQuestionIndex === moduleData.questions.length - 1
                    ? "Submit"
                    : "Next"}
                </span>
                <FontAwesomeIcon icon={faChevronRight} />
              </Button>
            </div>
          </div>
        </Container>
      </div>

      <Modal
        show={showDirections}
        onHide={() => setShowDirections(false)}
        dialogClassName="modal-100w"
      >
        <Modal.Header closeButton />
        <Modal.Body>
          <p>
            The Math section includes both multiple-choice and student-produced
            response questions. For multiple-choice questions, select the
            correct answer from the provided options. For student-produced
            response questions, enter your answer in the provided text box
            following the directions provided.
          </p>
        </Modal.Body>
      </Modal>
    </div>
  );
};

export default MathModule;