
import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';

import { UserRound, ArrowRight, Eye, EyeOff } from 'lucide-react';

import api from '../services/api';
import './Register.css';

function Register() {

    const navigate = useNavigate();

    const [form, setForm] = useState({
        name: '',
        email: '',
        mobile: '',
        password: ''
    });

    const [showPassword, setShowPassword] = useState(false);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');

    const handleChange = (e) => {
        setForm({
            ...form,
            [e.target.name]: e.target.value
        });
    };

    const handleRegister = async (e) => {

        e.preventDefault();

        setError('');
        setSuccess('');
        setLoading(true);

        try {

            await api.post('/users/register', {
                name: form.name.trim(),
                email: form.email.trim(),
                mobile: form.mobile.trim(),
                password: form.password
            });

            setSuccess(
                'Customer account created successfully!'
            );

            setTimeout(() => {
                navigate('/login', { replace: true });
            }, 1200);

        } catch (err) {

            setError(
                err.response?.data?.message ||
                'Registration failed. Please check your details.'
            );

        } finally {
            setLoading(false);
        }
    };

    return (

        <div className="register-page">

            <section className="register-brand">

                <div className="register-logo">
                    LINEX<span>.</span>
                </div>

                <div className="register-brand-content">

                    <span className="register-tag">
                        CUSTOMER PORTAL
                    </span>

                    <h1>
                        Your time matters.
                        <span> Join LINEX.</span>
                    </h1>

                    <p>
                        Find hospitals, banks and service centres.
                        Join queues remotely and save your valuable time.
                    </p>

                </div>

                <div className="register-footer">
                    © 2026 LINEX. Smart Queue Management.
                </div>

            </section>

            <section className="register-form-section">

                <div className="register-card">

                    <Link to="/login" className="register-back">
                        ← Back to Login
                    </Link>

                    <span className="register-tag">
                        CUSTOMER REGISTRATION
                    </span>

                    <h2>Create Customer Account</h2>

                    <p className="register-subtitle">
                        Enter your details to get started.
                    </p>

                    <form onSubmit={handleRegister}>

                        <div className="register-field">
                            <label>Full Name</label>

                            <input
                                name="name"
                                type="text"
                                placeholder="Enter your full name"
                                value={form.name}
                                onChange={handleChange}
                                maxLength={100}
                                required
                            />
                        </div>

                        <div className="register-field">
                            <label>Email Address</label>

                            <input
                                name="email"
                                type="email"
                                placeholder="you@example.com"
                                value={form.email}
                                onChange={handleChange}
                                required
                            />
                        </div>

                        <div className="register-field">
                            <label>Mobile Number</label>

                            <input
                                name="mobile"
                                type="tel"
                                placeholder="10-digit mobile number"
                                value={form.mobile}
                                onChange={handleChange}
                                maxLength={10}
                                pattern="[0-9]{10}"
                                required
                            />
                        </div>

                        <div className="register-field">
                            <label>Password</label>

                            <div className="register-password">

                                <input
                                    name="password"
                                    type={showPassword ? 'text' : 'password'}
                                    placeholder="Minimum 8 characters"
                                    value={form.password}
                                    onChange={handleChange}
                                    minLength={8}
                                    required
                                />

                                <button
                                    type="button"
                                    onClick={() => setShowPassword(!showPassword)}
                                >
                                    {showPassword
                                        ? <EyeOff size={18} />
                                        : <Eye size={18} />
                                    }
                                </button>

                            </div>
                        </div>

                        {error && (
                            <div className="register-error">
                                {error}
                            </div>
                        )}

                        {success && (
                            <div className="register-success">
                                {success}
                            </div>
                        )}

                        <button
                            type="submit"
                            className="register-submit"
                            disabled={loading}
                        >
                            {loading ? 'Creating Account...' : 'Create Customer Account'}
                            {!loading && <ArrowRight size={18} />}
                        </button>

                    </form>

                    <p className="register-login-link">
                        Already have an account?{' '}
                        <Link to="/login">Sign in</Link>
                    </p>

                    <p className="register-login-link">
                        Are you a hospital, bank or service centre?{' '}
                        <Link to="/register/business">
                            Register Your Business
                        </Link>
                    </p>

                </div>

            </section>

        </div>
    );
}

export default Register;
