// Global variables to store state
let globalUsers = [];
let globalMesses = [];
let globalFeedback = [];
let activeTab = 'analytics'; // 'analytics' | 'users' | 'messes' | 'reviews'
let activeUserFilter = 'all'; // 'all' | 'student' | 'owner'

// Elements
const tabBtns = {
    analytics: document.getElementById('tab-analytics-btn'),
    users: document.getElementById('tab-users-btn'),
    messes: document.getElementById('tab-messes-btn'),
    reviews: document.getElementById('tab-reviews-btn')
};

const viewContainers = {
    analytics: document.getElementById('view-analytics'),
    users: document.getElementById('view-users'),
    messes: document.getElementById('view-messes'),
    reviews: document.getElementById('view-reviews')
};

const titleEl = document.getElementById('workspace-title');
const subtitleEl = document.getElementById('workspace-subtitle');

// Initialize on DOM load
document.addEventListener('DOMContentLoaded', () => {
    initTabNavigation();
    initAnalyticsView();
    initUsersView();
    initMessesView();
    initAdminAuthentication();

    fetchMetrics();
    fetchUsers();
    fetchMesses();
    fetchFeedback();

    // Setup active state based on localStorage
    if (localStorage.getItem('is_admin_logged_in') === 'true') {
        enterAdminDashboard();
    } else {
        exitAdminDashboard();
    }
});

// Admin Authentication, Login and Session Handler
function initAdminAuthentication() {
    const loginForm = document.getElementById('admin-login-form');
    const logoutBtn = document.getElementById('btn-web-logout');
    const loginError = document.getElementById('login-error-msg');

    // Admin Login Modal controls
    const adminLoginModal = document.getElementById('admin-login-modal');
    const openLoginBtns = document.querySelectorAll('.btn-open-admin-login');
    const closeLoginBtn = document.getElementById('modal-login-close');
    const cancelLoginBtn = document.getElementById('modal-login-cancel');

    if (openLoginBtns && adminLoginModal) {
        openLoginBtns.forEach(btn => {
            btn.addEventListener('click', () => {
                adminLoginModal.classList.remove('hidden');
                if (loginError) loginError.classList.add('hidden');
                if (loginForm) loginForm.reset();
            });
        });
    }

    const closeModal = () => {
        if (adminLoginModal) adminLoginModal.classList.add('hidden');
    };

    if (closeLoginBtn) closeLoginBtn.addEventListener('click', closeModal);
    if (cancelLoginBtn) cancelLoginBtn.addEventListener('click', closeModal);

    if (loginForm) {
        loginForm.addEventListener('submit', (e) => {
            e.preventDefault();
            const u = document.getElementById('admin-username').value.trim();
            const p = document.getElementById('admin-password').value.trim();

            if (u === 'admin' && p === 'admin') {
                localStorage.setItem('is_admin_logged_in', 'true');
                if (loginError) loginError.classList.add('hidden');
                closeModal();
                enterAdminDashboard();
            } else {
                if (loginError) loginError.classList.remove('hidden');
            }
        });
    }

    if (logoutBtn) {
        logoutBtn.addEventListener('click', () => {
            exitAdminDashboard();
        });
    }
}

function enterAdminDashboard() {
    const landing = document.getElementById('landing-page-container');
    const dashboard = document.getElementById('dashboard-app-container');
    const adminLoginModal = document.getElementById('admin-login-modal');

    if (adminLoginModal) {
        adminLoginModal.classList.add('hidden');
    }

    if (landing && dashboard) {
        landing.classList.remove('block');
        landing.classList.add('hidden');
        
        dashboard.classList.remove('hidden');
        dashboard.classList.add('flex');

        document.body.className = "font-sans antialiased text-slate-800 flex h-screen overflow-hidden bg-cream";
        
        // Redraw canvas with exact size class in context
        setTimeout(() => {
            drawVelocityChart();
        }, 120);
    }
}

function exitAdminDashboard() {
    localStorage.removeItem('is_admin_logged_in');
    const landing = document.getElementById('landing-page-container');
    const dashboard = document.getElementById('dashboard-app-container');

    if (landing && dashboard) {
        dashboard.classList.remove('flex');
        dashboard.classList.add('hidden');
        
        landing.classList.remove('hidden');
        landing.classList.add('block');

        document.body.className = "font-sans antialiased text-slate-800 min-h-screen overflow-y-auto bg-[#FCF9F5]";
    }
}

