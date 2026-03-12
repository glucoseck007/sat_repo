/* eslint-disable @typescript-eslint/no-unused-vars */
import { useEffect, useState, lazy, Suspense } from "react";
import { useNavigate } from "react-router-dom";
import axios, { AxiosError } from "axios";
import { Modal, Button } from "react-bootstrap";
import { formatExamData } from "../../../../utils/Test/FormatForm";
import {
  Module,
  ModuleAnswerChoices,
  transformToModule,
  submitAndFetchNextModule,
  TIME_READING_WRITING,
  TIME_MATH,
} from "../../../../utils/Test/FormatData";

const ReadingWritingModule = lazy(() => import("../ReadandWrite/ReadandWrite"));
const MathModule = lazy(() => import("../Math/Math"));

const TestScreen: React.FC = () => {
  const navigate = useNavigate();

  const [id, setId] = useState<string>("");
  const [currentModule, setCurrentModule] = useState<Module | null>(null);
  const [moduleName, setModuleName] = useState<string>("Reading & Writing");
  // @ts-ignore
  const [timeLeft, setTimeLeft] = useState<number>(TIME_READING_WRITING);
  // @ts-ignore
  const [isRunning, setIsRunning] = useState(true);
  // @ts-ignore
  const [answers, setAnswers] = useState<ModuleAnswerChoices[]>([]);
  // @ts-ignore
  const [moduleNo, setModuleNo] = useState<number>(1);
  const [isCompleted, setIsCompleted] = useState(false);
  const [allAnswers, setAllAnswers] = useState<ModuleAnswerChoices[]>([]);
  const [showUnansweredModal, setShowUnansweredModal] = useState(false);
  const [unansweredCount, setUnansweredCount] = useState<number>(0);
  const [progress, setProgress] = useState<string>("");
  const [isPending, setIsPending] = useState(false);

  const fetchInitialModule = async () => {
    let response;
    try {
      response = await axios.get(
        `${import.meta.env.VITE_BACKEND_API}/ex/sat/exam`,
        // `http://localhost:8080/api/v1/ex/sat/exam`, 
        {
        headers: {
          "x-event-time": "2025-02-27T12:00:00Z",
          "x-one-time-uuid": "550e8400-e29b-41d4-a716-446655440000",
        },
        withCredentials: true,
      });

      const data = response.data?.data;
      if (!data || !data.examId || !data.questions) {
        throw new Error("No valid data or questions returned from API");
      }

      setId(data.examId);
      setProgress(data.progress);

      const formattedData = formatExamData(data);
      setCurrentModule(transformToModule(formattedData, 1));
      setModuleNo(1);

      if (data.progress === "End") {
        setIsCompleted(true);
        navigate(`/test/result/${data.examId}`, { state: { allAnswers } });
      }
    } catch (error: unknown) {
      console.log("Error fetching initial module:", error);
      if (axios.isAxiosError(error)) {
        const axiosError = error as AxiosError;
        if (axiosError.response) {
          response = axiosError.response;
          console.log("Request Headers (sent):", axiosError.config?.headers);
          console.log("Response Headers (received):", response.headers);
          console.log(
            "Set-Cookie (received):",
            response.headers["set-cookie"] || "No Set-Cookie header"
          );
          console.log("Error Response Data:", response.data);
          console.log("Current Cookies in Browser:", document.cookie);
        } else {
          console.log(
            "Request Headers (sent):",
            axiosError.config
              ? axiosError.config.headers
              : "No config available"
          );
          console.log("No response received (possible network error)");
          console.log("Current Cookies in Browser:", document.cookie);
        }
      } else {
        console.log("Non-Axios error occurred:", error);
      }
    }
  };

  useEffect(() => {
    if (!currentModule && !isCompleted) {
      fetchInitialModule();
    }
  }, [currentModule, isCompleted]);

  const handleCompleteModule = async (
    moduleAnswers: ModuleAnswerChoices[],
    autoSubmit: boolean = false
  ) => {
    if (!currentModule) {
      console.log("No current module to submit");
      return;
    }

    setIsRunning(false);
    setAnswers(moduleAnswers);
    setAllAnswers((prev) => [...prev, ...moduleAnswers]);

    console.log("Submitting module:", {
      answers: moduleAnswers.map((ans) => ({
        questionId: ans.questionId,
        lstAnswerValue: ans.lstAnswerValue,
      })),
      autoSubmit,
    });

    const totalQuestions = currentModule.questions.length;
    const answeredQuestions = moduleAnswers.filter(
      (ans) => ans.lstAnswerValue[0] !== ""
    ).length;
    const unanswered = totalQuestions - answeredQuestions;

    if (unanswered > 0 && !autoSubmit) {
      setUnansweredCount(unanswered);
      setShowUnansweredModal(true);
      return;
    }

    setIsPending(true);

    try {
      const { module: nextModule, progress: newProgress } =
        await submitAndFetchNextModule(
          id,
          currentModule.moduleNo,
          moduleAnswers,
          moduleName
        );
      console.log("Fetched next module:", nextModule);

      setProgress(newProgress);
      const nextModuleName =
        newProgress === "Phase_1" || newProgress === "Phase_2"
          ? "Reading & Writing"
          : "Math";

      // Handle end of exam
      if (newProgress === "End" || !nextModule) {
        setIsCompleted(true);
        navigate(`/test/result/${id}`, { state: { allAnswers } });
        setIsPending(false);
        return;
      }

      // Adjust moduleNo based on progress
      let nextModuleNo: number;
      if (newProgress === "Phase_1") {
        nextModuleNo = 1;
      } else if (newProgress === "Phase_2") {
        nextModuleNo = 2;
      } else if (newProgress === "Phase_3") {
        nextModuleNo = 1;
      } else if (newProgress === "Phase_4") {
        nextModuleNo = 2;
      } else {
        nextModuleNo = currentModule.moduleNo + 1;
      }

      const adjustedNextModule = { ...nextModule, moduleNo: nextModuleNo };

      setCurrentModule(adjustedNextModule);
      setModuleName(nextModuleName);
      setTimeLeft(
        nextModuleName === "Reading & Writing"
          ? TIME_READING_WRITING
          : TIME_MATH
      );
      setModuleNo(nextModuleNo);
      setAnswers([]);
      setIsRunning(true);
      setIsPending(false);
    } catch (error) {
      console.error("Error fetching next module:", error);
      setIsPending(false);
      // Fallback: if moduleNo is 2 for Math (Phase_4 equivalent), assume exam is complete
      if (
        (moduleName === "Math" && currentModule.moduleNo === 2) ||
        currentModule.moduleNo >= 4
      ) {
        setIsCompleted(true);
        console.log("Exam completed after module 4 or Math module 2");
        navigate(`/test/result/${id}`, { state: { allAnswers } });
      } else {
        console.log("Module not completed yet, staying on TestScreen");
        setIsRunning(true);
      }
    }
  };

  const handleModalCancel = () => {
    setShowUnansweredModal(false);
    setIsRunning(true);
  };

  const handleModalSubmit = async () => {
    if (!currentModule) return;

    setShowUnansweredModal(false);
    setIsPending(true);

    try {
      const { module: nextModule, progress: newProgress } =
        await submitAndFetchNextModule(
          id,
          currentModule.moduleNo,
          answers,
          moduleName
        );
      console.log("Fetched next module after Submit Anyway:", nextModule);

      setProgress(newProgress);
      const nextModuleName =
        newProgress === "Phase_1" || newProgress === "Phase_2"
          ? "Reading & Writing"
          : "Math";

      // Handle end of exam
      if (newProgress === "End" || !nextModule) {
        setIsCompleted(true);
        navigate(`/test/result/${id}`, { state: { allAnswers } });
        setIsPending(false);
        return;
      }

      // Adjust moduleNo based on progress
      let nextModuleNo: number;
      if (newProgress === "Phase_1") {
        nextModuleNo = 1;
      } else if (newProgress === "Phase_2") {
        nextModuleNo = 2;
      } else if (newProgress === "Phase_3") {
        nextModuleNo = 1;
      } else if (newProgress === "Phase_4") {
        nextModuleNo = 2;
      } else {
        nextModuleNo = currentModule.moduleNo + 1;
      }

      const adjustedNextModule = { ...nextModule, moduleNo: nextModuleNo };

      setCurrentModule(adjustedNextModule);
      setModuleName(nextModuleName);
      setTimeLeft(
        nextModuleName === "Reading & Writing"
          ? TIME_READING_WRITING
          : TIME_MATH
      );
      setModuleNo(nextModuleNo);
      setAnswers([]);
      setIsRunning(true);
      setIsPending(false);
    } catch (error) {
      console.error("Error fetching next module after Submit Anyway:", error);
      setIsPending(false);
      if (
        (moduleName === "Math" && currentModule.moduleNo === 2) ||
        currentModule.moduleNo >= 4
      ) {
        setIsCompleted(true);
        console.log("Exam completed after module 4 or Math module 2");
        navigate(`/test/result/${id}`, { state: { allAnswers } });
      } else {
        console.log("Error occurred, staying on TestScreen");
        setIsRunning(true);
      }
    }
  };

  console.log(id);

  const renderCurrentModule = () => {
    if (isCompleted) {
      return null;
    }

    if (!currentModule && !isPending) {
      return (
        <div className="flex justify-center items-center min-h-screen">
            <img
              src="https://testooslab105.oss-cn-hongkong.aliyuncs.com/assets/loading.gif"
              alt="Loading..."
              className="d-block m-auto w-20 h-20"
            />
        </div>
      );
    }

    if (isPending) {
      return (
        <div className="flex justify-center items-center min-h-screen">
          <img
            src="https://testooslab105.oss-cn-hongkong.aliyuncs.com/assets/loading.gif"
            alt="Submitting..."
            className="d-block m-auto w-20 h-20"
          />
        </div>
      );
    }

    if (!currentModule) {
      return null;
    }

    return (
      <Suspense
        fallback={
          <div className="flex justify-center items-center min-h-screen">
            <img
              src="https://testooslab105.oss-cn-hongkong.aliyuncs.com/assets/loading.gif"
              alt="Loading..."
              className="d-block m-auto w-20 h-20"
            />
          </div>
        }
      >
        <div className="flex flex-col min-h-screen">
          {progress === "Phase_1" || progress === "Phase_2" ? (
            <ReadingWritingModule
              moduleData={currentModule}
              onComplete={handleCompleteModule}
            />
          ) : progress === "Phase_3" || progress === "Phase_4" ? (
            <MathModule
              moduleData={currentModule}
              onComplete={handleCompleteModule}
            />
          ) : null}
        </div>
      </Suspense>
    );
  };

  return (
    <>
      <div className="min-vh-100">{renderCurrentModule()}</div>

      <Modal
        show={showUnansweredModal}
        onHide={handleModalCancel}
        backdrop="static"
        centered
      >
        <Modal.Header closeButton>
          <Modal.Title>Unanswered Questions</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <p>
            You have <strong>{unansweredCount}</strong> question(s) unanswered
            in this module. Are you sure you want to submit now?
          </p>
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={handleModalCancel}>
            Cancel
          </Button>
          <Button variant="primary" onClick={handleModalSubmit}>
            Submit Anyway
          </Button>
        </Modal.Footer>
      </Modal>
    </>
  );
};

export default TestScreen;