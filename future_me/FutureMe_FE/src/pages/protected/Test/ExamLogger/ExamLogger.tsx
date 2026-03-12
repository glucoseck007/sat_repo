// import { API,graphqlOperation } from "@aws-amplify/api-graphql";
// import { useEffect, useState } from "react";
// // import { API } from "@aws-amplify/api";

// const logExamAction = `
//   mutation LogExamAction(
//     $id: ID!
//     $accountId: String!
//     $examId: String!
//     $action: ActionInput!
//     $progress: ProgressInput
//     $remainingTime: Int
//     $isCompleted: Boolean
//   ) {
//     logExamAction(
//       id: $id
//       accountId: $accountId
//       examId: $examId
//       action: $action
//       progress: $progress
//       remainingTime: $remainingTime
//       isCompleted: $isCompleted
//     ) {
//       id
//       actions {
//         type
//         timestamp
//       }
//       progress {
//         questionId
//         answerChosen
//       }
//       remainingTime
//       isCompleted
//     }
//   }
// `;

// interface ExamLoggerProps {
//   examId: string;
//   accountId: string;
//   startingTime: string;
// }

// const ExamLogger = ({ examId, accountId, startingTime }: ExamLoggerProps) => {
//   const [logId] = useState(() => `${accountId}-${examId}-${Date.now()}`);
//   const [remainingTime, setRemainingTime] = useState(3600); // Example: 1 hour

//   const logAction = async (actionType: string) => {
//     const timestamp = new Date().toISOString();
//     await API.graphql(
//       graphqlOperation(logExamAction, {
//         id: logId,
//         accountId,
//         examId,
//         action: { type: actionType, timestamp },
//         remainingTime,
//       })
//     );
//   };

//   const logProgress = async (questionId: string, answerChosen: string) => {
//     await API.graphql(
//       graphqlOperation(logExamAction, {
//         id: logId,
//         accountId,
//         examId,
//         progress: { questionId, answerChosen },
//         remainingTime,
//       })
//     );
//   };

//   const handleMouseClick = (event: MouseEvent) => {
//     logAction("click");
//   };

//   useEffect(() => {
//     window.addEventListener("click", handleMouseClick);

//     const timer = setInterval(() => {
//       setRemainingTime((prev) => {
//         const newTime = prev - 1;
//         if (newTime % 60 === 0) {
//           logAction("auto-save");
//         }
//         return newTime;
//       });
//     }, 1000);

//     return () => {
//       window.removeEventListener("click", handleMouseClick);
//       clearInterval(timer);
//       logAction("exam-end");
//     };
//   }, []);

//   return null;
// };

// export default ExamLogger;
