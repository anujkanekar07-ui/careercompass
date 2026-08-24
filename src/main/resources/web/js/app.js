/**
 * ==========================================================================
 * CareerCompass – Interactive Single Page Application Client Logic
 * ==========================================================================
 */

// Application State
const State = {
    user: null,
    token: null,
    currentView: 'home',
    masterSkills: [],
    courses: [],
    internships: [],
    careerPaths: [],
    studentSkills: [], // List of { name, proficiencyLevel, category }
    studentInterests: [],
    recommendations: null
};

// API Base URL
const API_BASE = '/api';

// ==========================================================================
// Lifecycle & Initialization
// ==========================================================================
document.addEventListener('DOMContentLoaded', async () => {
    // Check saved session token
    const savedToken = localStorage.getItem('cc_token');
    if (savedToken) {
        State.token = savedToken;
        await verifyAndLoadUserSession();
    } else {
        // Auto-login with default demo student (Alex Chen) for immediate exploration
        await autoLoginDefaultDemoUser();
    }

    // Load initial master catalogs
    await loadMasterSkills();
    await loadCourses();
    await loadInternships();

    // Check hash route
    const hash = window.location.hash.replace('#', '');
    if (hash && ['home', 'recommendations', 'profile', 'courses', 'internships', 'admin'].includes(hash)) {
        navigateTo(hash);
    } else {
        navigateTo('home');
    }
});

// ==========================================================================
// Authentication & Session Management
// ==========================================================================
async function verifyAndLoadUserSession() {
    try {
        const res = await fetch(`${API_BASE}/auth/me`, {
            headers: { 'Authorization': `Bearer ${State.token}` }
        });
        const data = await res.json();
        if (data.success && data.user) {
            State.user = data.user;
            updateAuthUI();
            if (State.user.role === 'STUDENT') {
                populateProfileForm();
                await loadStudentActivities();
                await loadRecommendations();
            } else if (State.user.role === 'ADMIN' || State.user.role === 'MENTOR') {
                await loadAdminMetrics();
                await loadAdminReports();
            }
        } else {
            handleLogout();
        }
    } catch (e) {
        console.error('Session verification error:', e);
    }
}

async function autoLoginDefaultDemoUser() {
    try {
        const res = await fetch(`${API_BASE}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username: 'alex.student', password: 'password123' })
        });
        const data = await res.json();
        if (data.success) {
            State.token = data.token;
            State.user = data.user;
            localStorage.setItem('cc_token', data.token);
            updateAuthUI();
            populateProfileForm();
            await loadStudentActivities();
            await loadRecommendations();
        }
    } catch (e) {
        console.log('Auto-login skipped or offline:', e);
    }
}

function updateAuthUI() {
    const loggedOutView = document.getElementById('loggedOutView');
    const loggedInView = document.getElementById('loggedInView');
    const studentOnlyElements = document.querySelectorAll('.student-only');
    const adminMentorElements = document.querySelectorAll('.admin-mentor-only');

    if (State.user && State.token) {
        loggedOutView.classList.add('hidden');
        loggedInView.classList.remove('hidden');

        document.getElementById('navUserName').textContent = State.user.fullName || State.user.username;
        document.getElementById('navUserRole').textContent = State.user.role;
        document.getElementById('navUserAvatar').src = State.user.avatarUrl || 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150';
        document.getElementById('dropdownFullName').textContent = State.user.fullName || State.user.username;
        document.getElementById('dropdownEmail').textContent = State.user.email;

        if (State.user.role === 'STUDENT') {
            studentOnlyElements.forEach(el => el.classList.remove('hidden'));
            adminMentorElements.forEach(el => el.classList.add('hidden'));
        } else {
            studentOnlyElements.forEach(el => el.classList.add('hidden'));
            adminMentorElements.forEach(el => el.classList.remove('hidden'));
        }
    } else {
        loggedOutView.classList.remove('hidden');
        loggedInView.classList.add('hidden');
        studentOnlyElements.forEach(el => el.classList.add('hidden'));
        adminMentorElements.forEach(el => el.classList.add('hidden'));
    }
}

function handleLogout() {
    if (State.token) {
        fetch(`${API_BASE}/auth/logout`, {
            method: 'POST',
            headers: { 'Authorization': `Bearer ${State.token}` }
        }).catch(() => {});
    }
    State.user = null;
    State.token = null;
    localStorage.removeItem('cc_token');
    updateAuthUI();
    closeUserDropdown();
    showToast('You have been signed out.', 'info');
    navigateTo('home');
}

// ==========================================================================
// View Routing & Navigation
// ==========================================================================
function navigateTo(viewName) {
    State.currentView = viewName;
    window.location.hash = viewName;

    // Update active nav link
    document.querySelectorAll('.nav-link').forEach(link => {
        if (link.getAttribute('href') === `#${viewName}`) {
            link.classList.add('active');
        } else {
            link.classList.remove('active');
        }
    });

    // Update view sections
    document.querySelectorAll('.view-section').forEach(section => {
        if (section.id === `view-${viewName}`) {
            section.classList.add('active');
        } else {
            section.classList.remove('active');
        }
    });

    // View specific actions
    if (viewName === 'recommendations' && State.user && State.user.role === 'STUDENT') {
        loadRecommendations();
    } else if (viewName === 'admin' && State.user && (State.user.role === 'ADMIN' || State.user.role === 'MENTOR')) {
        loadAdminMetrics();
        loadAdminReports();
    }

    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function handleHeroExploreClick() {
    if (!State.user) {
        openAuthModal('login');
    } else if (State.user.role === 'STUDENT') {
        navigateTo('recommendations');
    } else {
        navigateTo('admin');
    }
}

