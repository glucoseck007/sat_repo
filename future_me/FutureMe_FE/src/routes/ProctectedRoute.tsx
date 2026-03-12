import React from "react";
import { Navigate, Outlet } from "react-router-dom";
import { useAppSelector } from "../redux/hooks"; // Điều chỉnh đường dẫn cho phù hợp

interface ProtectedRouteProps {
    allowedRoles?: string[];
    children?: React.ReactNode;
}

const ProtectedRoute: React.FC<ProtectedRouteProps> = ({ allowedRoles, children }) => {
    const { user } = useAppSelector((state) => state.auth);

    // Nếu người dùng chưa đăng nhập
    if (!user) {
        return <Navigate to="/login" replace />;
    }

    // Nếu có cấu hình kiểm tra role và role của user không có trong danh sách cho phép
    if (allowedRoles && allowedRoles.length > 0) {
        // Giả sử user.role là một mảng string, ví dụ: ["admin", "teacher"]
        if (!allowedRoles.includes(user.role)) {
            return <Navigate to="/login" replace />;
        }
    }

    return children ? <>{children}</> : <Outlet />;
};

export default ProtectedRoute;
