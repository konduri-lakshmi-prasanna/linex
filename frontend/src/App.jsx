
import { Routes, Route, Navigate, useNavigate } from 'react-router-dom';
import Login from './pages/Login';
import Register from './pages/Register';
import BusinessRegister from './pages/BusinessRegister';

import OwnerDashboard from './pages/OwnerDashboard';
import CustomerDashboard from './pages/CustomerDashboard';
import AdminDashboard from './pages/AdminDashboard';
function ProtectedRoute({ children, allowedRole }) {

    const token = localStorage.getItem('linex_token');

    const user = JSON.parse(
        localStorage.getItem('linex_user') || 'null'
    );

    if (!token || !user) {
        return <Navigate to="/login" replace />;
    }

    if (allowedRole && user.role !== allowedRole) {
        return <Navigate to="/unauthorized" replace />;
    }

    return children;
}

function DashboardPlaceholder({ title }) {

    const navigate = useNavigate();

    const user = JSON.parse(
        localStorage.getItem('linex_user') || 'null'
    );

    const handleLogout = () => {
        localStorage.removeItem('linex_token');
        localStorage.removeItem('linex_user');
        navigate('/login');
    };

    return (
        <div style={{ padding: '40px' }}>
            <h1>LINEX.</h1>
            <h2>{title}</h2>
            <p>Welcome, {user?.name}</p>
            <p>Email: {user?.email}</p>
            <p>Role: {user?.role}</p>
            <button onClick={handleLogout}>Logout</button>
        </div>
    );
}

function App() {

    return (
        <Routes>

            <Route
                path="/"
                element={<Navigate to="/login" replace />}
            />

            <Route
                path="/login"
                element={<Login />}
            />

            <Route
                path="/register"
                element={<Register />}
            />

            {/* Public organisation registration */}
            <Route
                path="/register/business"
                element={<BusinessRegister />}
            />

            <Route
                path="/customer"
                element={
                    <ProtectedRoute allowedRole="CUSTOMER">
                        <CustomerDashboard />
                    </ProtectedRoute>
                }
            />

            <Route
                path="/owner"
                element={
                    <ProtectedRoute allowedRole="BUSINESS_OWNER">
                        <OwnerDashboard />
                    </ProtectedRoute>
                }
            />

            <Route
                path="/staff"
                element={
                    <ProtectedRoute allowedRole="STAFF">
                        <DashboardPlaceholder title="Staff Dashboard" />
                    </ProtectedRoute>
                }
            />

			<Route
			    path="/admin"
			    element={
			        <ProtectedRoute allowedRole="SUPER_ADMIN">
			            <AdminDashboard />
			        </ProtectedRoute>
			    }
			/>

            <Route
                path="/unauthorized"
                element={<h1>You are not authorized to access this page.</h1>}
            />

            <Route
                path="*"
                element={<Navigate to="/login" replace />}
            />

        </Routes>
    );
}

export default App;