// Tab navigation handler
function initTabNavigation() {
    Object.keys(tabBtns).forEach(tab => {
        tabBtns[tab].addEventListener('click', () => {
            switchTab(tab);
        });
    });
}

function switchTab(targetTab) {
    activeTab = targetTab;

    // Toggle nav active classes
    Object.keys(tabBtns).forEach(tab => {
        const btn = tabBtns[tab];
        if (tab === targetTab) {
            btn.className = "w-full flex flex-col md:flex-row items-center gap-3 px-4 py-3 rounded-xl bg-saffron-500 text-white shadow-lg transition-all duration-200";
        } else {
            btn.className = "w-full flex flex-col md:flex-row items-center gap-3 px-4 py-3 rounded-xl text-slate-400 hover:bg-slate-800 hover:text-white transition-all duration-200";
        }
    });

    // Toggle content container visibility
    Object.keys(viewContainers).forEach(tab => {
        const container = viewContainers[tab];
        if (tab === targetTab) {
            container.classList.remove('hidden');
            container.classList.add('block');
        } else {
            container.classList.remove('block');
            container.classList.add('hidden');
        }
    });

    // Update Header Text
    if (targetTab === 'analytics') {
        titleEl.textContent = 'System Metrics Overview';
        subtitleEl.textContent = 'Real-time status metrics and service health telemetry';
        drawVelocityChart(); // redraw chart
    } else if (targetTab === 'users') {
        titleEl.textContent = 'Global Accounts Directory';
        subtitleEl.textContent = 'Search, register, lock or purge accounts on the campus food network';
    } else if (targetTab === 'messes') {
        titleEl.textContent = 'Canteen Directory Control';
        subtitleEl.textContent = 'Manage cafeteria locations, subscription fees and operating hours';
    } else if (targetTab === 'reviews') {
        titleEl.textContent = 'Reviews & Feedbacks Feed';
        subtitleEl.textContent = 'Live aggregate of student reviews and canteens rating logs';
    }
}

// Analytics and live metrics control
function initAnalyticsView() {
    const btnSimulate = document.getElementById('btn-simulate');
    const btnToggleHealth = document.getElementById('btn-toggle-health');

    btnSimulate.addEventListener('click', () => {
        fetch('/api/metrics/simulate-downloads', { method: 'POST' })
            .then(res => res.json())
            .then(data => {
                updateMetricsUI(data.metrics, data.logs);
                drawVelocityChart();
            });
    });

    btnToggleHealth.addEventListener('click', () => {
        fetch('/api/metrics/toggle-health', { method: 'POST' })
            .then(res => res.json())
            .then(data => {
                updateMetricsUI(data.metrics, data.logs);
            });
    });
}

function fetchMetrics() {
    fetch('/api/metrics')
        .then(res => res.json())
        .then(data => {
            updateMetricsUI(data.metrics, data.logs);
            drawVelocityChart();
        });
}

function updateMetricsUI(metrics, logs) {
    document.getElementById('metric-downloads').textContent = metrics.downloads.toLocaleString();
    document.getElementById('metric-active').textContent = metrics.activeUsers.toLocaleString();

    // Propagate dynamically to landing page metrics as well
    const landingDownloads = document.getElementById('landing-downloads');
    const landingActive = document.getElementById('landing-active');
    if (landingDownloads) landingDownloads.textContent = metrics.downloads.toLocaleString();
    if (landingActive) landingActive.textContent = metrics.activeUsers.toLocaleString();

    // Health badge
    const badgeContainer = document.getElementById('health-badge-container');
    let badgeHtml = '';
    if (metrics.systemHealth === 'optimal') {
        badgeHtml = `
            <span class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-bold bg-emerald-50 text-emerald-700 border border-emerald-200">
                <span class="w-2 h-2 rounded-full bg-emerald-500"></span>
                <span>OPTIMAL</span>
            </span>`;
    } else if (metrics.systemHealth === 'maintenance') {
        badgeHtml = `
            <span class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-bold bg-amber-50 text-amber-700 border border-amber-200">
                <span class="w-2 h-2 rounded-full bg-amber-500"></span>
                <span>MAINTENANCE</span>
            </span>`;
    } else {
        badgeHtml = `
            <span class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-bold bg-rose-50 text-rose-700 border border-rose-200">
                <span class="w-2 h-2 rounded-full bg-rose-500"></span>
                <span>CRITICAL</span>
            </span>`;
    }
    badgeContainer.innerHTML = badgeHtml;

    // Logs Terminal console
    const consoleEl = document.getElementById('terminal-console');
    consoleEl.innerHTML = '';
    logs.forEach(log => {
        const div = document.createElement('div');
        div.className = 'font-mono py-0.5 leading-relaxed';
        div.textContent = log;
        consoleEl.appendChild(div);
    });
}