// ==========================================================================
// Student Profile & Skill Management
// ==========================================================================
function populateProfileForm() {
    if (!State.user || State.user.role !== 'STUDENT') return;

    document.getElementById('profFullName').value = State.user.fullName || '';
    document.getElementById('profCgpa').value = State.user.cgpa || 0.0;
    document.getElementById('profYear').value = State.user.yearOfStudy || '3rd Year';
    document.getElementById('profMajor').value = State.user.major || 'Computer Science';
    document.getElementById('profTargetDomain').value = State.user.targetDomain || 'Software Engineering';
    document.getElementById('profBio').value = State.user.bio || '';

    // Load student skills
    State.studentSkills = State.user.skills ? JSON.parse(JSON.stringify(State.user.skills)) : [];
    renderStudentSkillChips();

    // Load interests
    State.studentInterests = State.user.interests || [];
    document.querySelectorAll('.interest-checkbox').forEach(cb => {
        cb.checked = State.studentInterests.includes(cb.value);
    });

    // Update dashboard metrics
    document.getElementById('dashCgpa').textContent = State.user.cgpa ? State.user.cgpa.toFixed(2) : '0.00';
    document.getElementById('dashSkillsCount').textContent = State.studentSkills.length;
    document.getElementById('dashProfileScore').textContent = (State.user.calculateProfileCompletionScore ? State.user.calculateProfileCompletionScore() : 85) + '%';
}

function renderStudentSkillChips() {
    const container = document.getElementById('currentSkillsChips');
    const countBadge = document.getElementById('profileSkillBadgeCount');
    if (!container) return;

    countBadge.textContent = `${State.studentSkills.length} Skills`;

    if (State.studentSkills.length === 0) {
        container.innerHTML = `<span class="text-muted" style="font-size:0.85rem;">No skills added yet. Select a skill above and click Add.</span>`;
        return;
    }

    container.innerHTML = State.studentSkills.map((s, idx) => `
        <div class="skill-chip">
            <span class="skill-name">${s.name}</span>
            <span class="prof-indicator">${s.proficiencyLevel || 'INTERMEDIATE'}</span>
            <i class="fa-solid fa-xmark remove-skill-btn" onclick="handleRemoveSkill(${idx})"></i>
        </div>
    `).join('');
}

function handleAddSkillClick() {
    const dropdown = document.getElementById('availableSkillsDropdown');
    const profDropdown = document.getElementById('skillProficiencyDropdown');
    const skillName = dropdown.value;
    const proficiency = profDropdown.value;

    if (!skillName) {
        showToast('Please select a skill to add.', 'error');
        return;
    }

    const exists = State.studentSkills.some(s => s.name.toLowerCase() === skillName.toLowerCase());
    if (exists) {
        showToast('This skill is already in your profile.', 'error');
        return;
    }

    const master = State.masterSkills.find(s => s.name.toLowerCase() === skillName.toLowerCase());
    State.studentSkills.push({
        name: skillName,
        proficiencyLevel: proficiency,
        category: master ? master.category : 'General'
    });

    renderStudentSkillChips();
    dropdown.value = '';
    showToast(`Added ${skillName} (${proficiency})`, 'success');
}

function handleRemoveSkill(index) {
    if (index >= 0 && index < State.studentSkills.length) {
        const removed = State.studentSkills.splice(index, 1);
        renderStudentSkillChips();
        showToast(`Removed ${removed[0].name}`, 'info');
    }
}

