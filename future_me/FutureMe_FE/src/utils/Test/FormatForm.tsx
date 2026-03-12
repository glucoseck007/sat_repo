// Định nghĩa interface cho câu hỏi (question)
interface Question {
  questionId: string;
  level: string;
  type: string;
  questionTitle: string; // Sẽ được tách thành context và title
  questionImage: string | null;
  questionWhenRight?: string | null;
  questionType: string;
  questionDomain: string;
  questionModule: string;
  answers: Array<{
    answerId: string;
    value: string;
    image: string | null;
    correctAnswer: boolean;
  }>;
}

// Định nghĩa interface cho dữ liệu đầu vào (rawData)
interface RawExamData {
  examId: string;
  questions: Question[];
  progress?: string; // Thêm trường optional từ response mới
}

// Định nghĩa interface cho dữ liệu đầu ra
interface FormattedExamData {
  examId: string;
  level: string;
  moduleName: string;
  questions: Array<{
    questionId: string;
    questionContext: string; // Thêm trường mới
    questionTitle: string; // Chỉ chứa phần sau \n cuối cùng
    questionImage: string | null;
    questionWhenRight?: string | null;
    questionType: string;
    questionDomain: string;
    answers: Array<{
      answerId: string;
      value: string;
      image: string | null;
      correctAnswer: boolean;
    }>;
  }>;
}

// Hàm tách questionTitle thành questionContext và questionTitle
const splitQuestionTitle = (
  title: string
): { questionContext: string; questionTitle: string } => {
  const lastNewlineIndex = title.lastIndexOf("\n");
  if (lastNewlineIndex === -1) {
    return {
      questionContext: "",
      questionTitle: title,
    };
  }
  return {
    questionContext: title.substring(0, lastNewlineIndex),
    questionTitle: title.substring(lastNewlineIndex + 1),
  };
};

// Hàm formatExamData với TypeScript
export const formatExamData = (rawData: RawExamData): FormattedExamData => {
  if (!rawData || !rawData.examId || !rawData.questions) {
    throw new Error("Invalid rawData: examId or questions missing");
  }

  const examId = rawData.examId;
  const level = rawData.questions[0]?.level || "Unknown";
  const moduleNames = [
    ...new Set(rawData.questions.map((q) => q.questionModule)),
  ];
  if (moduleNames.length > 1) {
    throw new Error(
      `Multiple module names detected: ${moduleNames.join(
        ", "
      )}. Expected a single module name.`
    );
  }
  const moduleName = moduleNames[0];

  const questions = rawData.questions.map((q) => {
    const { level, questionModule, questionTitle, ...rest } = q;
    const { questionContext, questionTitle: newTitle } =
      splitQuestionTitle(questionTitle);
    return {
      ...rest,
      questionContext,
      questionTitle: newTitle,
    };
  });

  return {
    examId,
    level,
    moduleName,
    questions,
  };
};
