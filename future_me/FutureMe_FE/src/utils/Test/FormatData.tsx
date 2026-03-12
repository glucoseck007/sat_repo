import axios from "axios";
import { formatExamData } from "./FormatForm";

export interface Question {
  questionId: string;
  level: string;
  type: "RADIO" | "TEXT";
  questionTitle: string;
  questionContext?: string;
  questionImage: string | null;
  questionType: string;
  questionDomain: string;
  questionModule: string;
  answers: any[];
}

export interface Module {
  moduleNo: number;
  level: string;
  questions: Question[];
}

export interface ModuleAnswerChoices {
  questionId: string;
  lstAnswerValue: string[];
}

export const transformToModule = (
  formattedData: any,
  moduleNo: number
): Module => {
  return {
    moduleNo,
    level: formattedData.level,
    questions: formattedData.questions.map((q: any) => ({
      questionId: q.questionId,
      questionContext: q.questionContext,
      questionTitle: q.questionTitle,
      answers: q.answers,
      level: q.level,
      type: q.type,
      questionImage: q.questionImage,
      questionType: q.questionType,
      questionDomain: q.questionDomain,
      questionModule: q.questionModule,
    })),
  };
};

export const TIME_READING_WRITING = 1920; // 32 minutes
export const TIME_MATH = 2100; // 35 minutes

export const manageTimer = (
  isRunning: boolean,
  timeLeft: number,
  setTimeLeft: (time: number | ((prev: number) => number)) => void,
  onTimeUp: () => void
): NodeJS.Timeout | undefined => {
  let timer: NodeJS.Timeout | undefined;
  if (isRunning && timeLeft > 0) {
    timer = setInterval(() => {
      setTimeLeft((prev: number) => {
        if (prev <= 1) {
          onTimeUp();
          clearInterval(timer!);
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
  }
  return timer;
};

export const submitAndFetchNextModule = async (
  examId: string,
  currentModuleNo: number,
  answers: ModuleAnswerChoices[],
  // @ts-ignore
  moduleName: string
): Promise<{ module: Module; progress: string }> => {
  // const apiUrl = `http://localhost:8080/api/v1/ex/sat/${examId}/submit`;
  const apiUrl = `${import.meta.env.VITE_BACKEND_API}/ex/sat/${examId}/submit`;

  const submitData = answers.map((answer) => ({
    questionId: answer.questionId,
    lstAnswerValue: answer.lstAnswerValue,
  }));

  console.log("Sending data to API via POST:", submitData);

  try {
    const response = await axios.post(apiUrl, submitData, {
      headers: {
        "x-event-time": "2025-02-27T12:00:00Z",
        "x-one-time-uuid": "550e8400-e29b-41d4-a716-446655440000",
        "Content-Type": "application/json",
      },
      withCredentials: true,
    });

    const data = response.data.data;
    const nextModuleNo = currentModuleNo + 1;
    const formattedData = formatExamData(data);
    const nextModule = transformToModule(formattedData, nextModuleNo);

    // Giả sử API trả progress, nếu không thì dùng nextModuleNo để suy ra
    const progress = data.progress || `Phase_${nextModuleNo}`;

    console.log("Received next module data via POST:", nextModule);
    return { module: nextModule, progress };
  } catch (error) {
    console.error("Error submitting module and fetching next via POST:", error);
    throw error;
  }
};