async function handleProfileSubmit(e) {
    e.preventDefault();
    if (!State.user || !State.token) {
        showToast('Please log in first.', 'error');
        return;
    }

    const saveBtn = document.getElementById('saveProfileBtn');
    saveBtn.disabled = true;
    saveBtn.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i> Saving Profile...';

    // Collect checked interests
    const checkedInterests = [];
    document.querySelectorAll('.interest-checkbox:checked').forEach(cb => {
        checkedInterests.push(cb.value);
    });

    const payload = {
        fullName: document.getElementById('profFullName').value,
        cgpa: parseFloat(document.getElementById('profCgpa').value),
        major: document.getElementById('profMajor').value,
        yearOfStudy: document.getElementById('profYear').value,
        targetDomain: document.getElementById('profTargetDomain').value,
        bio: document.getElementById('profBio').value,
        skills: State.studentSkills,
        interests: checkedInterests
    };

    try {
        const res = await fetch(`${API_BASE}/student/profile`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${State.token}`
            },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (data.success) {
            State.user = data.student;
            updateAuthUI();
            populateProfileForm();
            showToast('Profile updated! Recalculating career matches...', 'success');
            await loadRecommendations();
            navigateTo('recommendations');
        } else {
            showToast(data.message || 'Failed to save profile.', 'error');
        }
    } catch (err) {
        showToast('Network error while saving profile.', 'error');
    } finally {
        saveBtn.disabled = false;
        saveBtn.innerHTML = '<i class="fa-solid fa-floppy-disk"></i> Save Profile & Update Recommendations';
    }
}

// ==========================================================================
// Recommendation Engine API & Dynamic Rendering
// ==========================================================================
async function loadRecommendations() {
    const container = document.getElementById('recommendationsContainer');
    if (!container) return;

    if (!State.user || !State.token) {
        container.innerHTML = `
            <div class="card p-4 text-center">
                <i class="fa-solid fa-lock fa-3x text-muted mb-3"></i>
                <h3>Log in to View Recommendations</h3>
                <p class="text-secondary mb-3">Please sign in as a student to see your personalized career roadmaps and skill gap analysis.</p>
                <button class="btn btn-primary" onclick="openAuthModal('login')">Sign In</button>
            </div>
        `;
        return;
    }

    container.innerHTML = `
        <div class="card p-4 text-center">
            <i class="fa-solid fa-circle-notch fa-spin fa-2x text-primary mb-3"></i>
            <p>Evaluating your profile with deterministic rule weights (50% Skills, 25% CGPA, 25% Interests)...</p>
        </div>
    `;

    try {
        const res = await fetch(`${API_BASE}/student/recommendations`, {
            headers: { 'Authorization': `Bearer ${State.token}` }
        });
        const data = await res.json();
        if (data.success) {
            State.recommendations = data;
            renderRecommendations(data);
            updateHeroMatchPreview(data);
        } else {
            container.innerHTML = `<div class="card p-4 text-danger">${data.message || 'Failed to load recommendations'}</div>`;
        }
    } catch (e) {
        container.innerHTML = `<div class="card p-4 text-danger">Error connecting to recommendation service.</div>`;
    }
}

function updateHeroMatchPreview(data) {
    if (!data.careerRecommendations || data.careerRecommendations.length === 0) return;
    const top = data.careerRecommendations[0];
    document.getElementById('heroMatchPct').textContent = `${top.matchScore}%`;
    document.getElementById('heroTopCareerTitle').textContent = top.careerPath.title;

    const pillsContainer = document.getElementById('heroMatchedPills');
    let pillsHtml = '';
    top.matchedSkills.slice(0, 2).forEach(s => {
        pillsHtml += `<span class="pill pill-green"><i class="fa-solid fa-check"></i> ${s}</span>`;
    });
    if (top.gapSkills.length > 0) {
        pillsHtml += `<span class="pill pill-amber"><i class="fa-solid fa-arrow-trend-up"></i> ${top.gapSkills[0]}</span>`;
    }
    pillsContainer.innerHTML = pillsHtml;

    if (State.user && State.user.cgpa) {
        document.getElementById('heroCgpaDisplay').textContent = `${State.user.cgpa.toFixed(2)} / 10.0`;
    }
    document.getElementById('heroGapScoreDisplay').textContent = top.gapSkills.length <= 2 ? 'Low Gap (1-2 Skills)' : `${top.gapSkills.length} Skills to Bridge`;
}

function renderRecommendations(data) {
    const container = document.getElementById('recommendationsContainer');
    const recs = data.careerRecommendations || [];

    if (recs.length === 0) {
        container.innerHTML = `
            <div class="card p-4 text-center">
                <i class="fa-solid fa-circle-exclamation fa-2x text-muted mb-2"></i>
                <h3>No Career Matches Found</h3>
                <p class="text-secondary">Please add your technical skills in your Profile to generate matches.</p>
                <button class="btn btn-outline mt-3" onclick="navigateTo('profile')">Add Skills Now</button>
            </div>
        `;
        return;
    }

    container.innerHTML = recs.map(rec => {
        const cp = rec.careerPath;
        const fitClass = rec.matchScore >= 75 ? 'high-fit' : (rec.matchScore >= 48 ? 'moderate-fit' : 'aspiring-fit');
        const badgeColor = rec.matchScore >= 75 ? 'badge-success' : (rec.matchScore >= 48 ? 'badge-warning' : 'badge-accent');

        const haveTags = rec.matchedSkills.map(s => `<span class="tag-have"><i class="fa-solid fa-check"></i> ${s}</span>`).join('');
        const gapTags = rec.gapSkills.map(s => `<span class="tag-gap"><i class="fa-solid fa-bullseye"></i> ${s}</span>`).join('');

        // Recommended Courses for this track
        let coursesHtml = '';
        if (rec.recommendedCourses && rec.recommendedCourses.length > 0) {
            coursesHtml = `
                <div class="rec-action-modules">
                    <span class="rec-sub-heading"><i class="fa-solid fa-book-open text-primary"></i> Recommended Courses to Bridge Missing Skills:</span>
                    <div class="rec-mini-cards-grid">
                        ${rec.recommendedCourses.map(c => `
                            <div class="mini-card">
                                <div>
                                    <div class="mini-card-title">${c.title}</div>
                                    <div class="mini-card-sub">${c.provider} &bull; ${c.durationHours} hrs &bull; ⭐ ${c.rating}</div>
                                </div>
                                <button class="btn btn-primary btn-sm" onclick="handleEnrollCourse(${c.id})">Enroll</button>
                            </div>
                        `).join('')}
                    </div>
                </div>
            `;
        }

        // Recommended Internships for this track
        let internsHtml = '';
        if (rec.recommendedInternships && rec.recommendedInternships.length > 0) {
            internsHtml = `
                <div class="rec-action-modules">
                    <span class="rec-sub-heading"><i class="fa-solid fa-briefcase text-success"></i> Eligible Internship Openings:</span>
                    <div class="rec-mini-cards-grid">
                        ${rec.recommendedInternships.map(i => `
                            <div class="mini-card">
                                <div>
                                    <div class="mini-card-title">${i.roleTitle} @ ${i.company}</div>
                                    <div class="mini-card-sub">${i.location} &bull; ${i.stipendMonthly} &bull; Min CGPA: ${i.minCgpa.toFixed(2)}</div>
                                </div>
                                <button class="btn btn-success btn-sm" onclick="openApplyModal(${i.id}, '${escapeJs(i.roleTitle)}', '${escapeJs(i.company)}')">Apply</button>
                            </div>
                        `).join('')}
                    </div>
                </div>
            `;
        }

        return `
            <div class="rec-card ${fitClass}">
                <div class="rec-header">
                    <div class="rec-title-group">
                        <div class="rec-badge-row">
                            <span class="badge ${badgeColor}">${rec.matchLevel}</span>
                            <span class="badge badge-primary">${cp.domain}</span>
                            <span class="badge badge-accent"><i class="fa-solid fa-money-bill-wave"></i> ${cp.avgSalary}</span>
                        </div>
                        <h2 class="rec-title mt-2">${cp.title}</h2>
                        <p class="text-secondary" style="font-size:0.92rem;">${cp.description}</p>
                    </div>
                    <div class="rec-score-box">
                        <div class="rec-score-dial text-primary">${rec.matchScore}%</div>
                        <div>
                            <small class="text-muted d-block">OVERALL FIT</small>
                            <strong style="font-size:0.85rem;">${rec.skillMatchPercentage.toFixed(0)}% Skills Matched</strong>
                        </div>
                    </div>
                </div>

                <div class="rec-reasoning">
                    <i class="fa-solid fa-circle-info"></i> <strong>Rule Evaluation:</strong> ${rec.fitReasoning}
                </div>

                <div class="rec-skills-grid">
                    <div class="rec-skill-column">
                        <div class="rec-skill-col-title text-success">
                            <i class="fa-solid fa-circle-check"></i> Skills You Possess (${rec.matchedSkills.length})
                        </div>
                        <div class="skills-tags-wrap">
                            ${haveTags || '<span class="text-muted" style="font-size:0.82rem;">None yet.</span>'}
                        </div>
                    </div>
                    <div class="rec-skill-column">
                        <div class="rec-skill-col-title text-warning">
                            <i class="fa-solid fa-arrow-trend-up"></i> Prerequisite Gap Skills to Bridge (${rec.gapSkills.length})
                        </div>
                        <div class="skills-tags-wrap">
                            ${gapTags || '<span class="text-success" style="font-size:0.82rem;">All core skills mastered!</span>'}
                        </div>
                    </div>
                </div>

                ${coursesHtml}
                ${internsHtml}
            </div>
        `;
    }).join('');
}

// ==========================================================================
// Master Skills & Catalogs
// ==========================================================================
async function loadMasterSkills() {
    try {
        const res = await fetch(`${API_BASE}/skills`);
        const data = await res.json();
        if (data.success) {
            State.masterSkills = data.skills;
            const dropdown = document.getElementById('availableSkillsDropdown');
            if (dropdown) {
                dropdown.innerHTML = `<option value="">-- Select a Skill --</option>` +
                    data.skills.map(s => `<option value="${s.name}">${s.name} (${s.category})</option>`).join('');
            }
        }
    } catch (e) {
        console.error('Failed to load master skills:', e);
    }
}

async function loadCourses() {
    try {
        const res = await fetch(`${API_BASE}/courses`);
        const data = await res.json();
        if (data.success) {
            State.courses = data.courses;
            renderCoursesGrid(data.courses);
        }
    } catch (e) {
        console.error('Failed to load courses:', e);
    }
}

function renderCoursesGrid(courses) {
    const grid = document.getElementById('coursesGrid');
    if (!grid) return;

    if (courses.length === 0) {
        grid.innerHTML = `<div class="card p-4 text-center text-muted" style="grid-column: 1/-1;">No courses match your filter criteria.</div>`;
        return;
    }

    grid.innerHTML = courses.map(c => `
        <div class="course-card">
            <div class="course-img-wrap">
                <img src="${c.imageUrl || 'https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=300'}" alt="${c.title}" class="course-img">
                <span class="course-domain-badge">${c.domain}</span>
            </div>
            <div class="course-body">
                <div class="course-provider">${c.provider}</div>
                <h3 class="course-title">${c.title}</h3>
                <p class="course-desc">${c.description}</p>
                <div class="course-meta-row">
                    <span><i class="fa-regular fa-clock"></i> ${c.durationHours} Hours</span>
                    <span><i class="fa-solid fa-layer-group"></i> ${c.difficulty}</span>
                    <span class="text-warning"><i class="fa-solid fa-star"></i> ${c.rating}</span>
                </div>
                <div class="d-flex justify-content-between align-items-center mt-2">
                    <span class="pill pill-green">${c.primarySkill}</span>
                    <button class="btn btn-primary btn-sm" onclick="handleEnrollCourse(${c.id})">
                        <i class="fa-solid fa-plus"></i> Enroll Now
                    </button>
                </div>
            </div>
        </div>
    `).join('');
}

function handleCourseFilter() {
    const search = document.getElementById('courseSearchInput').value.toLowerCase();
    const domain = document.getElementById('courseDomainFilter').value;

    const filtered = State.courses.filter(c => {
        const matchSearch = c.title.toLowerCase().includes(search) ||
                            c.provider.toLowerCase().includes(search) ||
                            c.primarySkill.toLowerCase().includes(search);
        const matchDomain = (domain === 'ALL') || (c.domain === domain);
        return matchSearch && matchDomain;
    });

    renderCoursesGrid(filtered);
}

async function loadInternships() {
    try {
        const res = await fetch(`${API_BASE}/internships`);
        const data = await res.json();
        if (data.success) {
            State.internships = data.internships;
            renderInternshipsGrid(data.internships);
        }
    } catch (e) {
        console.error('Failed to load internships:', e);
    }
}

function renderInternshipsGrid(internships) {
    const grid = document.getElementById('internshipsGrid');
    if (!grid) return;

    if (internships.length === 0) {
        grid.innerHTML = `<div class="card p-4 text-center text-muted" style="grid-column: 1/-1;">No internships match your filter criteria.</div>`;
        return;
    }

    grid.innerHTML = internships.map(i => `
        <div class="intern-card">
            <div class="intern-body">
                <div class="d-flex justify-content-between align-items-center mb-2">
                    <span class="badge badge-primary">${i.domain}</span>
                    <span class="badge badge-success">${i.stipendMonthly}</span>
                </div>
                <h3 class="intern-role">${i.roleTitle}</h3>
                <div class="intern-company"><i class="fa-solid fa-building"></i> ${i.company} &bull; ${i.location}</div>
                <p class="intern-desc">${i.description}</p>
                <div class="intern-meta-row">
                    <span><i class="fa-solid fa-graduation-cap"></i> Min CGPA: <strong>${i.minCgpa.toFixed(2)}</strong></span>
                    <span><i class="fa-regular fa-calendar"></i> ${i.durationWeeks} Wks</span>
                    <span><i class="fa-solid fa-hourglass-half"></i> ${i.deadline}</span>
                </div>
                <button class="btn btn-success btn-sm w-100 mt-2" onclick="openApplyModal(${i.id}, '${escapeJs(i.roleTitle)}', '${escapeJs(i.company)}')">
                    <i class="fa-solid fa-paper-plane"></i> Apply for Opportunity
                </button>
            </div>
        </div>
    `).join('');
}

function handleInternshipFilter() {
    const search = document.getElementById('internshipSearchInput').value.toLowerCase();
    const domain = document.getElementById('internshipDomainFilter').value;

    const filtered = State.internships.filter(i => {
        const matchSearch = i.roleTitle.toLowerCase().includes(search) ||
                            i.company.toLowerCase().includes(search) ||
                            i.location.toLowerCase().includes(search);
        const matchDomain = (domain === 'ALL') || (i.domain === domain);
        return matchSearch && matchDomain;
    });

    renderInternshipsGrid(filtered);
}

// ==========================================================================
// Course Enrollment & Internship Application Actions
// ==========================================================================
async function handleEnrollCourse(courseId) {
    if (!State.user || !State.token) {
        showToast('Please log in as a student to enroll in courses.', 'info');
        openAuthModal('login');
        return;
    }

    try {
        const res = await fetch(`${API_BASE}/student/enroll`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${State.token}`
            },
            body: JSON.stringify({ courseId })
        });
        const data = await res.json();
        if (data.success) {
            showToast('Enrolled successfully! Added to your dashboard.', 'success');
            await loadStudentActivities();
        } else {
            showToast(data.message || 'Already enrolled.', 'info');
        }
    } catch (e) {
        showToast('Error enrolling in course.', 'error');
    }
}