// Custom Bezier Trend line chart rendering on HTML5 Canvas
function drawVelocityChart() {
    const canvas = document.getElementById('chartCanvas');
    if (!canvas) return;

    // Handle high DPI displays
    const dpr = window.devicePixelRatio || 1;
    const rect = canvas.getBoundingClientRect();
    canvas.width = rect.width * dpr;
    canvas.height = rect.height * dpr;

    const ctx = canvas.getContext('2d');
    ctx.scale(dpr, dpr);

    const w = rect.width;
    const h = rect.height;

    ctx.clearRect(0, 0, w, h);

    // Draw background horizontal grid lines
    ctx.strokeStyle = '#F3F4F6';
    ctx.lineWidth = 1;
    const gridRows = 4;
    for (let i = 0; i <= gridRows; i++) {
        const y = (h / gridRows) * i;
        ctx.beginPath();
        ctx.moveTo(0, y);
        ctx.lineTo(w, y);
        ctx.stroke();
    }

    // Chart points definition representing traffic values
    const points = [
        { x: 0, y: h * 0.8 },
        { x: w * 0.15, y: h * 0.72 },
        { x: w * 0.33, y: h * 0.45 },
        { x: w * 0.5, y: h * 0.62 },
        { x: w * 0.66, y: h * 0.25 },
        { x: w * 0.83, y: h * 0.35 },
        { x: w, y: h * 0.12 }
    ];

    // Render smooth gradient fill below path curve
    const grad = ctx.createLinearGradient(0, 0, 0, h);
    grad.addColorStop(0, 'rgba(230, 138, 0, 0.24)');
    grad.addColorStop(1, 'rgba(230, 138, 0, 0)');

    ctx.beginPath();
    ctx.moveTo(points[0].x, h);
    ctx.lineTo(points[0].x, points[0].y);
    for (let i = 1; i < points.length; i++) {
        const xc = (points[i - 1].x + points[i].x) / 2;
        const yc = (points[i - 1].y + points[i].y) / 2;
        ctx.quadraticCurveTo(points[i - 1].x, points[i - 1].y, xc, yc);
    }
    ctx.lineTo(points[points.length - 1].x, points[points.length - 1].y);
    ctx.lineTo(w, h);
    ctx.closePath();
    ctx.fillStyle = grad;
    ctx.fill();

    // Draw the main bezier stroke path
    ctx.beginPath();
    ctx.moveTo(points[0].x, points[0].y);
    for (let i = 1; i < points.length; i++) {
        const xc = (points[i - 1].x + points[i].x) / 2;
        const yc = (points[i - 1].y + points[i].y) / 2;
        ctx.quadraticCurveTo(points[i - 1].x, points[i - 1].y, xc, yc);
    }
    ctx.lineTo(points[points.length - 1].x, points[points.length - 1].y);
    ctx.strokeStyle = '#E68A00';
    ctx.lineWidth = 4;
    ctx.lineCap = 'round';
    ctx.stroke();

    // Render interactive circular joints
    ctx.fillStyle = '#FFFFFF';
    ctx.strokeStyle = '#E68A00';
    ctx.lineWidth = 3;
    points.forEach((pt, idx) => {
        if (idx === 4 || idx === 6) {
            ctx.beginPath();
            ctx.arc(pt.x, pt.y, 6, 0, 2 * Math.PI);
            ctx.fill();
            ctx.stroke();
        }
    });

    // Render day labels on bottom axis
    ctx.fillStyle = '#9CA3AF';
    ctx.font = 'bold 10px Plus Jakarta Sans';
    ctx.textAlign = 'center';
    const days = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];
    days.forEach((day, idx) => {
        const x = (w / (days.length - 1)) * idx;
        ctx.fillText(day, x === 0 ? 15 : x === w ? w - 15 : x, h - 5);
    });
}

