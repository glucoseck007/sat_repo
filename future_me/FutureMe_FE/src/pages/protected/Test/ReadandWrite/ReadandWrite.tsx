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
  faChevronLeft,
  faChevronRight,
} from "@fortawesome/free-solid-svg-icons";
import { faBookmark as faBookmarkRegular } from "@fortawesome/free-regular-svg-icons";
import { numberToLetter } from "../../../../utils/Converters";
import { Module, ModuleAnswerChoices } from "../../../../utils/Test/FormatData";
import { formatText } from "../../../../utils/Test/FormatTest";

type Props = {
  moduleData: Module;
  onComplete: (answers: ModuleAnswerChoices[], autoSubmit?: boolean) => void;
};

const ReadingWritingModule: React.FC<Props> = ({ moduleData, onComplete }) => {
  const [time, setTime] = useState<number>(1920);
  const [isRunning, setIsRunning] = useState<boolean>(true);
  const [currentQuestionIndex, setCurrentQuestionIndex] = useState<number>(0);
  const [answers, setAnswers] = useState<{
    [key: string]: ModuleAnswerChoices;
  }>({});
  const [bookmarkQuestions, setBookmarkQuestions] = useState<string[]>([]);
  // @ts-ignore
  const [confusedChoices, setConfusedChoices] = useState<{
    [key: string]: number[];
  }>({});
  const [showDirections, setShowDirections] = useState(false);
  // @ts-ignore
  const [showSummary, setShowSummary] = useState<boolean>(false);
  const [showPopover, setShowPopover] = useState<boolean>(false);
  const target = useRef(null);

  const currentQuestion = moduleData.questions[currentQuestionIndex];

  useEffect(() => {
    let interval: number;
    if (isRunning && time > 0) {
      interval = window.setInterval(() => {
        setTime((prevTime) => {
          if (prevTime <= 1) {
            console.log("Time's up! Submitting answers automatically...");
            logCurrentAnswer("Time's Up");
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
    setTime(1920);
    setCurrentQuestionIndex(0);
    setAnswers({});
    setBookmarkQuestions([]);
    setConfusedChoices({});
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
        ? prev.filter((id) => id !== questionId)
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

  const logCurrentAnswer = (action: string) => {
    const selectedAnswerObj = answers[currentQuestion.questionId];
    const selectedAnswer = selectedAnswerObj
      ? selectedAnswerObj.lstAnswerValue[0]
      : "No answer selected";
    console.log({
      action,
      questionId: currentQuestion.questionId,
      selectedAnswer,
      moduleNo: moduleData.moduleNo,
      questionNumber: currentQuestionIndex + 1,
      totalQuestions: moduleData.questions.length,
      timeLeft: formatTime(time),
    });
  };

  const handleNextQuestion = () => {
    if (currentQuestionIndex < moduleData.questions.length - 1) {
      logCurrentAnswer("Next");
      setCurrentQuestionIndex((prev) => prev + 1);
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

    // Tạo array 27 object từ tất cả câu hỏi trong module
    const moduleAnswers: ModuleAnswerChoices[] = moduleData.questions.map(
      (question) => {
        const answer = answers[question.questionId];
        return {
          questionId: question.questionId,
          lstAnswerValue: answer?.lstAnswerValue || [""], // Nếu không có đáp án, trả về [""]
        };
      }
    );

    console.log("Submitting all answers (27 questions):", moduleAnswers);
    onComplete(moduleAnswers, autoSubmit);
  };

  const toggleTimer = () => setIsRunning((prev) => !prev);
  const handleDirectionsShow = () => setShowDirections(true);
  const handleDirectionsClose = () => setShowDirections(false);

  return (
    <div className="min-vh-100 d-flex flex-column">
      <Container className="px-0">
        <header className="bg-white p-3 d-flex justify-content-between align-items-center border border-top-0 border-secondary-subtle rounded-bottom-4 border-3">
          <div>
            <h1 className="h5 mb-0 fs-6">
              Reading and Writing: Module {moduleData.moduleNo}
            </h1>
            <Button
              variant="link"
              className="p-0 text-decoration-none text-secondary fs-6"
              onClick={handleDirectionsShow}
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
              onClick={toggleTimer}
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

      <Container className="flex-grow-1">
        <Row className="py-4">
          <Col md={6} className="border-end">
            <p className="text-dark">
              {formatText(
                currentQuestion.questionContext ?? currentQuestion.questionTitle
              )}
            </p>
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
              <p className="text-dark">{formatText(currentQuestion.questionTitle)}</p>
              <div className="mb-3 px-2">
                {currentQuestion.answers.map((answer, index) => (
                  <div
                    key={answer.answerId}
                    className="d-flex align-items-center gap-3 mb-3"
                    onClick={() =>
                      handleOptionClick(currentQuestion.questionId, index)
                    }
                  >
                    <div
                      className={`flex-grow-1 d-flex justify-content-between align-items-center border border-3 ${
                        answers[currentQuestion.questionId]
                          ?.lstAnswerValue?.[0] === answer.value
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
                        <span>{answer.value}</span>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </Col>
        </Row>
      </Container>

      <div className="bg-light mt-auto">
        <Container>
          <div className="p-3 d-flex justify-content-between align-items-center">
            <span>DSAT Practice Test 1</span>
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
                    <span>
                      Reading and Writing: Module {moduleData.moduleNo}
                    </span>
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
        onHide={handleDirectionsClose}
        dialogClassName="modal-100w"
      >
        <Modal.Header closeButton />
        <Modal.Body>
          <p>
            Each passage below is accompanied by a number of questions. For some
            questions, you will consider how the passage might be revised to
            improve the expression of ideas. For other questions, you will
            consider how the passage might be edited to correct errors in
            sentence structure, usage, or punctuation.
          </p>
        </Modal.Body>
      </Modal>
    </div>
  );
};

export default ReadingWritingModule;