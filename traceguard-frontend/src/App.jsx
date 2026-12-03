
import { useEffect, useMemo, useState } from 'react'
import {
  Activity, AlertTriangle, CheckCircle2, Clock3, Gauge,
  Plus, RefreshCw, ShieldCheck, Trash2, X, Zap, LogOut
} from 'lucide-react'
import {
  Area, AreaChart, CartesianGrid, ResponsiveContainer,
  Tooltip, XAxis, YAxis
} from 'recharts'
import {
  addApi, checkApi, deleteApi, getApis, getDashboard,
  getRecent, loginUser, registerUser
} from './api'

const fmt = value => value
  ? new Date(value).toLocaleString()
  : 'Not checked yet'

const emptyStats = {
  totalApis: 0,
  upApis: 0,
  downApis: 0,
  unknownApis: 0,
  averageResponseTimeMs: 0
}

function App() {
  const [token, setToken] = useState(() => localStorage.getItem('token'))
  const [user, setUser] = useState(() => ({
    name: localStorage.getItem('userName') || '',
    email: localStorage.getItem('userEmail') || ''
  }))

  const [isRegister, setIsRegister] = useState(false)
  const [authForm, setAuthForm] = useState({
    name: '',
    email: '',
    password: ''
  })
  const [authLoading, setAuthLoading] = useState(false)

  const [apis, setApis] = useState([])
  const [stats, setStats] = useState(emptyStats)
  const [checks, setChecks] = useState([])
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState({})
  const [showForm, setShowForm] = useState(false)
  const [form, setForm] = useState({ name: '', url: '' })
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  function logout() {
    localStorage.removeItem('token')
    localStorage.removeItem('userName')
    localStorage.removeItem('userEmail')

    setToken(null)
    setUser({ name: '', email: '' })
    setApis([])
    setChecks([])
    setStats(emptyStats)
    setError('')
    setNotice('')
    setLoading(false)
  }

  async function handleAuth(e) {
    e.preventDefault()
    setError('')
    setNotice('')
    setAuthLoading(true)

    try {
      const response = isRegister
        ? await registerUser(authForm)
        : await loginUser({
            email: authForm.email,
            password: authForm.password
          })

      localStorage.setItem('token', response.token)
      localStorage.setItem('userName', response.name)
      localStorage.setItem('userEmail', response.email)

      setUser({
        name: response.name,
        email: response.email
      })

      setToken(response.token)
      setAuthForm({ name: '', email: '', password: '' })
      setLoading(true)
      setNotice('Authentication successful.')
    } catch (e) {
      setError(
        e.response?.data?.error ||
        e.response?.data?.message ||
        'Authentication failed. Please check your details.'
      )
    } finally {
      setAuthLoading(false)
    }
  }

  async function load() {
    try {
      const [a, d, h] = await Promise.all([
        getApis(),
        getDashboard(),
        getRecent()
      ])

      setApis(a)
      setStats(d)
      setChecks(h)
      setError('')
    } catch (e) {
      if (e.response?.status === 401) {
        logout()
        setError('Your session has expired. Please log in again.')
      } else {
        setError(
          e.response?.data?.error ||
          'Cannot connect to backend. Check that Spring Boot and MySQL are running.'
        )
      }
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    if (!token) {
      setLoading(false)
      return
    }

    load()

    const timer = setInterval(load, 15000)

    return () => clearInterval(timer)
  }, [token])

  async function submit(e) {
    e.preventDefault()
    setError('')
    setNotice('')

    try {
      await addApi(form)
      setForm({ name: '', url: '' })
      setShowForm(false)
      setNotice('Endpoint added successfully.')
      await load()
    } catch (e) {
      setError(e.response?.data?.error || 'Could not add endpoint.')
    }
  }

  async function runCheck(id) {
    setBusy(b => ({ ...b, [id]: true }))
    setError('')

    try {
      const result = await checkApi(id)
      setNotice(
        `Check completed: ${result.result} · ${result.responseTimeMs} ms`
      )
      await load()
    } catch (e) {
      setError(e.response?.data?.error || 'Check failed.')
    } finally {
      setBusy(b => ({ ...b, [id]: false }))
    }
  }

  async function remove(id) {
    if (!confirm('Delete this monitored endpoint and its check history?')) {
      return
    }

    try {
      await deleteApi(id)
      setNotice('Endpoint deleted.')
      await load()
    } catch (e) {
      setError(e.response?.data?.error || 'Delete failed.')
    }
  }

  const chart = useMemo(
    () => [...checks].reverse().map((c, i) => ({
      name: new Date(c.checkedAt).toLocaleTimeString([], {
        hour: '2-digit',
        minute: '2-digit'
      }),
      ms: c.responseTimeMs || 0,
      index: i
    })),
    [checks]
  )

  const recent = checks.slice(0, 6)

  // Show authentication screen when no JWT token exists.
  if (!token) {
    return (
      <div className="auth-page">
        <div className="auth-card">
          <div className="auth-brand">
            <div className="brand-mark">
              <ShieldCheck size={25} />
            </div>
            <div>
              <b>TraceGuard</b>
              <small>API OBSERVABILITY</small>
            </div>
          </div>

          <h1>{isRegister ? 'Create your account' : 'Welcome back'}</h1>
          <p className="auth-subtitle">
            {isRegister
              ? 'Register to start monitoring your APIs.'
              : 'Sign in to access your API monitoring dashboard.'}
          </p>

          {error && (
            <div className="alert error">
              <AlertTriangle size={17} />
              {error}
            </div>
          )}

          <form onSubmit={handleAuth} className="auth-form">
            {isRegister && (
              <label>
                Full name
                <input
                  required
                  type="text"
                  maxLength="100"
                  placeholder="Enter your name"
                  value={authForm.name}
                  onChange={e =>
                    setAuthForm({ ...authForm, name: e.target.value })
                  }
                />
              </label>
            )}

            <label>
              Email address
              <input
                required
                type="email"
                placeholder="you@example.com"
                value={authForm.email}
                onChange={e =>
                  setAuthForm({ ...authForm, email: e.target.value })
                }
              />
            </label>

            <label>
              Password
              <input
                required
                type="password"
                minLength="8"
                placeholder="Enter your password"
                value={authForm.password}
                onChange={e =>
                  setAuthForm({ ...authForm, password: e.target.value })
                }
              />
            </label>

            <button
              className="btn btn-primary auth-submit"
              type="submit"
              disabled={authLoading}
            >
              {authLoading
                ? 'Please wait...'
                : isRegister
                  ? 'Create account'
                  : 'Sign in'}
            </button>
          </form>

          <p className="auth-switch">
            {isRegister
              ? 'Already have an account?'
              : "Don't have an account?"}
            {' '}
            <button
              type="button"
              onClick={() => {
                setIsRegister(!isRegister)
                setError('')
                setAuthForm({ name: '', email: '', password: '' })
              }}
            >
              {isRegister ? 'Sign in' : 'Register'}
            </button>
          </p>
        </div>
      </div>
    )
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">
            <ShieldCheck size={22} />
          </div>
          <div>
            <b>TraceGuard</b>
            <small>API OBSERVABILITY</small>
          </div>
        </div>

        <div className="nav-label">WORKSPACE</div>
        <div className="nav-item active">
          <Activity size={17} /> Overview <span className="nav-dot" />
        </div>
        <div className="nav-item">
          <Gauge size={17} /> API monitors
        </div>
        <div className="nav-item">
          <AlertTriangle size={17} /> Incident history
        </div>

        <div className="sidebar-bottom">
          <div className="secure-icon">
            <ShieldCheck size={17} />
          </div>
          <b>Monitoring active</b>
          <p>Endpoints are checked automatically every 60 seconds.</p>
          <span className="live"><i /> SYSTEM ONLINE</span>
        </div>
      </aside>

      <main className="main">
        <header className="topbar">
          <div>
            <div className="eyebrow">OBSERVABILITY / OVERVIEW</div>
            <h1>API health overview</h1>
            <p className="subtitle">
              Monitor endpoint availability, performance and failures.
            </p>
            <p className="subtitle">
              Signed in as <b>{user.name || user.email}</b>
            </p>
          </div>

          <div className="top-actions">
            <span className="live top-live"><i /> LIVE</span>

            <button className="btn btn-ghost" onClick={load}>
              <RefreshCw size={15} /> Refresh
            </button>

            <button
              className="btn btn-ghost"
              onClick={logout}
            >
              <LogOut size={15} /> Logout
            </button>

            <button
              className="btn btn-primary"
              onClick={() => setShowForm(true)}
            >
              <Plus size={17} /> Add endpoint
            </button>
          </div>
        </header>

        {error && (
          <div className="alert error">
            <AlertTriangle size={17} /> {error}
          </div>
        )}

        {notice && (
          <div className="alert success">
            <CheckCircle2 size={17} />
            {notice}
            <button onClick={() => setNotice('')}>
              <X size={15} />
            </button>
          </div>
        )}

        <section className="stats-grid">
          <Stat icon={<Activity />} label="Total endpoints"
            value={stats.totalApis} hint="Registered monitors" tone="blue" />
          <Stat icon={<CheckCircle2 />} label="Operational"
            value={stats.upApis} hint="Returning 2xx responses" tone="green" />
          <Stat icon={<AlertTriangle />} label="Failing"
            value={stats.downApis} hint="Errors or unreachable" tone="red" />
          <Stat icon={<Zap />} label="Avg. response"
            value={`${stats.averageResponseTimeMs || 0} ms`}
            hint="Latest recorded checks" tone="purple" />
        </section>

        <section className="content-grid">
          <div className="panel performance">
            <div className="panel-head">
              <div>
                <h2>Response performance</h2>
                <p>Recent endpoint check durations</p>
              </div>
              <span className="mini-tag"><span /> LAST CHECKS</span>
            </div>

            {chart.length ? (
              <div className="chart">
                <ResponsiveContainer width="100%" height="100%">
                  <AreaChart data={chart}>
                    <defs>
                      <linearGradient id="fillMs" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="0%" stopColor="#6687ff" stopOpacity={.28} />
                        <stop offset="100%" stopColor="#6687ff" stopOpacity={0} />
                      </linearGradient>
                    </defs>
                    <CartesianGrid stroke="#263247" strokeDasharray="4 4" vertical={false} />
                    <XAxis dataKey="name" tick={{ fill: '#8290a7', fontSize: 11 }} axisLine={false} tickLine={false} />
                    <YAxis tick={{ fill: '#8290a7', fontSize: 11 }} axisLine={false} tickLine={false} width={42} />
                    <Tooltip contentStyle={{ background: '#111c2d', border: '1px solid #2b3b54', borderRadius: 10, color: '#fff' }} />
                    <Area type="monotone" dataKey="ms" name="Response (ms)" stroke="#7895ff" strokeWidth={2.5} fill="url(#fillMs)" />
                  </AreaChart>
                </ResponsiveContainer>
              </div>
            ) : (
              <Empty text="Run an endpoint check to populate response-time data." />
            )}
          </div>

          <div className="panel summary">
            <div className="panel-head">
              <div>
                <h2>Service health</h2>
                <p>Current monitor status</p>
              </div>
              <span className="health-ring"><ShieldCheck size={18} /></span>
            </div>

            <div className="health-number">
              {stats.totalApis
                ? Math.round(stats.upApis / stats.totalApis * 100)
                : 0}
              <small>%</small>
            </div>

            <div className="health-caption">Endpoints operational</div>
            <div className="health-bar">
              <span style={{
                width: `${stats.totalApis
                  ? stats.upApis / stats.totalApis * 100
                  : 0}%`
              }} />
            </div>

            <div className="legend">
              <span><i className="green-dot" /> Operational <b>{stats.upApis}</b></span>
              <span><i className="red-dot" /> Failing <b>{stats.downApis}</b></span>
              <span><i className="gray-dot" /> Unknown <b>{stats.unknownApis}</b></span>
            </div>
          </div>
        </section>

        <section className="panel endpoints">
          <div className="panel-head">
            <div>
              <h2>Monitored endpoints</h2>
              <p>Manage and manually test your registered APIs</p>
            </div>
            <button className="text-btn" onClick={() => setShowForm(true)}>
              <Plus size={15} /> Add new
            </button>
          </div>

          {loading ? (
            <Empty text="Loading endpoints…" />
          ) : apis.length === 0 ? (
            <Empty text="No endpoints yet. Add a public API URL to start monitoring." />
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>ENDPOINT</th>
                    <th>STATUS</th>
                    <th>LAST CHECKED</th>
                    <th>RESPONSE</th>
                    <th>ACTIONS</th>
                  </tr>
                </thead>
                <tbody>
                  {apis.map(api => {
                    const last = checks.find(c => c.apiId === api.id)

                    return (
                      <tr key={api.id}>
                        <td>
                          <div className="endpoint-name">
                            <span className="endpoint-icon">
                              <Activity size={16} />
                            </span>
                            <div>
                              <b>{api.name}</b>
                              <small>{api.url}</small>
                            </div>
                          </div>
                        </td>
                        <td><Status value={api.currentStatus} /></td>
                        <td className="muted-cell">{fmt(api.lastCheckedAt)}</td>
                        <td className="response-cell">
                          {last?.responseTimeMs != null
                            ? `${last.responseTimeMs} ms`
                            : '—'}
                        </td>
                        <td>
                          <div className="row-actions">
                            <button
                              className="check-btn"
                              disabled={busy[api.id]}
                              onClick={() => runCheck(api.id)}
                            >
                              {busy[api.id]
                                ? <RefreshCw className="spin" size={14} />
                                : <Zap size={14} />}
                              Check
                            </button>
                            <button
                              className="icon-btn danger"
                              title="Delete endpoint"
                              onClick={() => remove(api.id)}
                            >
                              <Trash2 size={15} />
                            </button>
                          </div>
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>
          )}
        </section>

        <section className="panel incidents">
          <div className="panel-head">
            <div>
              <h2>Recent check activity</h2>
              <p>Latest monitoring events across your endpoints</p>
            </div>
            <span className="mini-tag">LATEST 6</span>
          </div>

          {recent.length ? (
            <div className="activity-list">
              {recent.map(c => (
                <div className="activity-row" key={c.id}>
                  <span className={`activity-icon ${c.result === 'UP' ? 'ok' : 'bad'}`}>
                    {c.result === 'UP'
                      ? <CheckCircle2 size={16} />
                      : <AlertTriangle size={16} />}
                  </span>
                  <div className="activity-copy">
                    <b>
                      {c.monitoredApi?.name ||
                        apis.find(a => a.id === c.apiId)?.name ||
                        `Endpoint #${c.apiId}`}
                    </b>
                    <small>{c.message} · {fmt(c.checkedAt)}</small>
                  </div>
                  <span className={`result-label ${c.result === 'UP' ? 'up' : 'down'}`}>
                    {c.result}
                  </span>
                  <span className="activity-time">
                    <Clock3 size={13} /> {c.responseTimeMs ?? '—'} ms
                  </span>
                </div>
              ))}
            </div>
          ) : (
            <Empty text="No monitoring events recorded yet." />
          )}
        </section>

        <footer>
          TRACEGUARD <span>•</span> API MONITORING PLATFORM
          <span>•</span> LOCAL DEVELOPMENT BUILD
        </footer>
      </main>

      {showForm && (
        <div
          className="modal-backdrop"
          onMouseDown={e =>
            e.target === e.currentTarget && setShowForm(false)
          }
        >
          <form className="modal" onSubmit={submit}>
            <div className="modal-head">
              <div>
                <span className="eyebrow">NEW MONITOR</span>
                <h2>Register endpoint</h2>
              </div>
              <button
                type="button"
                className="icon-btn"
                onClick={() => setShowForm(false)}
              >
                <X size={18} />
              </button>
            </div>

            <label>
              Display name
              <input
                required
                maxLength="100"
                placeholder="e.g. Public Posts API"
                value={form.name}
                onChange={e =>
                  setForm({ ...form, name: e.target.value })
                }
              />
            </label>

            <label>
              Public API URL
              <input
                required
                type="url"
                placeholder="https://jsonplaceholder.typicode.com/posts/1"
                value={form.url}
                onChange={e =>
                  setForm({ ...form, url: e.target.value })
                }
              />
              <small>
                Use a public HTTP/HTTPS endpoint that you are authorized to monitor.
                Private and localhost addresses are blocked.
              </small>
            </label>

            <div className="modal-note">
              <ShieldCheck size={16} />
              TraceGuard currently performs safe GET health checks.
            </div>

            <div className="modal-actions">
              <button
                type="button"
                className="btn btn-ghost"
                onClick={() => setShowForm(false)}
              >
                Cancel
              </button>
              <button className="btn btn-primary" type="submit">
                <Plus size={16} /> Add endpoint
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  )
}

function Stat({ icon, label, value, hint, tone }) {
  return (
    <div className="stat-card">
      <div className={`stat-icon ${tone}`}>{icon}</div>
      <div className="stat-label">{label}</div>
      <div className="stat-value">{value}</div>
      <div className="stat-hint">{hint}</div>
    </div>
  )
}

function Status({ value }) {
  const good = value === 'UP'
  const bad = value === 'DOWN'

  return (
    <span className={`status ${good ? 'status-up' : bad ? 'status-down' : 'status-unknown'}`}>
      <i />
      {good ? 'Operational' : bad ? 'Failing' : 'Unknown'}
    </span>
  )
}

function Empty({ text }) {
  return (
    <div className="empty">
      <Activity size={22} />
      <span>{text}</span>
    </div>
  )
}

export default App