// Global Users Directory handler
function initUsersView() {
    const userSearch = document.getElementById('user-search');
    const filterAll = document.getElementById('filter-user-all');
    const filterStudent = document.getElementById('filter-user-student');
    const filterOwner = document.getElementById('filter-user-owner');

    // Filter Chips actions
    const setFilter = (role, activeBtn) => {
        activeUserFilter = role;
        [filterAll, filterStudent, filterOwner].forEach(btn => {
            btn.className = "px-4 py-1.5 rounded-full text-xs font-bold bg-white text-slate-600 border border-slate-200 hover:bg-slate-50 transition-all";
        });
        activeBtn.className = "px-4 py-1.5 rounded-full text-xs font-bold bg-saffron-500 text-white shadow-sm border border-saffron-500 transition-all";
        renderUsers();
    };

    filterAll.addEventListener('click', () => setFilter('all', filterAll));
    filterStudent.addEventListener('click', () => setFilter('student', filterStudent));
    filterOwner.addEventListener('click', () => setFilter('owner', filterOwner));

    userSearch.addEventListener('input', () => {
        renderUsers();
    });

    // User Modal controls
    const btnAddUser = document.getElementById('btn-add-user');
    const modalUser = document.getElementById('add-user-modal');
    const modalUserClose = document.getElementById('modal-user-close');
    const modalUserCancel = document.getElementById('modal-user-cancel');
    const selectRole = document.getElementById('form-user-role');
    const studentFields = document.getElementById('student-only-fields');

    btnAddUser.addEventListener('click', () => {
        modalUser.classList.remove('hidden');
    });

    const hideUserModal = () => {
        modalUser.classList.add('hidden');
        document.getElementById('add-user-form').reset();
        studentFields.classList.remove('hidden');
    };

    modalUserClose.addEventListener('click', hideUserModal);
    modalUserCancel.addEventListener('click', hideUserModal);

    selectRole.addEventListener('change', () => {
        if (selectRole.value === 'owner') {
            studentFields.classList.add('hidden');
        } else {
            studentFields.classList.remove('hidden');
        }
    });

    // Handle add user submit
    document.getElementById('add-user-form').addEventListener('submit', (e) => {
        e.preventDefault();
        const userName = document.getElementById('form-user-name').value;
        const phoneNumber = document.getElementById('form-user-phone').value;
        const userEmail = document.getElementById('form-user-email').value;
        const role = selectRole.value;
        const hostelName = role === 'student' ? document.getElementById('form-user-hostel').value : '';
        const dietaryPreference = role === 'student' ? document.getElementById('form-user-diet').value : 'any';

        fetch('/api/users', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ userName, phoneNumber, userEmail, role, hostelName, dietaryPreference })
        })
        .then(res => res.json())
        .then(() => {
            hideUserModal();
            fetchUsers();
            fetchMetrics(); // reload log
        });
    });
}

function fetchUsers() {
    fetch('/api/users')
        .then(res => res.json())
        .then(data => {
            globalUsers = data;
            renderUsers();
        });
}