function openApplyModal(internshipId, roleTitle, company) {
    if (!State.user || !State.token) {
        showToast('Please log in as a student to apply for internships.', 'info');
        openAuthModal('login');
        return;
    }

    document.getElementById('applyInternshipId').value = internshipId;
    document.getElementById('applyModalHeaderInfo').innerHTML = `
        <strong>Applying for:</strong> <span class="text-primary">${roleTitle}</span> at <strong>${company}</strong>
    `;
    document.getElementById('applyModal').classList.remove('hidden');
}

function closeApplyModal() {
    document.getElementById('applyModal').classList.add('hidden');
}

async function handleApplySubmit(e) {
    e.preventDefault();
    const internshipId = document.getElementById('applyInternshipId').value;
    const notes = document.getElementById('applyNotes').value;

    try {
        const res = await fetch(`${API_BASE}/student/apply`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${State.token}`
            },
            body: JSON.stringify({ internshipId, notes })
        });
        const data = await res.json();
        if (data.success) {
            showToast('Application submitted successfully!', 'success');
            closeApplyModal();
            await loadStudentActivities();
        } else {
            showToast(data.message || 'Failed to submit application.', 'error');
        }
    } catch (err) {
        showToast('Network error submitting application.', 'error');
    }
}

async function loadStudentActivities() {
    if (!State.user || State.user.role !== 'STUDENT' || !State.token) return;

    try {
        const res = await fetch(`${API_BASE}/student/activities`, {
            headers: { 'Authorization': `Bearer ${State.token}` }
        });
        const data = await res.json();
        if (data.success) {
            const enrollList = document.getElementById('dashEnrollmentsList');
            const appsList = document.getElementById('dashApplicationsList');

            if (enrollList && data.enrollments) {
                document.getElementById('dashAppsCount').textContent = data.applications ? data.applications.length : 0;

                if (data.enrollments.length === 0) {
                    enrollList.innerHTML = `<span class="text-muted" style="font-size:0.85rem;">No active course enrollments yet.</span>`;
                } else {
                    enrollList.innerHTML = data.enrollments.map(e => `
                        <div class="activity-item">
                            <div>
                                <div class="activity-title">${e.course ? e.course.title : 'Course #' + e.courseId}</div>
                                <div class="activity-meta">${e.course ? e.course.provider : ''} &bull; Status: <strong>${e.status}</strong></div>
                            </div>
                            <span class="badge badge-primary">${e.progressPercent}% Complete</span>
                        </div>
                    `).join('');
                }
            }

            if (appsList && data.applications) {
                if (data.applications.length === 0) {
                    appsList.innerHTML = `<span class="text-muted" style="font-size:0.85rem;">No internship applications submitted yet.</span>`;
                } else {
                    appsList.innerHTML = data.applications.map(a => `
                        <div class="activity-item">
                            <div>
                                <div class="activity-title">${a.internship ? a.internship.roleTitle : 'Opening #' + a.internshipId}</div>
                                <div class="activity-meta">${a.internship ? a.internship.company : ''} &bull; ${a.appliedAt}</div>
                            </div>
                            <span class="badge badge-success">${a.status}</span>
                        </div>
                    `).join('');
                }
            }
        }
    } catch (e) {
        console.error('Error loading student activities:', e);
    }
}

// ==========================================================================
// Admin & Mentor Functions
// ==========================================================================
async function loadAdminMetrics() {
    if (!State.user || (State.user.role !== 'ADMIN' && State.user.role !== 'MENTOR')) return;

    try {
        const res = await fetch(`${API_BASE}/admin/metrics`, {
            headers: { 'Authorization': `Bearer ${State.token}` }
        });
        const data = await res.json();
        if (data.success) {
            document.getElementById('adminTotalStudents').textContent = data.totalStudents || 0;
            document.getElementById('adminTotalCareers').textContent = data.totalCareerPaths || 0;
            document.getElementById('adminTotalCourses').textContent = data.totalCourses || 0;
            document.getElementById('adminTotalInternships').textContent = data.totalInternships || 0;
        }
    } catch (e) {
        console.error('Error loading admin metrics:', e);
    }
}

async function loadAdminReports() {
    if (!State.user || (State.user.role !== 'ADMIN' && State.user.role !== 'MENTOR')) return;

    const tbody = document.getElementById('adminStudentReportsTable');
    if (!tbody) return;

    try {
        const res = await fetch(`${API_BASE}/admin/student-reports`, {
            headers: { 'Authorization': `Bearer ${State.token}` }
        });
        const data = await res.json();
        if (data.success && data.reports) {
            tbody.innerHTML = data.reports.map(r => `
                <tr>
                    <td><strong>${r.fullName}</strong></td>
                    <td>${r.email}</td>
                    <td>${r.major}</td>
                    <td><span class="badge badge-primary">${r.cgpa.toFixed(2)}</span></td>
                    <td>${r.targetDomain}</td>
                    <td><strong>${r.topMatchCareer}</strong></td>
                    <td><span class="badge ${r.topMatchScore >= 75 ? 'badge-success' : 'badge-warning'}">${r.topMatchScore}% (${r.topMatchLevel})</span></td>
                </tr>
            `).join('');
        }
    } catch (e) {
        console.error('Error loading student reports:', e);
    }
}

function openAddCareerModal() {
    document.getElementById('addCareerModal').classList.remove('hidden');
}

function closeAddCareerModal() {
    document.getElementById('addCareerModal').classList.add('hidden');
}

async function handleAddCareerSubmit(e) {
    e.preventDefault();
    const skillsRaw = document.getElementById('newCareerSkills').value;
    const skillsArr = skillsRaw.split(',').map(s => s.trim()).filter(s => s.length > 0);

    const payload = {
        title: document.getElementById('newCareerTitle').value,
        domain: document.getElementById('newCareerDomain').value,
        minCgpa: parseFloat(document.getElementById('newCareerMinCgpa').value),
        description: document.getElementById('newCareerDesc').value,
        avgSalary: document.getElementById('newCareerSalary').value,
        growthOutlook: document.getElementById('newCareerOutlook').value,
        skills: skillsArr
    };

    try {
        const res = await fetch(`${API_BASE}/admin/career-path`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${State.token}`
            },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (data.success) {
            showToast('New career track added successfully!', 'success');
            closeAddCareerModal();
            await loadAdminMetrics();
            await loadRecommendations();
        } else {
            showToast(data.message || 'Failed to add career track.', 'error');
        }
    } catch (err) {
        showToast('Network error adding career track.', 'error');
    }
}

