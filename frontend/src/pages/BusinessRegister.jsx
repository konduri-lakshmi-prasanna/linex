
import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Building2, ArrowRight, Eye, EyeOff } from 'lucide-react';

import api from '../services/api';
import './BusinessRegister.css';

function BusinessRegister() {

    const navigate = useNavigate();

    const [form, setForm] = useState({
        businessName: '',
        category: 'HOSPITAL',
        address: '',
        city: '',
        state: '',
        pincode: '',
        contactNumber: '',
        branchName: '',
        ownerName: '',
        ownerEmail: '',
        ownerMobile: '',
        ownerPassword: ''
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

    const handleSubmit = async (e) => {

        e.preventDefault();

        setError('');
        setSuccess('');
        setLoading(true);

        try {

            const response = await api.post(
                '/businesses/register',
                form
            );

            setSuccess(
                `${response.data.businessName} registered successfully. Awaiting Super Admin approval.`
            );

            setTimeout(() => {
                navigate('/login', { replace: true });
            }, 2500);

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

        <div className="business-register-page">

            <div className="business-register-card">

                <Link to="/login" className="business-back">
                    ← Back to Login
                </Link>

                <div className="business-register-heading">

                    <div className="business-icon">
                        <Building2 size={28} />
                    </div>

                    <span>LINEX BUSINESS PORTAL</span>

                    <h1>Register Your Organisation</h1>

                    <p>
                        Register your hospital, bank or service centre
                        and create its first administrator account.
                    </p>

                </div>

                <form onSubmit={handleSubmit}>

                    <h3>Organisation Details</h3>

                    <div className="business-form-group">
                        <label>Business Name</label>

                        <input
                            name="businessName"
                            value={form.businessName}
                            onChange={handleChange}
                            placeholder="Enter organisation name"
                            maxLength={150}
                            required
                        />
                    </div>

                    <div className="business-form-group">
                        <label>Business Category</label>

                        <select
                            name="category"
                            value={form.category}
                            onChange={handleChange}
                            required
                        >
                            <option value="HOSPITAL">Hospital</option>
                            <option value="BANK">Bank</option>
                            <option value="SERVICE_CENTRE">
                                Service Centre
                            </option>
                        </select>
                    </div>

                    <div className="business-form-group">
                        <label>Address</label>

                        <input
                            name="address"
                            value={form.address}
                            onChange={handleChange}
                            placeholder="Organisation address"
                            maxLength={255}
                            required
                        />
                    </div>

                    <div className="business-form-grid">

                        <div className="business-form-group">
                            <label>City</label>
                            <input
                                name="city"
                                value={form.city}
                                onChange={handleChange}
                                required
                            />
                        </div>

                        <div className="business-form-group">
                            <label>State</label>
                            <input
                                name="state"
                                value={form.state}
                                onChange={handleChange}
                                required
                            />
                        </div>

                    </div>

                    <div className="business-form-grid">

                        <div className="business-form-group">
                            <label>PIN Code</label>

                            <input
                                name="pincode"
                                value={form.pincode}
                                onChange={handleChange}
                                pattern="[0-9]{6}"
                                maxLength={6}
                                required
                            />
                        </div>

                        <div className="business-form-group">
                            <label>Contact Number</label>

                            <input
                                name="contactNumber"
                                type="tel"
                                value={form.contactNumber}
                                onChange={handleChange}
                                pattern="[0-9]{10}"
                                maxLength={10}
                                required
                            />
                        </div>

                    </div>

                    <hr />

                    <h3>First Branch Details</h3>

                    <div className="business-form-group">
                        <label>First Branch Name</label>

                        <input
                            name="branchName"
                            value={form.branchName}
                            onChange={handleChange}
                            placeholder="Example: Kochi Main Branch"
                            required
                        />
                    </div>

                    <p>
                        The first branch will use the organisation's
                        address and contact details entered above.
                    </p>

                    <hr />

                    <h3>Owner / Administrator Account</h3>

                    <div className="business-form-group">
                        <label>Owner Name</label>

                        <input
                            name="ownerName"
                            value={form.ownerName}
                            onChange={handleChange}
                            required
                        />
                    </div>

                    <div className="business-form-group">
                        <label>Owner Email</label>

                        <input
                            name="ownerEmail"
                            type="email"
                            value={form.ownerEmail}
                            onChange={handleChange}
                            required
                        />
                    </div>

                    <div className="business-form-group">
                        <label>Owner Mobile Number</label>

                        <input
                            name="ownerMobile"
                            type="tel"
                            value={form.ownerMobile}
                            onChange={handleChange}
                            pattern="[0-9]{10}"
                            maxLength={10}
                            required
                        />
                    </div>

                    <div className="business-form-group">
                        <label>Password</label>

                        <div className="business-password-wrapper">

                            <input
                                name="ownerPassword"
                                type={showPassword ? 'text' : 'password'}
                                value={form.ownerPassword}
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
                        <div className="business-error">
                            {error}
                        </div>
                    )}

                    {success && (
                        <div className="business-success">
                            {success}
                        </div>
                    )}

                    <button
                        type="submit"
                        className="business-submit"
                        disabled={loading}
                    >
                        {loading
                            ? 'Registering Organisation...'
                            : 'Register Organisation'}

                        {!loading && <ArrowRight size={18} />}
                    </button>

                </form>

                <p className="business-note">
                    Your organisation will remain pending until approved
                    by the LINEX Super Admin.
                </p>

                <p>
                    Already registered? <Link to="/login">Login</Link>
                </p>

            </div>

        </div>
    );
}

export default BusinessRegister;