function renderUsers() {
    const tableBody = document.getElementById('users-table-body');
    const query = document.getElementById('user-search').value.toLowerCase();
    tableBody.innerHTML = '';

    const filtered = globalUsers.filter(u => {
        const matchesSearch = u.userName.toLowerCase().includes(query) || 
                              u.phoneNumber.includes(query) || 
                              u.userEmail.toLowerCase().includes(query);
        const matchesFilter = activeUserFilter === 'all' || u.role === activeUserFilter;
        return matchesSearch && matchesFilter;
    });

    if (filtered.length === 0) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="7" class="py-8 px-6 text-center text-slate-400 font-medium">
                    No account records matching criteria found.
                </td>
            </tr>`;
        return;
    }

    filtered.forEach(user => {
        const tr = document.createElement('tr');
        tr.className = 'hover:bg-slate-50/50 transition-colors border-b border-slate-100';

        // Role Badge
        const roleBadge = user.role === 'student' 
            ? `<span class="inline-flex px-2 py-0.5 rounded-md text-xs font-bold bg-indigo-50 text-indigo-700">Student</span>`
            : `<span class="inline-flex px-2 py-0.5 rounded-md text-xs font-bold bg-saffron-50 text-saffron-700">Owner</span>`;

        // Diet Badge
        const dietBadge = user.role === 'student' 
            ? `<span class="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold ${user.dietaryPreference === 'veg' ? 'bg-emerald-50 text-emerald-700' : user.dietaryPreference === 'non-veg' ? 'bg-rose-50 text-rose-700' : 'bg-slate-50 text-slate-700'}">${user.dietaryPreference.toUpperCase()}</span>`
            : `<span class="text-slate-400">-</span>`;

        // Status badge
        const statusBadge = user.status === 'active'
            ? `<span class="inline-flex items-center gap-1 text-xs font-bold text-emerald-600"><span class="w-1.5 h-1.5 rounded-full bg-emerald-500"></span>Active</span>`
            : `<span class="inline-flex items-center gap-1 text-xs font-bold text-rose-600"><span class="w-1.5 h-1.5 rounded-full bg-rose-500"></span>Locked</span>`;

        tr.innerHTML = `
            <td class="py-4 px-6 font-semibold text-slate-800">${user.userName}</td>
            <td class="py-4 px-6">${roleBadge}</td>
            <td class="py-4 px-6 text-slate-500 font-medium font-mono">${user.phoneNumber}</td>
            <td class="py-4 px-6 text-slate-500 font-semibold">${user.hostelName || '<span class="text-slate-300">-</span>'}</td>
            <td class="py-4 px-6">${dietBadge}</td>
            <td class="py-4 px-6">${statusBadge}</td>
            <td class="py-4 px-6 text-right space-x-1">
                <button onclick="toggleUserLock('${user.phoneNumber}')" class="text-xs font-bold px-2.5 py-1.5 rounded-lg border ${user.status === 'active' ? 'text-amber-600 border-amber-200 hover:bg-amber-50' : 'text-emerald-600 border-emerald-200 hover:bg-emerald-50'} transition-colors">
                    ${user.status === 'active' ? 'Lock' : 'Unlock'}
                </button>
                <button onclick="deleteUser('${user.phoneNumber}')" class="text-xs font-bold px-2.5 py-1.5 rounded-lg border text-rose-600 border-rose-200 hover:bg-rose-50 transition-colors">
                    Purge
                </button>
            </td>
        `;
        tableBody.appendChild(tr);
    });
}

function toggleUserLock(phone) {
    fetch(`/api/users/${encodeURIComponent(phone)}/toggle-status`, { method: 'PUT' })
        .then(res => res.json())
        .then(() => {
            fetchUsers();
            fetchMetrics();
        });
}

function deleteUser(phone) {
    if (confirm("Are you sure you want to permanently delete this user account and revoke authorization?")) {
        fetch(`/api/users/${encodeURIComponent(phone)}`, { method: 'DELETE' })
            .then(res => res.json())
            .then(() => {
                fetchUsers();
                fetchMetrics();
            });
    }
}

// Campus Canteens View handler
function initMessesView() {
    const btnAddMess = document.getElementById('btn-add-mess');
    const modalMess = document.getElementById('add-mess-modal');
    const modalMessClose = document.getElementById('modal-mess-close');
    const modalMessCancel = document.getElementById('modal-mess-cancel');

    btnAddMess.addEventListener('click', () => {
        modalMess.classList.remove('hidden');
    });

    const hideMessModal = () => {
        modalMess.classList.add('hidden');
        document.getElementById('add-mess-form').reset();
    };

    modalMessClose.addEventListener('click', hideMessModal);
    modalMessCancel.addEventListener('click', hideMessModal);

    // Form submission
    document.getElementById('add-mess-form').addEventListener('submit', (e) => {
        e.preventDefault();
        const name = document.getElementById('form-mess-name').value;
        const ownerId = document.getElementById('form-mess-owner').value;
        const description = document.getElementById('form-mess-desc').value;
        const address = document.getElementById('form-mess-address').value;
        const monthlyPrice = parseInt(document.getElementById('form-mess-price').value);
        const cuisineTags = document.getElementById('form-mess-cuisine').value;

        fetch('/api/messes', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ name, ownerId, description, address, monthlyPrice, cuisineTags })
        })
        .then(res => res.json())
        .then(() => {
            hideMessModal();
            fetchMesses();
            fetchMetrics();
        });
    });
}

function fetchMesses() {
    fetch('/api/messes')
        .then(res => res.json())
        .then(data => {
            globalMesses = data;
            renderMesses();
        });
}

function renderMesses() {
    const grid = document.getElementById('messes-grid');
    grid.innerHTML = '';

    globalMesses.forEach(mess => {
        const div = document.createElement('div');
        div.className = 'bg-white rounded-2xl border border-slate-100 shadow-sm overflow-hidden hover:shadow-md transition-shadow flex flex-col md:flex-row';

        const statusColor = mess.status === 'open' ? 'bg-emerald-500' : mess.status === 'closed' ? 'bg-amber-500' : 'bg-rose-500';

        div.innerHTML = `
            <img class="w-full md:w-44 h-48 md:h-full object-cover bg-slate-100" src="${mess.coverImageUrl}" alt="${mess.name}">
            <div class="p-6 flex-1 flex flex-col justify-between">
                <div>
                    <div class="flex items-center justify-between gap-2">
                        <h4 class="font-bold text-slate-900 text-lg leading-snug">${mess.name}</h4>
                        <span class="inline-flex items-center gap-1 text-xs font-bold capitalize">
                            <span class="w-2.5 h-2.5 rounded-full ${statusColor}"></span>
                            <span>${mess.status}</span>
                        </span>
                    </div>
                    <p class="text-xs text-slate-400 font-medium font-mono mt-1">Owner Contact: ${mess.ownerId}</p>
                    <p class="text-xs text-slate-500 leading-relaxed mt-2 line-clamp-2">${mess.description}</p>
                    
                    <div class="flex flex-wrap gap-1 mt-3">
                        ${mess.cuisineTags.split(',').map(tag => `<span class="px-2 py-0.5 rounded bg-slate-50 text-slate-600 text-xs font-semibold">${tag.trim()}</span>`).join('')}
                    </div>
                </div>

                <div class="mt-4 pt-4 border-t border-slate-100 flex items-center justify-between">
                    <div>
                        <span class="text-[10px] uppercase font-bold text-slate-400">Monthly Sub</span>
                        <div class="text-base font-extrabold text-slate-800">₹${mess.monthlyPrice}</div>
                    </div>

                    <!-- Change status buttons -->
                    <div class="flex gap-1.5">
                        <button onclick="updateMessStatus('${mess.messId}', 'open')" class="px-2.5 py-1 text-xs font-bold rounded-lg ${mess.status === 'open' ? 'bg-emerald-50 text-emerald-700 border border-emerald-200' : 'bg-slate-50 text-slate-400 border border-slate-100 hover:bg-slate-100'}">Open</button>
                        <button onclick="updateMessStatus('${mess.messId}', 'closed')" class="px-2.5 py-1 text-xs font-bold rounded-lg ${mess.status === 'closed' ? 'bg-amber-50 text-amber-700 border border-amber-200' : 'bg-slate-50 text-slate-400 border border-slate-100 hover:bg-slate-100'}">Closed</button>
                    </div>
                </div>
            </div>
        `;
        grid.appendChild(div);
    });

    // Update canteens counter in metrics card
    const metricCounter = document.getElementById('metric-messes');
    if (metricCounter) {
        metricCounter.textContent = globalMesses.length;
    }

    // Propagate dynamically to landing page metrics counter
    const landingMesses = document.getElementById('landing-messes');
    if (landingMesses) {
        landingMesses.textContent = globalMesses.length;
    }
}

function updateMessStatus(messId, nextStatus) {
    fetch(`/api/messes/${messId}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ status: nextStatus })
    })
    .then(res => res.json())
    .then(() => {
        fetchMesses();
        fetchMetrics();
    });
}

