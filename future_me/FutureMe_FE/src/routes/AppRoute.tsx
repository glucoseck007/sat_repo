import { Route, Routes } from "react-router-dom";
import ExplainMe from "../pages/protected/ExplainMe/ExplainMe";
import ProtectedLayouts from "../layouts/defaultLayout/defaultLayout";
import AuthLayouts from "../layouts/authLauoyts/AuthLayouts";
import LoginPage from "../pages/auth/Login/LoginPage";
import RegisterPage from "../pages/auth/Register/RegisterPage";
import Home from "../pages/landing/Home";
import GoogleCallbackPage from "../pages/auth/Login/GoogleCallBackPage";
import TestLayouts from "../layouts/contentLayouts/contentLayout";
import Blog from "../pages/protected/Blog/Blog";
import TestScreen from "../pages/protected/Test/Testing/Test";
import ExamList from "../pages/protected/Exam/ExamList";
import AddExamByForms from "../pages/protected/Exam/AddExamByForms/AddExamByForms";
import TestList from "../pages/protected/Test/TestList/testList";
import QuestionBank from "../pages/protected/QuestionBank/QuestionBank";
import AddExamNormal from "../pages/protected/Exam/AddExam/addExam";
import ViewForm from "../pages/protected/Exam/ViewExam/viewExam";
import NotFound from "../pages/exception/notFound/NotFound";
import ResetPasswordPage from "../pages/auth/ResetPassword/resetPassword";
import ForgotPasswordPage from "../pages/auth/ForgotPassword/forgotPassword";
import UserProfilePage from "../pages/protected/TestScreen/TestScreen";
import TestResultScreen from "../pages/protected/Test/Result/Result";
import VerifyAccount from "../pages/auth/VerifyAccount/verifyAccount";

const AppRoute: React.FC = () => {
  return (
    <Routes>
      {/* Auth Routes */}
      <Route element={<AuthLayouts />}>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/google-callback" element={<GoogleCallbackPage />} />
        <Route path="/reset-password" element={<ResetPasswordPage />} />
        <Route path="/forgot-password" element={<ForgotPasswordPage />} />
        <Route path="/verify-account" element={<VerifyAccount />} />
      </Route>

      {/* Protected Routes */}
      <Route element={<ProtectedLayouts />}>
        <Route path="/" element={<Home />} />
        <Route path="/explain-me" element={<ExplainMe />} />
        <Route path="/blog" element={<Blog />} />
        <Route path="/exam-list" element={<ExamList />} />
        <Route path="/question-bank" element={<QuestionBank />} />
        <Route path="/exam" element={<ExamList />} />
        <Route path="/exam/add-by-drive/:id" element={<AddExamByForms />} />
        <Route path="/exam/add-by-forms" element={<AddExamNormal />} />
        <Route path="/exam/view/:id" element={<ViewForm />} />
        <Route path="/tests/" element={<TestList />} />
        <Route path="/test/result/:id" element={<TestResultScreen />} />
        <Route path="/profile/:id" element={<UserProfilePage />} />
      </Route>

      {/* Test Routes */}
      <Route element={<TestLayouts />}>
        <Route path="/test" element={<TestScreen />} />
      </Route>

      {/* 404 Route */}
      <Route path="*" element={<NotFound />} />
    </Routes>
  );
};

export default AppRoute;
