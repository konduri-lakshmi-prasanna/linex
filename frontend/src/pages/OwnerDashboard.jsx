
import { useEffect, useState, useCallback } from 'react';
import { useNavigate, Link } from 'react-router-dom';

import {
    LayoutDashboard,
    ClipboardList,
    Users,
    Building2,
    Settings,
    LogOut,
    Bell,
    RefreshCw,
    PhoneCall,
    Play,
    CheckCircle
} from 'lucide-react';

import api from '../services/api';

function OwnerDashboard() {

    const navigate = useNavigate();
    const BUSINESS_ID = 1;

    const [queue, setQueue] = useState([]);
    const [loading, setLoading] = useState(true);
    const [actionLoading, setActionLoading] = useState(false);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');

    const user = JSON.parse(
        localStorage.getItem('linex_user') || 'null'
    );

    // Fetch active queue entries
    const loadQueue = useCallback(async () => {
        try {
            setError('');

            const response = await api.get(
                `/businesses/${BUSINESS_ID}/queue/active`
            );

            setQueue(response.data);

        } catch (err) {
            console.error('Queue loading error:', err);

            setError(
                err.response?.data?.message ||
                'Unable to load queue.'
            );
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        loadQueue();
    }, [loadQueue]);

    // Call next waiting customer
    const handleCallNext = async () => {
        try {
            setActionLoading(true);
            setError('');
            setSuccess('');

            await api.post(
                `/businesses/${BUSINESS_ID}/queue/call-next`
            );

            setSuccess('Next customer called successfully.');
            await loadQueue();

        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to call next customer.'
            );
        } finally {
            setActionLoading(false);
        }
    };

    // Start service
    const handleStart = async (entryId) => {
        try {
            setActionLoading(true);
            setError('');
            setSuccess('');

            await api.patch(
                `/businesses/${BUSINESS_ID}/queue/${entryId}/start`
            );

            setSuccess('Customer service started.');
            await loadQueue();

        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to start service.'
            );
        } finally {
            setActionLoading(false);
        }
    };

    // Complete service
    const handleComplete = async (entryId) => {
        try {
            setActionLoading(true);
            setError('');
            setSuccess('');

            await api.patch(
                `/businesses/${BUSINESS_ID}/queue/${entryId}/complete`
            );

            setSuccess('Service completed successfully.');
            await loadQueue();

        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to complete service.'
            );
        } finally {
            setActionLoading(false);
        }
    };

    // Logout
    const handleLogout = () => {
        localStorage.removeItem('linex_token');
        localStorage.removeItem('linex_user');
        navigate('/login');
    };

    // Dashboard statistics
    const waitingCount = queue.filter(
        item => item.status === 'WAITING'
    ).length;

    const calledCount = queue.filter(
        item => item.status === 'CALLED'
    ).length;

    const servingCount = queue.filter(
        item => item.status === 'IN_SERVICE'
    ).length;

    const getStatusClass = (status) => {
        return `status ${status.toLowerCase()}`;
    };

    return (
        <div className="dashboard">

            {/* Sidebar */}
            <aside className="sidebar">

                <div className="logo">
                    LIN<span>EX.</span>
                </div>

                <p className="nav-label">MAIN MENU</p>

                <button className="nav-item active">
                    <LayoutDashboard size={18} />
                    Dashboard
                </button>

                <button className="nav-item">
                    <ClipboardList size={18} />
                    Queue Management
                </button>

                <button className="nav-item">
                    <Users size={18} />
                    Customers
                </button>

                <button className="nav-item">
                    <Building2 size={18} />
                    Branches
                </button>

                <button className="nav-item">
                    <Settings size={18} />
                    Settings
                </button>

                <div className="sidebar-bottom">
                    <button
                        className="nav-item"
                        onClick={handleLogout}
                    >
                        <LogOut size={18} />
                        Logout
                    </button>
                </div>

            </aside>

            {/* Main content */}
            <main className="main-content">

                <header className="topbar">

                    <div>
                        <h1 className="page-title">
                            Dashboard
                        </h1>

                        <p className="page-subtitle">
                            Manage your queue operations.
                        </p>
                    </div>

                    <div className="profile">

                        <Bell size={19} color="#aaa" />

                        <div className="avatar">
                            {user?.name?.charAt(0) || 'O'}
                        </div>

                        <div className="profile-info">
                            <p className="profile-name">
                                {user?.name || 'Business Owner'}
                            </p>

                            <p className="profile-role">
                                Business Owner
                            </p>
                        </div>

                    </div>

                </header>

                {/* Welcome section */}
                <section className="welcome">

                    <h2>
                        Welcome back, {user?.name || 'Owner'}!
                    </h2>

                    <p>
                        Monitor your customers and keep your queue moving.
                    </p>

                </section>

                {/* Messages */}
                {error && (
                    <p className="error-message">
                        {error}
                    </p>
                )}

                {success && (
                    <p className="success-message">
                        {success}
                    </p>
                )}

                {/* Statistics */}
                <section className="stats-grid">

                    <div className="stat-card">
                        <p className="stat-label">
                            Waiting Customers
                        </p>
                        <h2 className="stat-value">
                            {waitingCount}
                        </h2>
                        <p className="stat-note">
                            Waiting in queue
                        </p>
                    </div>

                    <div className="stat-card">
                        <p className="stat-label">
                            Called Customers
                        </p>
                        <h2 className="stat-value">
                            {calledCount}
                        </h2>
                        <p className="stat-note">
                            Awaiting service
                        </p>
                    </div>

                    <div className="stat-card">
                        <p className="stat-label">
                            Currently Serving
                        </p>
                        <h2 className="stat-value">
                            {servingCount}
                        </h2>
                        <p className="stat-note">
                            Service in progress
                        </p>
                    </div>

                    <div className="stat-card">
                        <p className="stat-label">
                            Active Queue
                        </p>
                        <h2 className="stat-value">
                            {queue.length}
                        </h2>
                        <p className="stat-note">
                            Total active customers
                        </p>
                    </div>

                </section>

                {/* Queue management */}
                <section>

                    <div className="section-heading">

                        <h3>Queue Management</h3>

                        <div style={{
                            display: 'flex',
                            gap: '10px',
                            flexWrap: 'wrap'
                        }}>

                            {/* New Register Business link */}
                            <Link
                                to="/register/business"
                                className="primary-btn"
                                style={{
                                    display: 'inline-flex',
                                    alignItems: 'center',
                                    gap: '8px',
                                    textDecoration: 'none'
                                }}
                            >
                                <Building2 size={15} />
                                Register New Business
                            </Link>

                            <button
                                className="primary-btn"
                                onClick={loadQueue}
                                disabled={loading || actionLoading}
                            >
                                <RefreshCw size={15} />
                                Refresh
                            </button>

                            <button
                                className="primary-btn"
                                onClick={handleCallNext}
                                disabled={
                                    actionLoading ||
                                    loading ||
                                    waitingCount === 0
                                }
                            >
                                <PhoneCall size={15} />
                                Call Next
                            </button>

                        </div>

                    </div>

                    <div className="queue-panel">

                        <table>

                            <thead>
                                <tr>
                                    <th>Token</th>
                                    <th>Customer</th>
                                    <th>Joined At</th>
                                    <th>Status</th>
                                    <th>Estimated Wait</th>
                                    <th>Action</th>
                                </tr>
                            </thead>

                            <tbody>

                                {loading ? (

                                    <tr>
                                        <td colSpan="6">
                                            Loading queue...
                                        </td>
                                    </tr>

                                ) : queue.length === 0 ? (

                                    <tr>
                                        <td colSpan="6">
                                            No active customers.
                                        </td>
                                    </tr>

                                ) : (

                                    queue.map((entry) => (

                                        <tr key={entry.id}>

                                            <td>
                                                {entry.tokenNumber}
                                            </td>

                                            <td>
                                                {entry.customerName}
                                            </td>

                                            <td>
                                                {entry.joinedAt
                                                    ? new Date(entry.joinedAt)
                                                        .toLocaleTimeString()
                                                    : '-'}
                                            </td>

                                            <td>
                                                <span className={
                                                    getStatusClass(entry.status)
                                                }>
                                                    {entry.status}
                                                </span>
                                            </td>

                                            <td>
                                                {entry.estimatedWaitMinutes ?? 0} min
                                            </td>

                                            <td>

                                                {entry.status === 'WAITING' && (
                                                    <span>Waiting for call</span>
                                                )}

                                                {entry.status === 'CALLED' && (
                                                    <button
                                                        className="primary-btn"
                                                        disabled={actionLoading}
                                                        onClick={() =>
                                                            handleStart(entry.id)
                                                        }
                                                    >
                                                        <Play size={14} />
                                                        Start
                                                    </button>
                                                )}

                                                {entry.status === 'IN_SERVICE' && (
                                                    <button
                                                        className="primary-btn"
                                                        disabled={actionLoading}
                                                        onClick={() =>
                                                            handleComplete(entry.id)
                                                        }
                                                    >
                                                        <CheckCircle size={14} />
                                                        Complete
                                                    </button>
                                                )}

                                            </td>

                                        </tr>

                                    ))

                                )}

                            </tbody>

                        </table>

                    </div>

                </section>

            </main>

        </div>
    );
}

export default OwnerDashboard;
