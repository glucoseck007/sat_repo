import { ReactNode } from "react";
import { User } from "./user.types";

export interface LoadingState {
  isLoading: boolean;
  loadingItems: { [key: string]: boolean };
  targetRoute: string | null;
}

export interface CustomLinkProps {
  to: string;
  children: ReactNode;
  className?: string;
  style?: React.CSSProperties;
  onClick?: (e: React.MouseEvent<HTMLAnchorElement>) => void; // Add this line
}

export interface AuthState {
  user: User | null; // Replace 'any' with your actual User type
  isLoading: boolean;
  error: string | null;
}

export interface Choice {
  id: number;
  value: string;
}

export interface Question {
  no: number;
  type: string;
  question: string;
  choices: Choice[];
}

export interface Part {
  id: number;
  name: string;
  time: number;
  questions: Array<{
    no: number;
    question: string;
    type: "RADIO" | "TEXT";
    choices: Array<{ id: string; value: string }>;
  }>;
  totalQuestion?: number;
}

export interface Section {
  id: number;
  name: string;
  part: Part[];
}

export interface ExamResult {
  result: string;
  correlationId: string;
  data: {
    reportId: string;
    accountId: string;
    firstName: string;
    lastName: string;
    examId: string;
    examName: string;
    examTitle: string | null;
    startTime: string;
    endTime: string | null;
    progress: string;
    finalScore: number;
    modules: {
      moduleName: string;
      finalScore: number;
      processes: {
        process: string;
        numberCorrectAnswer: number;
        numberIncorrectAnswer: number;
        finalScore: number;
        questions: {
          questionId: string;
          level: string;
          type: string;
          questionTitle: string;
          questionType: string;
          answers: {
            answerId: string;
            value: string;
            correctAnswer: boolean;
          }[];
          chosenAnswers: { reportAnswerId: string; value: string }[];
          correct: boolean;
          questionWhenRight?: string | null; // Add this
          questionWhenWrong?: string | null; // Add this
        }[];
      }[];
    }[];
  };
}

export interface TestSampleResult {
  test_sample: {
    test: string;
    module: {
      id: string;
      questions: {
        id: number;
        level: string;
        domain: string;
        skill: string;
        questionContext?: string[];
        option?: { id: number; value: string }[];
        correctAnswer: string;
        yourChoice?: string;
      }[];
    };
  };
}

export type ResultType = ExamResult | TestSampleResult;
