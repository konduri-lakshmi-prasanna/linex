import { Link } from 'react-router-dom';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Eye, EyeOff, ArrowRight, ShieldCheck, Clock, Users } from 'lucide-react';
import api from '../services/api';
import './Login.css';

function Login() {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [showPassword, setShowPassword] = useState(false);
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);

    const navigate = useNavigate();

    const handleLogin = async (event) => {
        event.preventDefault();
        setError('');
        setLoading(true);

        try {
            const response = await api.post('/auth/login', {
                email,
                password
            });

            const data = response.data;

            localStorage.setItem('linex_token', data.token);

            const user = {
                userId: data.userId,
                name: data.name,
                email: data.email,
                role: data.role
            };

            localStorage.setItem('linex_user', JSON.stringify(user));

            switch (data.role) {
                case 'CUSTOMER':
                    navigate('/customer');
                    break;

                case 'BUSINESS_OWNER':
                    navigate('/owner');
                    break;

                case 'STAFF':
                    navigate('/staff');
                    break;

                case 'SUPER_ADMIN':
                    navigate('/admin');
                    break;

                default:
                    setError('Invalid user role.');
                    localStorage.removeItem('linex_token');
                    localStorage.removeItem('linex_user');
            }

        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Invalid email or password. Please try again.'
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="login-page">

            {/* Left branding section */}
            <section className="login-brand">
                <div className="brand-logo">
                    LINEX<span>.</span>
                </div>

                <div className="brand-content">
                    <span className="brand-tag">SMART QUEUE MANAGEMENT</span>

                    <h1>
                        Don't wait in the queue.
                        <span> Let the queue come to you.</span>
                    </h1>

                    <p>
                        A smarter way to manage waiting time.
                        Connect with hospitals, banks and service centres
                        without standing in long queues.
                    </p>

                    <div className="brand-features">
                        <div>
                            <Clock size={20} />
                            <span>Save your valuable time</span>
                        </div>

                        <div>
                            <Users size={20} />
                            <span>Manage queues effortlessly</span>
                        </div>

                        <div>
                            <ShieldCheck size={20} />
                            <span>Secure account access</span>
                        </div>
                    </div>
                </div>

                <div className="brand-footer">
                    © 2026 LINEX. Smart Queue Management.
                </div>
            </section>

            {/* Right login section */}
            <section className="login-form-section">

                <div className="login-card">

                    <div className="mobile-logo">
                        LINEX<span>.</span>
                    </div>

                    <div className="login-heading">
                        <span className="login-tag">WELCOME BACK</span>
                        <h2>Sign in to LINEX</h2>
                        <p>Enter your details to access your account.</p>
                    </div>

                    <form onSubmit={handleLogin}>

                        <div className="login-field">
                            <label htmlFor="email">Email Address</label>

                            <input
                                id="email"
                                type="email"
                                placeholder="you@example.com"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                autoComplete="username"
                                required
                            />
                        </div>

                        <div className="login-field">
                            <label htmlFor="password">Password</label>

                            <div className="password-wrapper">
                                <input
                                    id="password"
                                    type={showPassword ? 'text' : 'password'}
                                    placeholder="Enter your password"
                                    value={password}
                                    onChange={(e) => setPassword(e.target.value)}
                                    autoComplete="current-password"
                                    required
                                />

                                <button
                                    type="button"
                                    className="password-toggle"
                                    onClick={() => setShowPassword(!showPassword)}
                                    aria-label={showPassword ? 'Hide password' : 'Show password'}
                                >
                                    {showPassword
                                        ? <EyeOff size={19} />
                                        : <Eye size={19} />
                                    }
                                </button>
                            </div>
                        </div>

                        {error && (
                            <div className="login-error">
                                {error}
                            </div>
                        )}

                        <button
                            type="submit"
                            className="login-submit"
                            disabled={loading}
                        >
                            {loading ? 'Signing in...' : 'Sign In'}
                            {!loading && <ArrowRight size={19} />}
                        </button>

                    </form>
					<p className="register-login-link">
					    Don't have an account?{' '}
					    <Link to="/register">Customer Registration</Link>
					</p>

					<p className="register-login-link">
					    Are you a hospital, bank or service centre?{' '}
					    <Link to="/register/business">Register Your Business</Link>
					</p>

                    <div className="login-security">
                        <ShieldCheck size={16} />
                        <span>Your account is protected with secure authentication.</span>
                    </div>

                </div>

            </section>
        </div>
    );
}

export default Login;