// ==========================================================================
// Authentication Modal Logic
// ==========================================================================
let authMode = 'login';

function openAuthModal(mode = 'login') {
    authMode = mode;
    switchAuthTab(mode);
    document.getElementById('authErrorMsg').classList.add('hidden');
    document.getElementById('authModal').classList.remove('hidden');
}

function closeAuthModal() {
    document.getElementById('authModal').classList.add('hidden');
}

function switchAuthTab(mode) {
    authMode = mode;
    const tabLogin = document.getElementById('tabLogin');
    const tabRegister = document.getElementById('tabRegister');
    const title = document.getElementById('authModalTitle');
    const submitBtn = document.getElementById('authSubmitBtn');
    const fullNameGroup = document.getElementById('fullNameGroup');
    const emailGroup = document.getElementById('emailGroup');
    const roleGroup = document.getElementById('roleGroup');
    const demoBox = document.getElementById('demoAccountsBox');

    if (mode === 'login') {
        tabLogin.classList.add('active');
        tabRegister.classList.remove('active');
        title.innerHTML = '<i class="fa-solid fa-compass text-primary"></i> Log In to CareerCompass';
        submitBtn.textContent = 'Sign In';
        fullNameGroup.style.display = 'none';
        emailGroup.style.display = 'none';
        roleGroup.style.display = 'none';
        demoBox.style.display = 'block';
    } else {
        tabRegister.classList.add('active');
        tabLogin.classList.remove('active');
        title.innerHTML = '<i class="fa-solid fa-user-plus text-primary"></i> Create CareerCompass Account';
        submitBtn.textContent = 'Register Account';
        fullNameGroup.style.display = 'block';
        emailGroup.style.display = 'block';
        roleGroup.style.display = 'block';
        demoBox.style.display = 'none';
    }
}