// Student Feedbacks & Reviews View handler
function fetchFeedback() {
    fetch('/api/feedback')
        .then(res => res.json())
        .then(data => {
            globalFeedback = data;
            renderFeedback();
        });
}

function renderFeedback() {
    const grid = document.getElementById('reviews-grid');
    grid.innerHTML = '';

    globalFeedback.forEach(feed => {
        const div = document.createElement('div');
        div.className = 'bg-white rounded-2xl p-6 border border-slate-100 shadow-sm flex flex-col justify-between hover:shadow-md transition-shadow';

        // Stars generator
        let starsHtml = '';
        for (let i = 1; i <= 5; i++) {
            starsHtml += `<span class="material-icons-round text-lg ${i <= feed.rating ? 'text-amber-400' : 'text-slate-200'}">star</span>`;
        }

        const formattedDate = new Date(feed.createdAt).toLocaleDateString([], { month: 'short', day: 'numeric', year: 'numeric' });

        div.innerHTML = `
            <div>
                <div class="flex items-center justify-between">
                    <span class="text-xs font-bold text-slate-400 uppercase tracking-wider font-mono">${feed.messId.replace('_', ' ')}</span>
                    <span class="text-xs font-semibold text-slate-400">${formattedDate}</span>
                </div>
                <div class="flex items-center mt-1">${starsHtml}</div>
                <p class="text-sm text-slate-600 leading-relaxed italic mt-3">"${feed.comment}"</p>
            </div>
            <div class="mt-4 pt-4 border-t border-slate-100 flex items-center gap-2">
                <span class="material-icons-round text-slate-400 text-xl">account_circle</span>
                <span class="text-xs font-bold text-slate-700">${feed.studentName}</span>
            </div>
        `;
        grid.appendChild(div);
    });
}
