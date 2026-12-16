
import './CustomerDashboard.css';

import { useEffect, useState } from 'react';

import api from '../services/api';

import {
  Search,
  MapPin,
  Hospital,
  Landmark,
  Wrench,
  Clock,
  Ticket,
  RefreshCw
} from 'lucide-react';

// Five-minute service duration
const SERVICE_DURATION_SECONDS = 15 * 60;

// Convert seconds into MM:SS format
const formatRemainingTime = (seconds) => {
  const minutes = Math.floor(seconds / 60);
  const remainingSeconds = seconds % 60;

  return `${String(minutes).padStart(2, '0')}:${String(
    remainingSeconds
  ).padStart(2, '0')}`;
};

// Calculate remaining service time using backend timestamp
const getRemainingTime = (serviceStartedAt, now) => {
  if (!serviceStartedAt) {
    return null;
  }

  const startTime = new Date(serviceStartedAt).getTime();

  if (Number.isNaN(startTime)) {
    return null;
  }

  const elapsedSeconds = Math.floor((now - startTime) / 1000);

  return Math.max(0, SERVICE_DURATION_SECONDS - elapsedSeconds);
};

function CustomerDashboard() {

  const user = JSON.parse(
    localStorage.getItem('linex_user') || '{}'
  );

  const [businesses, setBusinesses] = useState([]);
  const [branches, setBranches] = useState([]);
  const [queues, setQueues] = useState([]);

  const [selectedBusiness, setSelectedBusiness] = useState(null);
  const [selectedBranch, setSelectedBranch] = useState('');

  const [category, setCategory] = useState('ALL');
  const [search, setSearch] = useState('');

  const [loading, setLoading] = useState(true);
  const [joining, setJoining] = useState(false);

  const [error, setError] = useState('');
  const [message, setMessage] = useState('');

  // Used to update the countdown every second
  const [now, setNow] = useState(Date.now());

  useEffect(() => {

    loadBusinesses();
    loadMyQueues();

    // Refresh queue status from backend every 3 seconds
    const queueInterval = setInterval(async () => {
      try {
        const response = await api.get('/queues/my');
        setQueues(response.data);
      } catch (err) {
        console.error('Queue refresh failed:', err);
      }
    }, 3000);

    // Update the countdown every second
    const timerInterval = setInterval(() => {
      setNow(Date.now());
    }, 1000);

    return () => {
      clearInterval(queueInterval);
      clearInterval(timerInterval);
    };

  }, []);

  const loadBusinesses = async () => {
    try {
      const response = await api.get('/public/businesses');
      setBusinesses(response.data);
    } catch (err) {
      setError('Unable to load businesses.');
    } finally {
      setLoading(false);
    }
  };

  const loadMyQueues = async () => {
    try {
      const response = await api.get('/queues/my');
      setQueues(response.data);
    } catch (err) {
      setError('Unable to load your queue history.');
    }
  };

  const selectBusiness = async (business) => {

    setSelectedBusiness(business);
    setSelectedBranch('');
    setBranches([]);
    setMessage('');
    setError('');

    try {
      const response = await api.get(
        `/public/businesses/${business.id}/branches`
      );

      setBranches(
        response.data.filter(branch => branch.active)
      );

    } catch (err) {
      setError('Unable to load branches.');
    }
  };

  const joinQueue = async () => {

    if (!selectedBranch) {
      setError('Please select a branch first.');
      return;
    }

    setJoining(true);
    setError('');
    setMessage('');

    try {
      const response = await api.post('/queues/join', {
        branchId: Number(selectedBranch)
      });

      setMessage(
        `Your token ${response.data.tokenNumber} was generated successfully!`
      );

      await loadMyQueues();

    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to join the queue.'
      );
    } finally {
      setJoining(false);
    }
  };

  const filteredBusinesses = businesses.filter(business => {

    const matchesCategory =
      category === 'ALL' ||
      business.category === category;

    const matchesSearch =
      business.businessName.toLowerCase().includes(search.toLowerCase()) ||
      business.city.toLowerCase().includes(search.toLowerCase());

    return matchesCategory && matchesSearch;
  });

  const getCategoryIcon = (type) => {

    if (type === 'HOSPITAL') return <Hospital />;
    if (type === 'BANK') return <Landmark />;

    return <Wrench />;
  };

  const getStatusClass = (status) => {
    return `status status-${status.toLowerCase()}`;
  };

  // Display the correct information based on queue status
  const renderQueueTimer = (queue) => {

    switch (queue.status) {

      case 'WAITING':
        return (
          <p className="queue-timer waiting-timer">
            <Clock size={18} />
            Estimated wait: {queue.estimatedWaitMinutes ?? 'N/A'} minutes
          </p>
        );

      case 'CALLED':
        return (
          <div className="queue-timer called-timer">
            <Clock size={18} />
            <strong>Your turn has arrived! Please proceed.</strong>
          </div>
        );

      case 'IN_SERVICE': {
        const remainingTime = getRemainingTime(
          queue.serviceStartedAt,
          now
        );

        return (
          <div className="queue-timer service-timer">
            <Clock size={18} />

            <div>
              <strong>Service in progress</strong>

              {remainingTime === null ? (
                <p>Waiting for service timer...</p>
              ) : remainingTime > 0 ? (
                <>
                  <h2>
                    {formatRemainingTime(remainingTime)}
                  </h2>
                  <p>Estimated service time remaining</p>
                </>
              ) : (
                <p>Service time completed. Please wait for confirmation.</p>
              )}
            </div>
          </div>
        );
      }

      case 'COMPLETED':
        return (
          <div className="queue-timer completed-timer">
            <strong>Your service has been completed!</strong>
          </div>
        );

      case 'CANCELLED':
        return (
          <div className="queue-timer cancelled-timer">
            <strong>This queue entry has been cancelled.</strong>
          </div>
        );

      default:
        return null;
    }
  };

  return (

    <div className="customer-dashboard">

      <header className="customer-header">

        <div>
          <h1>LINEX<span>.</span></h1>
          <p>Smart Queue Management</p>
        </div>

        <div className="customer-profile">
          <strong>{user.name || 'Customer'}</strong>
          <span>{user.email}</span>
        </div>

      </header>

      <main className="customer-content">

        <section className="welcome-section">

          <div>
            <p className="eyebrow">CUSTOMER PORTAL</p>
            <h2>Welcome, {user.name || 'Customer'}!</h2>
            <p>Find a service and let the queue come to you.</p>
          </div>

        </section>

        <section className="discovery-section">

          <h2>Find a Service</h2>

          <div className="search-box">

            <Search size={20} />

            <input
              value={search}
              onChange={e => setSearch(e.target.value)}
              placeholder="Search businesses or cities..."
            />

          </div>

          <div className="category-filters">

            {['ALL', 'HOSPITAL', 'BANK', 'SERVICE_CENTRE'].map(item => (

              <button
                key={item}
                className={category === item ? 'active' : ''}
                onClick={() => setCategory(item)}
              >
                {item.replace('_', ' ')}
              </button>

            ))}

          </div>

          {loading ? (

            <p>Loading businesses...</p>

          ) : (

            <div className="business-grid">

              {filteredBusinesses.map(business => (

                <article className="business-card" key={business.id}>

                  <div className="business-icon">
                    {getCategoryIcon(business.category)}
                  </div>

                  <h3>{business.businessName}</h3>

                  <p>
                    <MapPin size={15} />
                    {business.city}, {business.state}
                  </p>

                  <button onClick={() => selectBusiness(business)}>
                    Select Business
                  </button>

                </article>

              ))}

              {filteredBusinesses.length === 0 && (
                <p>No matching businesses found.</p>
              )}

            </div>

          )}

        </section>

        {selectedBusiness && (

          <section className="branch-section">

            <h2>{selectedBusiness.businessName}</h2>

            <p>Select an active branch to join its queue.</p>

            <select
              value={selectedBranch}
              onChange={e => setSelectedBranch(e.target.value)}
            >

              <option value="">Select a branch</option>

              {branches.map(branch => (

                <option key={branch.id} value={branch.id}>
                  {branch.branchName} - {branch.city}
                </option>

              ))}

            </select>

            <button
              className="join-button"
              onClick={joinQueue}
              disabled={joining || !selectedBranch}
            >

              <Ticket size={18} />

              {joining ? 'Joining...' : 'Join Queue'}

            </button>

          </section>

        )}

        {error && (
          <p className="error-message">{error}</p>
        )}

        {message && (
          <p className="success-message">{message}</p>
        )}

        <section className="queue-section">

          <div className="section-heading">

            <h2>My Queue Activity</h2>

            <button onClick={loadMyQueues}>
              <RefreshCw size={16} />
              Refresh
            </button>

          </div>

          {queues.length === 0 ? (

            <p>You haven't joined any queues yet.</p>

          ) : (

            <div className="queue-grid">

              {queues.map(queue => (

                <article className="queue-card" key={queue.id}>

                  <p className="token-label">YOUR TOKEN</p>

                  <h3>{queue.tokenNumber}</h3>

                  <p>{queue.branchName}</p>

                  <span className={getStatusClass(queue.status)}>
                    {queue.status.replace('_', ' ')}
                  </span>

                  {renderQueueTimer(queue)}

                </article>

              ))}

            </div>

          )}

        </section>

      </main>

    </div>

  );

}

export default CustomerDashboard;