function quickFillLogin(username, password) {
    document.getElementById('authUsername').value = username;
    document.getElementById('authPassword').value = password;
    document.getElementById('authForm').dispatchEvent(new Event('submit'));
}

async function handleAuthSubmit(e) {
    e.preventDefault();
    const errorBox = document.getElementById('authErrorMsg');
    errorBox.classList.add('hidden');

    const username = document.getElementById('authUsername').value;
    const password = document.getElementById('authPassword').value;

    const endpoint = authMode === 'login' ? '/auth/login' : '/auth/register';
    const payload = { username, password };

    if (authMode === 'register') {
        payload.fullName = document.getElementById('authFullName').value;
        payload.email = document.getElementById('authEmail').value;
        payload.role = document.getElementById('authRole').value;
    }

    try {
        const res = await fetch(`${API_BASE}${endpoint}`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await res.json();
        if (data.success) {
            State.token = data.token;
            State.user = data.user;
            localStorage.setItem('cc_token', data.token);
            updateAuthUI();
            closeAuthModal();
            showToast(data.message, 'success');

            if (State.user.role === 'STUDENT') {
                populateProfileForm();
                await loadStudentActivities();
                await loadRecommendations();
                navigateTo('recommendations');
            } else {
                navigateTo('admin');
            }
        } else {
            errorBox.textContent = data.message || 'Authentication failed.';
            errorBox.classList.remove('hidden');
        }
    } catch (err) {
        errorBox.textContent = 'Network error during authentication.';
        errorBox.classList.remove('hidden');
    }
}

function toggleUserDropdown() {
    document.getElementById('userDropdownMenu').classList.toggle('hidden');
}

function closeUserDropdown() {
    const menu = document.getElementById('userDropdownMenu');
    if (menu) menu.classList.add('hidden');
}

// ==========================================================================
// Toast Notifications & Helpers
// ==========================================================================
function showToast(message, type = 'info') {
    const container = document.getElementById('toastContainer');
    if (!container) return;

    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    const icon = type === 'success' ? 'circle-check' : (type === 'error' ? 'triangle-exclamation' : 'circle-info');
    toast.innerHTML = `<i class="fa-solid fa-${icon}"></i> <span>${message}</span>`;

    container.appendChild(toast);
    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateY(10px)';
        toast.style.transition = 'all 0.3s ease';
        setTimeout(() => toast.remove(), 300);
    }, 4000);
}

function escapeJs(str) {
    if (!str) return '';
    return str.replace(/'/g, "\\'").replace(/"/g, '\\"');
}
