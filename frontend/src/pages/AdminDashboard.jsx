
import { useEffect, useState, useCallback } from 'react';
import {
    Building2,
    Hospital,
    Landmark,
    Wrench,
    Clock,
    CheckCircle,
    XCircle,
    RefreshCw,
    LogOut,
    ShieldCheck,
    MapPin,
    Phone
} from 'lucide-react';

import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import './AdminDashboard.css';

function AdminDashboard() {

    const navigate = useNavigate();

    const [businesses, setBusinesses] = useState([]);
    const [loading, setLoading] = useState(true);
    const [processingId, setProcessingId] = useState(null);
    const [error, setError] = useState('');
    const [message, setMessage] = useState('');

    const loadPendingBusinesses = useCallback(async () => {
        try {
            setLoading(true);
            setError('');

            const response = await api.get('/admin/businesses/pending');

            setBusinesses(
                Array.isArray(response.data) ? response.data : []
            );

        } catch (err) {
            console.error('Failed to load pending businesses:', err);

            setError(
                err.response?.data?.message ||
                'Unable to load pending businesses. Check your admin access.'
            );

        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        loadPendingBusinesses();
    }, [loadPendingBusinesses]);

    const handleBusinessAction = async (businessId, action) => {

        const actionLabel =
            action === 'approve' ? 'approve' : 'reject';

        const confirmed = window.confirm(
            `Are you sure you want to ${actionLabel} this business?`
        );

        if (!confirmed) return;

        try {
            setProcessingId(businessId);
            setError('');
            setMessage('');

            const response = await api.patch(
                `/admin/businesses/${businessId}/${action}`
            );

            setBusinesses(previous =>
                previous.filter(business => business.id !== businessId)
            );

            setMessage(
                response.data?.businessName
                    ? `${response.data.businessName} ${action}d successfully.`
                    : `Business ${action}d successfully.`
            );

        } catch (err) {
            console.error(`Business ${action} failed:`, err);

            setError(
                err.response?.data?.message ||
                `Unable to ${actionLabel} this business.`
            );

        } finally {
            setProcessingId(null);
        }
    };

    const handleLogout = () => {
        localStorage.removeItem('linex_token');
        localStorage.removeItem('linex_user');
        navigate('/login');
    };

    const getCategoryIcon = (category) => {
        switch (category) {
            case 'HOSPITAL':
                return <Hospital />;

            case 'BANK':
                return <Landmark />;

            case 'SERVICE_CENTRE':
                return <Wrench />;

            default:
                return <Building2 />;
        }
    };

    const formatCategory = (category) => {
        if (!category) return 'Business';

        return category
            .replaceAll('_', ' ')
            .toLowerCase()
            .replace(/\b\w/g, char => char.toUpperCase());
    };

    const formatDate = (date) => {
        if (!date) return 'Not available';

        return new Date(date).toLocaleString('en-IN', {
            dateStyle: 'medium',
            timeStyle: 'short'
        });
    };

    return (
        <div className="admin-page">

            <header className="admin-header">

                <div className="admin-brand">
                    <div className="admin-logo">
                        <ShieldCheck size={27} />
                    </div>

                    <div>
                        <h1>LINEX<span>.</span></h1>
                        <p>SUPER ADMIN PANEL</p>
                    </div>
                </div>

                <button
                    className="admin-logout"
                    onClick={handleLogout}
                >
                    <LogOut size={17} />
                    Logout
                </button>

            </header>

            <main className="admin-main">

                <section className="admin-welcome">
                    <div>
                        <p className="admin-eyebrow">
                            ADMINISTRATION
                        </p>

                        <h2>Business Management</h2>

                        <p>
                            Review and manage organisations registering
                            on the LINEX platform.
                        </p>
                    </div>

                    <div className="admin-welcome-icon">
                        <ShieldCheck size={42} />
                    </div>
                </section>

                <section className="admin-stats">

                    <div className="admin-stat-card">
                        <div className="stat-icon pending-icon">
                            <Clock />
                        </div>

                        <div>
                            <p>Pending Approvals</p>
                            <h3>{businesses.length}</h3>
                        </div>
                    </div>

                    <div className="admin-stat-card">
                        <div className="stat-icon total-icon">
                            <Building2 />
                        </div>

                        <div>
                            <p>Requests Awaiting Review</p>
                            <h3>{businesses.length}</h3>
                        </div>
                    </div>

                </section>

                <section className="admin-business-section">

                    <div className="admin-section-heading">

                        <div>
                            <h2>Pending Registrations</h2>
                            <p>
                                Review each organisation before
                                allowing it onto LINEX.
                            </p>
                        </div>

                        <button
                            className="admin-refresh"
                            onClick={loadPendingBusinesses}
                            disabled={loading}
                        >
                            <RefreshCw
                                size={17}
                                className={loading ? 'spinning' : ''}
                            />
                            Refresh
                        </button>

                    </div>

                    {message && (
                        <div className="admin-message success-message">
                            <CheckCircle size={18} />
                            {message}
                        </div>
                    )}

                    {error && (
                        <div className="admin-message error-message">
                            <XCircle size={18} />
                            {error}
                        </div>
                    )}

                    {loading ? (

                        <div className="admin-empty">
                            <RefreshCw className="spinning" size={30} />
                            <p>Loading business registrations...</p>
                        </div>

                    ) : businesses.length === 0 ? (

                        <div className="admin-empty">
                            <CheckCircle size={42} />
                            <h3>No pending registrations</h3>
                            <p>
                                All currently retrieved business
                                registrations have been reviewed.
                            </p>
                        </div>

                    ) : (

                        <div className="admin-business-list">

                            {businesses.map(business => (

                                <article
                                    className="admin-business-card"
                                    key={business.id}
                                >

                                    <div className="business-card-top">

                                        <div className="business-category-icon">
                                            {getCategoryIcon(business.category)}
                                        </div>

                                        <div className="business-title">
                                            <h3>{business.businessName}</h3>

                                            <span>
                                                {formatCategory(business.category)}
                                            </span>
                                        </div>

                                        <span className="pending-badge">
                                            PENDING
                                        </span>

                                    </div>

                                    <div className="business-details">

                                        <div>
                                            <MapPin size={16} />
                                            <span>
                                                {[
                                                    business.address,
                                                    business.city,
                                                    business.state,
                                                    business.pincode
                                                ]
                                                    .filter(Boolean)
                                                    .join(', ') || 'Address unavailable'}
                                            </span>
                                        </div>

                                        <div>
                                            <Phone size={16} />
                                            <span>
                                                {business.contactNumber ||
                                                    'Contact unavailable'}
                                            </span>
                                        </div>

                                        <div>
                                            <Clock size={16} />
                                            <span>
                                                Registered: {formatDate(business.createdAt)}
                                            </span>
                                        </div>

                                    </div>

                                    <div className="business-card-actions">

                                        <button
                                            className="reject-button"
                                            disabled={processingId !== null}
                                            onClick={() =>
                                                handleBusinessAction(
                                                    business.id,
                                                    'reject'
                                                )
                                            }
                                        >
                                            <XCircle size={17} />
                                            Reject
                                        </button>

                                        <button
                                            className="approve-button"
                                            disabled={processingId !== null}
                                            onClick={() =>
                                                handleBusinessAction(
                                                    business.id,
                                                    'approve'
                                                )
                                            }
                                        >
                                            <CheckCircle size={17} />
                                            {processingId === business.id
                                                ? 'Processing...'
                                                : 'Approve'}
                                        </button>

                                    </div>

                                </article>

                            ))}

                        </div>

                    )}

                </section>

            </main>

        </div>
    );
}

export default AdminDashboard;
