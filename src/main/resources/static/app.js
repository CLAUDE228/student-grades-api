const api = {
  students: "/api/students",
  courses: "/api/courses",
  grades: "/api/grades",
  enrollments: "/api/enrollments",
  registrations: "/api/registrations",
  stats: "/api/stats",
  semesters: "/api/semesters",
};

const state = {
  students: [],
  courses: [],
  logs: [],
};

const els = {
  serverStatus: document.getElementById("serverStatus"),
  viewTitle: document.getElementById("viewTitle"),
  viewSubtitle: document.getElementById("viewSubtitle"),
  kpiStudents: document.getElementById("kpiStudents"),
  kpiCourses: document.getElementById("kpiCourses"),
  kpiGrades: document.getElementById("kpiGrades"),
  kpiAverage: document.getElementById("kpiAverage"),
  topStudents: document.getElementById("topStudents"),
  overviewPaymentsBody: document.getElementById("overviewPaymentsBody"),
  log: document.getElementById("log"),
  semesterSelect: document.getElementById("semesterSelect"),
  createSemester: document.getElementById("createSemester"),
  studentsTableBody: document.getElementById("studentsTableBody"),
  coursesStudentsTable: document.getElementById("coursesStudentsTable"),
  rankingsBody: document.getElementById("rankingsBody"),
  genderChart: document.getElementById("genderChart"),
  genderLegend: document.getElementById("genderLegend"),
  gradesTrend: document.getElementById("gradesTrend"),
  courseChart: document.getElementById("courseChart"),
  courseLegend: document.getElementById("courseLegend"),
  paymentChart: document.getElementById("paymentChart"),
  paymentLegend: document.getElementById("paymentLegend"),
  gradeStudentSelect: document.getElementById("gradeStudentSelect"),
  gradeCourseSelect: document.getElementById("gradeCourseSelect"),
  registrationCourse: document.getElementById("registrationCourse"),
  courseMulti: document.getElementById("courseMulti"),
  courseToggle: document.getElementById("courseToggle"),
  courseTags: document.getElementById("courseTags"),
  courseOptions: document.getElementById("courseOptions"),
  enrollmentsTableBody: document.getElementById("enrollmentsTableBody"),
  studentSearch: document.getElementById("studentSearch"),
  studentGenderFilter: document.getElementById("studentGenderFilter"),
  studentNationalityFilter: document.getElementById("studentNationalityFilter"),
  courseTableFilter: document.getElementById("courseTableFilter"),
  courseStudentFilter: document.getElementById("courseStudentFilter"),
  enrollmentCourseFilter: document.getElementById("enrollmentCourseFilter"),
  enrollmentGenderFilter: document.getElementById("enrollmentGenderFilter"),
  enrollmentPaymentFilter: document.getElementById("enrollmentPaymentFilter"),
  bulletinStudent: document.getElementById("bulletinStudent"),
  bulletinBody: document.getElementById("bulletinBody"),
  bulletinAverage: document.getElementById("bulletinAverage"),
  loginModal: document.getElementById("loginModal"),
  editModal: document.getElementById("editModal"),
  editTitle: document.getElementById("editTitle"),
  editFields: document.getElementById("editFields"),
};

const normalizeSemester = (value) => {
  if (!value) return "2026-S1";
  const normalized = String(value).trim().toUpperCase();
  return /^\\d{4}-S[12]$/.test(normalized) ? normalized : "2026-S1";
};

const getSemester = () => {
  const fromSelect = els.semesterSelect ? els.semesterSelect.value : "";
  const fromStorage = localStorage.getItem("studentGradesSemester") || "";
  return normalizeSemester(fromSelect || fromStorage);
};

const withSemester = (url) => {
  const separator = url.includes("?") ? "&" : "?";
  return `${url}${separator}semester=${encodeURIComponent(getSemester())}`;
};

const request = async (url, options = {}) => {
  const response = await fetch(url, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });
  if (!response.ok) {
    let message = `${response.status} ${response.statusText}`;
    try {
      const data = await response.json();
      if (data && data.message) message = data.message;
    } catch (err) {
      // ignore
    }
    throw new Error(message);
  }
  if (response.status === 204) return null;
  return response.json();
};

const log = (message) => {
  const time = new Date().toLocaleTimeString("fr-FR");
  state.logs.unshift({ time, message });
  state.logs = state.logs.slice(0, 8);
  renderLogs();
};

const renderLogs = () => {
  els.log.innerHTML = state.logs
    .map((entry) => `<div class="timeline-item">[${entry.time}] ${entry.message}</div>`)
    .join("");
};

const updateViewMeta = (view) => {
  const titles = {
    overview: ["Overview", "Visualiser et piloter les données."],
    students: ["Students", "Gestion des profils étudiants."],
    courses: ["Cours", "Suivi des inscriptions et des notes."],
    rankings: ["Rang", "Classement général par moyenne."],
    stats: ["Statistiques", "Analyse visuelle des effectifs et des notes."],
    registration: ["Inscription", "Créer et inscrire un étudiant."],
  };
  const [title, subtitle] = titles[view] || ["Dashboard", ""];
  els.viewTitle.textContent = title;
  els.viewSubtitle.textContent = subtitle;
};

const switchView = (view) => {
  document.querySelectorAll(".view").forEach((section) => {
    section.classList.toggle("active", section.dataset.view === view);
  });
  document.querySelectorAll(".nav__link").forEach((button) => {
    button.classList.toggle("active", button.dataset.view === view);
  });
  updateViewMeta(view);
  if (view === "stats") {
    requestAnimationFrame(() => {
      requestAnimationFrame(() => {
        setTimeout(loadStats, 80);
      });
    });
  }
  if (view === "overview") loadOverview();
  if (view === "rankings") loadRankings();
  if (view === "courses") loadAllCourseStats();
  if (view === "registration") loadEnrollments();
};

const checkServer = async () => {
  try {
    await request(`${api.stats}/overview`);
    els.serverStatus.textContent = "En ligne";
    els.serverStatus.style.background = "rgba(43, 122, 120, 0.4)";
  } catch (err) {
    els.serverStatus.textContent = "Hors ligne";
    els.serverStatus.style.background = "rgba(240, 93, 59, 0.4)";
  }
};

const loadOverview = async () => {
  const overview = await request(withSemester(`${api.stats}/overview`));
  els.kpiStudents.textContent = overview.totalStudents;
  els.kpiCourses.textContent = overview.totalCourses;
  els.kpiGrades.textContent = overview.totalGrades;
  els.kpiAverage.textContent = overview.overallAverage.toFixed(2);

  const top10 = await request(withSemester(`${api.students}/top10`));
  const topFive = top10.slice(0, 5);
  els.topStudents.innerHTML = topFive
    .map(
      (student) => `
      <div class="list-item">
        <div>
          <strong>#${student.rank} ${student.firstName} ${student.lastName}</strong>
          <span class="muted">Moyenne: ${student.average.toFixed(2)}</span>
        </div>
        <div>ID ${student.studentId}</div>
      </div>
    `
    )
    .join("");

};

const loadStudents = async () => {
  const data = await request(`${api.students}?page=0&size=200&sort=lastName,asc`);
  state.students = data.content || [];
  renderStudentsTable();
  renderOverviewPayments();
  els.gradeStudentSelect.innerHTML = `
    <option value="">Étudiant</option>
    ${state.students.map((student) => `<option value="${student.id}">${student.firstName} ${student.lastName}</option>`).join("")}
  `;
  els.courseStudentFilter.innerHTML = `
    <option value="">Tous les étudiants</option>
    ${state.students.map((student) => `<option value="${student.id}">${student.firstName} ${student.lastName}</option>`).join("")}
  `;
  els.bulletinStudent.innerHTML = `
    <option value="">Choisir un étudiant</option>
    ${state.students.map((student) => `<option value="${student.id}">${student.firstName} ${student.lastName}</option>`).join("")}
  `;
};

const loadCourses = async () => {
  const data = await request(`${api.courses}?page=0&size=100&sort=code,asc`);
  state.courses = data.content || [];
  els.registrationCourse.innerHTML = `
    <option value="">Cours</option>
    ${state.courses.map((course) => `<option value="${course.id}">${course.code}</option>`).join("")}
  `;
  buildCourseMultiSelect();

  els.courseTableFilter.innerHTML = `
    <option value="">Tous les cours</option>
    ${state.courses.map((course) => `<option value="${course.id}">${course.code}</option>`).join("")}
  `;

  els.enrollmentCourseFilter.innerHTML = `
    <option value="">Tous les cours</option>
    ${state.courses.map((course) => `<option value="${course.id}">${course.code}</option>`).join("")}
  `;

};

const loadAllCourseStats = async () => {
  const allStats = await request(withSemester(`${api.courses}/stats`));
  state.courseStats = allStats;
  if (!allStats.length) {
    els.coursesStudentsTable.innerHTML = "<tr><td colspan=\"4\">Aucune donnée</td></tr>";
    return;
  }
  renderCoursesStudentsTable();
};

const loadRankings = async () => {
  const ranking = await request(withSemester(`${api.students}/rankings`));
  els.rankingsBody.innerHTML = ranking
    .map(
      (row) => `
      <tr>
        <td>#${row.rank}</td>
        <td>${row.firstName} ${row.lastName}</td>
        <td>${row.average.toFixed(2)}</td>
      </tr>
    `
    )
    .join("");
};

const loadEnrollments = async () => {
  const enrollments = await request(withSemester(`${api.enrollments}`));
  state.enrollments = enrollments;
  renderEnrollmentsTable();
  updateGradeCourseOptions();
  renderOverviewPayments();
};

const loadSemesters = async () => {
  if (!els.semesterSelect) return;
  let semesters = [];
  try {
    semesters = await request(api.semesters);
  } catch (err) {
    semesters = [];
  }
  const options = semesters.length
    ? semesters.map((s) => s.code)
    : ["2026-S1", "2026-S2"];
  const current = localStorage.getItem("studentGradesSemester") || getSemester();
  els.semesterSelect.innerHTML = options
    .map((code) => `<option value="${code}" ${code === current ? "selected" : ""}>${code}</option>`)
    .join("");
};

const loadStats = async (attempt = 0) => {
  try {
    if (!state.enrollments.length) {
      try {
        state.enrollments = await request(withSemester(`${api.enrollments}`));
      } catch (err) {
        // ignore
      }
    }
    const gender = await request(withSemester(`${api.stats}/gender`));
    if (els.genderChart) {
      drawPieChart(els.genderChart, [
        { label: "Filles", value: gender.female, color: "#f05d3b" },
        { label: "Garçons", value: gender.male, color: "#2b7a78" },
        { label: "Autres", value: gender.other, color: "#f0b429" },
      ]);
    }
    const total = gender.female + gender.male + gender.other || 1;
    if (els.genderLegend) {
      els.genderLegend.innerHTML = [
        { label: `Filles ${Math.round((gender.female / total) * 100)}%`, color: "#f05d3b" },
        { label: `Garçons ${Math.round((gender.male / total) * 100)}%`, color: "#2b7a78" },
        { label: `Autres ${Math.round((gender.other / total) * 100)}%`, color: "#f0b429" },
      ]
        .map((item) => `<span><i style="background:${item.color}"></i>${item.label}</span>`)
        .join("");
    }

    const gradePage = await request(withSemester(`${api.grades}?page=0&size=50&sort=id,asc`));
    const grades = gradePage.content || [];
    if (els.gradesTrend) {
      if (grades.length) {
        drawLineChart(els.gradesTrend, grades.map((g) => g.value));
      } else {
        drawEmptyChart(els.gradesTrend, "Aucune note");
      }
    }

    const courseStats = await request(withSemester(`${api.courses}/stats`));
    const courseItems = courseStats.map((course) => {
      const averages = (course.students || []).map((student) => student.courseAverage || 0);
      const computedAverage =
        averages.length > 0 ? averages.reduce((sum, val) => sum + val, 0) / averages.length : 0;
      return {
        label: course.courseCode,
        value: computedAverage,
      };
    });
    if (els.courseChart) {
      if (courseItems.length) {
        drawBarChart(els.courseChart, courseItems);
      } else {
        drawEmptyChart(els.courseChart, "Aucun cours");
      }
    }
    const palette = ["#f05d3b", "#2b7a78", "#f0b429", "#4a6fa5", "#9b5de5", "#f77f00"];
    if (els.courseLegend) {
      els.courseLegend.innerHTML = courseItems.length
        ? courseItems
            .map(
              (item, index) =>
                `<span><i style="background:${palette[index % palette.length]}"></i>${item.label} — ${item.value.toFixed(2)}</span>`
            )
            .join("")
        : `<span class="muted">Aucune donnée</span>`;
    }

    const studentsForStats = state.students.length
      ? state.students
      : (await request(`${api.students}?page=0&size=200&sort=id,asc`)).content || [];
    const enrolledIds = new Set((state.enrollments || []).map((enroll) => String(enroll.studentId)));
    const paymentBase = enrolledIds.size
      ? studentsForStats.filter((student) => enrolledIds.has(String(student.id)))
      : studentsForStats;
    const paymentCounts = paymentBase.reduce(
      (acc, student) => {
        const rate = Number(student.paymentRate);
        if (rate === 20) acc.p20 += 1;
        else if (rate === 30) acc.p30 += 1;
        else if (rate === 55) acc.p55 += 1;
        return acc;
      },
      { p20: 0, p30: 0, p55: 0 }
    );
    if (els.paymentChart) {
      if (paymentCounts.p20 + paymentCounts.p30 + paymentCounts.p55 > 0) {
        drawPieChart(els.paymentChart, [
          { label: "20%", value: paymentCounts.p20, color: "#f05d3b" },
          { label: "30%", value: paymentCounts.p30, color: "#2b7a78" },
          { label: "55%", value: paymentCounts.p55, color: "#f0b429" },
        ]);
      } else {
        drawEmptyChart(els.paymentChart, "Aucun paiement");
      }
    }
    if (els.paymentLegend) {
      const totalPayments = paymentCounts.p20 + paymentCounts.p30 + paymentCounts.p55 || 1;
      els.paymentLegend.innerHTML = [
        { label: `20% ${Math.round((paymentCounts.p20 / totalPayments) * 100)}%`, color: "#f05d3b" },
        { label: `30% ${Math.round((paymentCounts.p30 / totalPayments) * 100)}%`, color: "#2b7a78" },
        { label: `55% ${Math.round((paymentCounts.p55 / totalPayments) * 100)}%`, color: "#f0b429" },
      ]
        .map((item) => `<span><i style="background:${item.color}"></i>${item.label}</span>`)
        .join("");
    }

    const needsRetry =
      (els.genderChart && els.genderChart.width < 10) ||
      (els.gradesTrend && els.gradesTrend.width < 10) ||
      (els.courseChart && els.courseChart.width < 10) ||
      (els.paymentChart && els.paymentChart.width < 10);
    if (needsRetry && attempt < 3) {
      setTimeout(() => loadStats(attempt + 1), 150);
    }
  } catch (err) {
    if (els.genderChart) drawEmptyChart(els.genderChart, "Erreur de données");
    if (els.gradesTrend) drawEmptyChart(els.gradesTrend, "Erreur de données");
    if (els.courseChart) drawEmptyChart(els.courseChart, "Erreur de données");
    if (els.paymentChart) drawEmptyChart(els.paymentChart, "Erreur de données");
  }
};

const resolveCanvasSize = (canvas, fallbackWidth, fallbackHeight) => {
  const rect = canvas.getBoundingClientRect();
  const width = rect.width || canvas.parentElement?.getBoundingClientRect().width || fallbackWidth;
  const height = rect.height || fallbackHeight;
  canvas.width = Math.max(1, Math.floor(width));
  canvas.height = Math.max(1, Math.floor(height));
  return { width: canvas.width, height: canvas.height };
};

const drawEmptyChart = (canvas, label) => {
  const ctx = canvas.getContext("2d");
  const { width, height } = resolveCanvasSize(canvas, 360, 200);
  ctx.clearRect(0, 0, width, height);
  ctx.fillStyle = "rgba(31, 29, 26, 0.4)";
  ctx.font = "14px Manrope, sans-serif";
  ctx.textAlign = "center";
  ctx.fillText(label, width / 2, height / 2);
};

const drawLineChart = (canvas, values) => {
  const ctx = canvas.getContext("2d");
  const { width, height } = resolveCanvasSize(canvas, 520, 220);
  ctx.clearRect(0, 0, width, height);

  if (!values.length) return;
  const max = Math.max(...values, 20);
  const min = Math.min(...values, 0);

  ctx.strokeStyle = "#f05d3b";
  ctx.lineWidth = 3;
  ctx.beginPath();
  values.forEach((val, index) => {
    const x = (index / (values.length - 1 || 1)) * (width - 40) + 20;
    const y = height - 20 - ((val - min) / (max - min || 1)) * (height - 40);
    if (index === 0) ctx.moveTo(x, y);
    else ctx.lineTo(x, y);
  });
  ctx.stroke();

  ctx.fillStyle = "rgba(240,93,59,0.1)";
  ctx.lineTo(width - 20, height - 20);
  ctx.lineTo(20, height - 20);
  ctx.closePath();
  ctx.fill();
};

const drawPieChart = (canvas, segments) => {
  const ctx = canvas.getContext("2d");
  const { width, height } = resolveCanvasSize(canvas, 320, 220);
  const radius = Math.min(width, height) / 2 - 10;
  const centerX = width / 2;
  const centerY = height / 2;
  ctx.clearRect(0, 0, width, height);

  const total = segments.reduce((sum, s) => sum + s.value, 0) || 1;
  let start = -Math.PI / 2;
  segments.forEach((segment) => {
    const angle = (segment.value / total) * Math.PI * 2;
    ctx.beginPath();
    ctx.moveTo(centerX, centerY);
    ctx.fillStyle = segment.color;
    ctx.arc(centerX, centerY, radius, start, start + angle);
    ctx.fill();
    start += angle;
  });
};

const drawBarChart = (canvas, items) => {
  const ctx = canvas.getContext("2d");
  const { width, height } = resolveCanvasSize(canvas, 520, 240);
  ctx.clearRect(0, 0, width, height);

  if (!items.length) return;
  const max = Math.max(...items.map((item) => item.value), 20);
  const padding = 28;
  const chartWidth = width - padding * 2;
  const chartHeight = height - padding * 2;
  const groupWidth = chartWidth / items.length;
  const barWidth = Math.max(12, groupWidth * 0.6);

  ctx.strokeStyle = "rgba(31, 29, 26, 0.1)";
  ctx.beginPath();
  ctx.moveTo(padding, height - padding);
  ctx.lineTo(width - padding, height - padding);
  ctx.stroke();

  items.forEach((item, index) => {
    const x = padding + index * groupWidth + (groupWidth - barWidth) / 2;
    const barHeight = (item.value / max) * chartHeight;
    const y = height - padding - barHeight;
    const level = item.value >= 14 ? "good" : item.value >= 10 ? "mid" : "low";
    ctx.fillStyle = level === "good" ? "#2b7a78" : level === "mid" ? "#f0b429" : "#f05d3b";
    ctx.fillRect(x, y, barWidth, barHeight);
    ctx.fillStyle = "#1f1d1a";
    ctx.font = "12px Manrope, sans-serif";
    ctx.textAlign = "center";
    ctx.fillText(item.value.toFixed(1), x + barWidth / 2, Math.max(14, y - 6));
  });
};

const openEditModal = (type, id) => {
  els.editFields.innerHTML = "";
  els.editModal.classList.add("active");

  if (type === "student") {
    els.editTitle.textContent = "Modifier étudiant";
    els.editFields.innerHTML = `
      <input name="firstName" placeholder="Prénom" required />
      <input name="lastName" placeholder="Nom" required />
      <input name="email" placeholder="Email" type="email" required />
      <select name="gender" required>
        <option value="">Sexe</option>
        <option value="FEMALE">Femme</option>
        <option value="MALE">Homme</option>
        <option value="OTHER">Autre</option>
      </select>
      <input name="nationality" placeholder="Nationalité" required />
    `;
  }

  if (type === "course") {
    els.editTitle.textContent = "Modifier cours";
    els.editFields.innerHTML = `
      <input name="name" placeholder="Nom du cours" required />
      <input name="code" placeholder="Code" required />
    `;
  }

  els.editModal.dataset.type = type;
  els.editModal.dataset.id = id;
};

const renderStudentsTable = () => {
  const search = (els.studentSearch.value || "").toLowerCase();
  const gender = els.studentGenderFilter.value;
  const nationality = (els.studentNationalityFilter.value || "").toLowerCase();

  const filtered = state.students.filter((student) => {
    const matchesSearch =
      student.firstName.toLowerCase().includes(search) ||
      student.lastName.toLowerCase().includes(search) ||
      student.email.toLowerCase().includes(search);
    const matchesGender = !gender || student.gender === gender;
    const matchesNationality = !nationality || student.nationality.toLowerCase().includes(nationality);
    return matchesSearch && matchesGender && matchesNationality;
  });

  if (!filtered.length) {
    els.studentsTableBody.innerHTML = "<tr><td colspan=\"6\">Aucune donnée</td></tr>";
    return;
  }

  els.studentsTableBody.innerHTML = filtered
    .map(
      (student) => `
      <tr>
        <td>#${student.id}</td>
        <td>${student.firstName} ${student.lastName}</td>
        <td>${student.email}</td>
        <td>${student.gender}</td>
        <td>${student.nationality}</td>
        <td>
          <button class="btn btn--ghost btn--small" data-action="edit-student" data-id="${student.id}">Modifier</button>
          <button class="btn btn--danger btn--small" data-action="delete-student" data-id="${student.id}">Supprimer</button>
        </td>
      </tr>
    `
    )
    .join("");
};

const renderOverviewPayments = () => {
  if (!els.overviewPaymentsBody) return;
  const enrolledIds = new Set((state.enrollments || []).map((enroll) => String(enroll.studentId)));
  const visibleStudents = (state.students || []).filter(
    (student) => enrolledIds.size === 0 || enrolledIds.has(String(student.id))
  );
  const rows = visibleStudents.map((student) => {
    const rate = [20, 30, 55].includes(Number(student.paymentRate)) ? Number(student.paymentRate) : 20;
    return `
      <tr>
        <td>#${student.id}</td>
        <td>${student.firstName} ${student.lastName}</td>
        <td>
          <select data-payment-select="${student.id}">
            <option value="20" ${rate === 20 ? "selected" : ""}>20%</option>
            <option value="30" ${rate === 30 ? "selected" : ""}>30%</option>
            <option value="55" ${rate === 55 ? "selected" : ""}>55%</option>
          </select>
        </td>
        <td>
          <button class="btn btn--ghost btn--small" data-action="update-payment" data-id="${student.id}">
            Mettre à jour
          </button>
        </td>
      </tr>
    `;
  });
  els.overviewPaymentsBody.innerHTML = rows.length
    ? rows.join("")
    : "<tr><td colspan=\"4\">Aucune donnée</td></tr>";
};

const renderCoursesStudentsTable = () => {
  const filterCourseId = els.courseTableFilter.value;
  const filterStudentId = els.courseStudentFilter.value;
  const stats = state.courseStats || [];
  const rows = [];
  stats.forEach((course) => {
    if (filterCourseId && String(course.courseId) !== String(filterCourseId)) return;
    course.students.forEach((student) => {
      if (filterStudentId && String(student.studentId) !== String(filterStudentId)) return;
      rows.push(`
        <tr>
          <td>${course.courseCode}</td>
          <td>${student.firstName} ${student.lastName}</td>
          <td>${student.courseAverage.toFixed(2)}</td>
          <td>${student.overallAverage.toFixed(2)}</td>
        </tr>
      `);
    });
  });
  els.coursesStudentsTable.innerHTML = rows.length
    ? rows.join("")
    : "<tr><td colspan=\"4\">Aucune donnée</td></tr>";
};

const renderEnrollmentsTable = () => {
  const filterCourseId = els.enrollmentCourseFilter.value;
  const filterGender = els.enrollmentGenderFilter.value;
  const filterPayment = els.enrollmentPaymentFilter.value;
  const enrollments = state.enrollments || [];
  const filtered = enrollments.filter((enroll) => {
    if (!filterCourseId) return true;
    return String(enroll.courseId) === String(filterCourseId);
  })
    .filter((enroll) => {
      if (!filterGender) return true;
      return enroll.gender === filterGender;
    })
    .filter((enroll) => {
      if (!filterPayment) return true;
      return String(enroll.paymentRate) === String(filterPayment);
    });
  if (!filtered.length) {
    els.enrollmentsTableBody.innerHTML = "<tr><td colspan=\"7\">Aucune donnée</td></tr>";
    return;
  }
  els.enrollmentsTableBody.innerHTML = filtered
    .map(
      (enroll) => `
      <tr>
        <td>#${enroll.id}</td>
        <td>${enroll.studentName}</td>
        <td>${enroll.gender || "--"}</td>
        <td>${enroll.nationality || "--"}</td>
        <td>${enroll.paymentRate ?? "--"}%</td>
        <td>${enroll.courseCode}</td>
        <td>${new Date(enroll.enrolledAt).toLocaleString("fr-FR")}</td>
      </tr>
    `
    )
    .join("");
};

const renderBulletin = async () => {
  const studentId = els.bulletinStudent.value;
  if (!studentId) {
    els.bulletinBody.innerHTML = "<tr><td colspan=\"3\">Aucune donnée</td></tr>";
    els.bulletinAverage.textContent = "Moyenne globale: --";
    return;
  }

  const enrollments = (state.enrollments || []).filter((enroll) => String(enroll.studentId) === String(studentId));
  if (!enrollments.length) {
    els.bulletinBody.innerHTML = "<tr><td colspan=\"3\">Aucune inscription</td></tr>";
    els.bulletinAverage.textContent = "Moyenne globale: 0.00";
    return;
  }

  const gradesPage = await request(withSemester(`${api.grades}/student/${studentId}?page=0&size=200&sort=id,asc`));
  const grades = gradesPage.content || [];
  const byCourse = grades.reduce((acc, grade) => {
    acc[grade.courseId] = acc[grade.courseId] || [];
    acc[grade.courseId].push(grade.value);
    return acc;
  }, {});

  let sumCourseAvg = 0;
  const rows = enrollments.map((enroll) => {
    const courseGrades = byCourse[enroll.courseId] || [];
    const avg = courseGrades.length
      ? courseGrades.reduce((a, b) => a + b, 0) / courseGrades.length
      : 0;
    sumCourseAvg += avg;
    return `
      <tr>
        <td>${enroll.courseCode}</td>
        <td>${courseGrades.join(", ") || "--"}</td>
        <td>${avg.toFixed(2)}</td>
      </tr>
    `;
  });

  const overall = sumCourseAvg / enrollments.length;
  els.bulletinAverage.textContent = `Moyenne globale: ${overall.toFixed(2)}`;
  els.bulletinBody.innerHTML = rows.join("");
};

const exportTableCsv = (tableId, filename) => {
  const tbody = document.getElementById(tableId);
  if (!tbody) return;
  const table = tbody.closest("table");
  if (!table) return;
  const rows = Array.from(table.querySelectorAll("tr"));
  const csv = rows
    .map((row) =>
      Array.from(row.querySelectorAll("th, td"))
        .map((cell) => `"${cell.textContent.trim().replace(/\"/g, '""')}"`)
        .join(",")
    )
    .join("\n");
  const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
  const link = document.createElement("a");
  link.href = URL.createObjectURL(blob);
  link.download = filename;
  link.click();
};

const printTable = (tableId, title) => {
  const tbody = document.getElementById(tableId);
  if (!tbody) return;
  const table = tbody.closest("table");
  if (!table) return;
  const win = window.open("", "_blank");
  win.document.write(`<h2>${title}</h2>`);
  win.document.write(table.outerHTML);
  win.document.close();
  win.focus();
  win.print();
};

const updateGradeCourseOptions = () => {
  const studentId = els.gradeStudentSelect.value;
  const studentEnrollments = (state.enrollments || []).filter((enroll) => String(enroll.studentId) === String(studentId));
  if (!studentEnrollments.length) {
    els.gradeCourseSelect.innerHTML = `<option value="">Cours de l’étudiant</option>`;
    return;
  }
  els.gradeCourseSelect.innerHTML = `
    <option value="">Cours de l’étudiant</option>
    ${studentEnrollments.map((enroll) => `<option value="${enroll.courseId}">${enroll.courseCode}</option>`).join("")}
  `;
};

const buildCourseMultiSelect = () => {
  if (!els.courseMulti || !els.registrationCourse) return;
  const options = Array.from(els.registrationCourse.options).filter((option) => option.value);
  els.courseOptions.innerHTML = options
    .map(
      (option) => `
      <label class="multiselect__option">
        <input type="checkbox" value="${option.value}" />
        ${option.textContent}
      </label>
    `
    )
    .join("");

  els.courseOptions.querySelectorAll("input[type=checkbox]").forEach((checkbox) => {
    checkbox.addEventListener("change", () => {
      const option = els.registrationCourse.querySelector(`option[value="${checkbox.value}"]`);
      if (option) option.selected = checkbox.checked;
      updateCourseMultiSelect();
    });
  });

  updateCourseMultiSelect();
};

const updateCourseMultiSelect = () => {
  if (!els.courseMulti || !els.registrationCourse) return;
  const selected = Array.from(els.registrationCourse.selectedOptions).filter((opt) => opt.value);
  els.courseToggle.textContent = selected.length ? `${selected.length} cours sélectionnés` : "Choisir des cours";
  const selectedIds = new Set(selected.map((opt) => opt.value));
  els.courseTags.innerHTML = selected.length
    ? selected
        .map(
          (opt) => `
        <span class="multiselect__tag">
          ${opt.textContent}
          <button type="button" data-value="${opt.value}">×</button>
        </span>
      `
        )
        .join("")
    : `<span class="muted">Aucun cours sélectionné</span>`;

  els.courseOptions.querySelectorAll("input[type=checkbox]").forEach((checkbox) => {
    checkbox.checked = selectedIds.has(checkbox.value);
  });
};
const closeEditModal = () => {
  els.editModal.classList.remove("active");
};

document.querySelectorAll(".nav__link").forEach((button) => {
  button.addEventListener("click", () => switchView(button.dataset.view));
});

document.getElementById("refreshAll").addEventListener("click", async () => {
  await initData();
  log("Données rafraîchies");
});

document.getElementById("seedData").addEventListener("click", async () => {
  try {
    await request("/api/admin/seed", { method: "POST" });
    await initData();
    log("Données rechargées depuis data.sql");
  } catch (err) {
    log(`Erreur data.sql: ${err.message}`);
  }
});

document.getElementById("migrateLegacy").addEventListener("click", async () => {
  try {
    const semester = getSemester();
    await request(`/api/admin/migrate-legacy?semester=${encodeURIComponent(semester)}`, { method: "POST" });
    await initData();
    log(`Anciennes données restaurées pour ${semester}`);
  } catch (err) {
    log(`Erreur migration: ${err.message}`);
  }
});

document.getElementById("downloadAll").addEventListener("click", () => {
  window.open("/api/exports/all.zip", "_blank");
});

document.getElementById("studentForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  const payload = {
    firstName: form.firstName.value.trim(),
    lastName: form.lastName.value.trim(),
    email: form.email.value.trim(),
    gender: form.gender.value,
    nationality: form.nationality.value.trim(),
  };
  try {
    await request(api.students, { method: "POST", body: JSON.stringify(payload) });
    form.reset();
    updateCourseMultiSelect();
    await initData();
    log(`Étudiant créé: ${payload.firstName} ${payload.lastName}`);
  } catch (err) {
    log(`Erreur étudiant: ${err.message}`);
  }
});

document.getElementById("courseForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  const payload = {
    name: form.name.value.trim(),
    code: form.code.value.trim(),
  };
  try {
    await request(api.courses, { method: "POST", body: JSON.stringify(payload) });
    form.reset();
    updateCourseMultiSelect();
    await initData();
    log(`Cours créé: ${payload.code}`);
  } catch (err) {
    log(`Erreur cours: ${err.message}`);
  }
});

document.getElementById("gradeForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  const payload = {
    value: Number(form.value.value),
    studentId: Number(form.studentId.value),
    courseId: Number(form.courseId.value),
    semester: getSemester(),
  };
  try {
    await request(api.grades, { method: "POST", body: JSON.stringify(payload) });
    form.reset();
    updateCourseMultiSelect();
    await initData();
    log(`Note ajoutée: ${payload.value}`);
  } catch (err) {
    log(`Erreur note: ${err.message}`);
  }
});

document.getElementById("registrationForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  const selectedCourses = Array.from(form.courseId.selectedOptions).map((option) => Number(option.value));
  if (!selectedCourses.length) {
    log("Choisir au moins un cours.");
    return;
  }
  const payload = {
    firstName: form.firstName.value.trim(),
    lastName: form.lastName.value.trim(),
    email: form.email.value.trim(),
    gender: form.gender.value,
    nationality: form.nationality.value.trim(),
    paymentRate: Number(form.paymentRate.value),
    courseIds: selectedCourses,
    semester: getSemester(),
  };
  try {
    await request(api.registrations, { method: "POST", body: JSON.stringify(payload) });
    form.reset();
    updateCourseMultiSelect();
    await initData();
    log(`Inscription créée: ${payload.firstName} ${payload.lastName}`);
  } catch (err) {
    log(`Erreur inscription: ${err.message}`);
  }
});

document.addEventListener("click", async (event) => {
  const button = event.target.closest("button[data-action]");
  if (!button) return;
  const action = button.dataset.action;
  const id = Number(button.dataset.id);
  try {
    if (action === "edit-course") {
      openEditModal("course", id);
    }
    if (action === "delete-course") {
      if (!confirm("Supprimer ce cours ?")) return;
      await request(`${api.courses}/${id}`, { method: "DELETE" });
      await initData();
      log(`Cours supprimé #${id}`);
    }
  } catch (err) {
    log(`Erreur cours: ${err.message}`);
  }
});

els.studentsTableBody.addEventListener("click", async (event) => {
  const button = event.target.closest("button[data-action]");
  if (!button) return;
  const action = button.dataset.action;
  const id = Number(button.dataset.id);
  try {
    if (action === "edit-student") {
      openEditModal("student", id);
    }
    if (action === "delete-student") {
      if (!confirm("Supprimer cet étudiant ?")) return;
      await request(`${api.students}/${id}`, { method: "DELETE" });
      await initData();
      log(`Étudiant supprimé #${id}`);
    }
  } catch (err) {
    log(`Erreur étudiant: ${err.message}`);
  }
});

if (els.overviewPaymentsBody) {
  els.overviewPaymentsBody.addEventListener("click", async (event) => {
    const button = event.target.closest("button[data-action=\"update-payment\"]");
    if (!button) return;
    const id = Number(button.dataset.id);
    const select = els.overviewPaymentsBody.querySelector(`select[data-payment-select="${id}"]`);
    const paymentRate = select ? Number(select.value) : null;
    try {
      await request(`${api.students}/${id}/payment`, {
        method: "PATCH",
        body: JSON.stringify({ paymentRate }),
      });
      await initData();
      log(`Paiement mis à jour #${id}`);
    } catch (err) {
      log(`Erreur paiement: ${err.message}`);
    }
  });
}

document.getElementById("editForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const type = els.editModal.dataset.type;
  const id = Number(els.editModal.dataset.id);
  const form = event.currentTarget;
  try {
    if (type === "student") {
      const payload = {
        firstName: form.firstName.value.trim(),
        lastName: form.lastName.value.trim(),
        email: form.email.value.trim(),
        gender: form.gender.value,
        nationality: form.nationality.value.trim(),
      };
      await request(`${api.students}/${id}`, { method: "PUT", body: JSON.stringify(payload) });
      log(`Étudiant modifié #${id}`);
    }
    if (type === "course") {
      const payload = {
        name: form.name.value.trim(),
        code: form.code.value.trim(),
      };
      await request(`${api.courses}/${id}`, { method: "PUT", body: JSON.stringify(payload) });
      log(`Cours modifié #${id}`);
    }
    await initData();
  } catch (err) {
    log(`Erreur modification: ${err.message}`);
  } finally {
    form.reset();
    updateCourseMultiSelect();
    closeEditModal();
  }
});

document.getElementById("cancelEdit").addEventListener("click", closeEditModal);

document.getElementById("loginForm").addEventListener("submit", (event) => {
  event.preventDefault();
  localStorage.setItem("studentGradesAuth", "true");
  els.loginModal.style.display = "none";
});

if (els.courseToggle) {
  els.courseToggle.addEventListener("click", () => {
    els.courseMulti.classList.toggle("open");
  });
}

if (els.courseTags) {
  els.courseTags.addEventListener("click", (event) => {
    const button = event.target.closest("button[data-value]");
    if (!button) return;
    const option = els.registrationCourse.querySelector(`option[value="${button.dataset.value}"]`);
    if (option) option.selected = false;
    updateCourseMultiSelect();
  });
}

document.addEventListener("click", (event) => {
  if (!els.courseMulti) return;
  if (els.courseMulti.contains(event.target)) return;
  els.courseMulti.classList.remove("open");
});


els.studentSearch.addEventListener("input", renderStudentsTable);
els.studentGenderFilter.addEventListener("change", renderStudentsTable);
els.studentNationalityFilter.addEventListener("input", renderStudentsTable);
els.courseTableFilter.addEventListener("change", renderCoursesStudentsTable);
els.courseStudentFilter.addEventListener("change", renderCoursesStudentsTable);
els.enrollmentCourseFilter.addEventListener("change", renderEnrollmentsTable);
els.enrollmentGenderFilter.addEventListener("change", renderEnrollmentsTable);
els.enrollmentPaymentFilter.addEventListener("change", renderEnrollmentsTable);
els.gradeStudentSelect.addEventListener("change", updateGradeCourseOptions);
els.bulletinStudent.addEventListener("change", renderBulletin);

document.getElementById("exportStudentsCsv").addEventListener("click", () => {
  exportTableCsv("studentsTableBody", "students.csv");
});
document.getElementById("exportCoursesCsv").addEventListener("click", () => {
  exportTableCsv("coursesStudentsTable", "courses_students.csv");
});
document.getElementById("exportEnrollmentsCsv").addEventListener("click", () => {
  exportTableCsv("enrollmentsTableBody", "enrollments.csv");
});
document.getElementById("printStudents").addEventListener("click", () => {
  window.open("/api/exports/students.xlsx", "_blank");
});
document.getElementById("printCourses").addEventListener("click", () => {
  window.open("/api/exports/courses-students.xlsx", "_blank");
});
document.getElementById("printEnrollments").addEventListener("click", () => {
  window.open("/api/exports/enrollments.xlsx", "_blank");
});

document.getElementById("exportBulletin").addEventListener("click", () => {
  const studentId = els.bulletinStudent.value;
  if (!studentId) {
    log("Choisir un étudiant pour exporter le bulletin.");
    return;
  }
  window.open(`/api/exports/bulletin/${studentId}.pdf`, "_blank");
});

const initData = async () => {
  await loadSemesters();
  await Promise.all([
    loadOverview(),
    loadStudents(),
    loadCourses(),
    loadRankings(),
    loadStats(),
    loadEnrollments(),
    loadAllCourseStats(),
  ]);
};

const init = async () => {
  if (els.semesterSelect) {
    const storedSemester = normalizeSemester(localStorage.getItem("studentGradesSemester") || "2026-S1");
    els.semesterSelect.value = storedSemester;
    els.semesterSelect.addEventListener("change", async () => {
      const normalized = normalizeSemester(els.semesterSelect.value);
      els.semesterSelect.value = normalized;
      localStorage.setItem("studentGradesSemester", normalized);
      await initData();
      log(`Semestre actif: ${normalized}`);
    });
  }
  if (els.createSemester) {
    els.createSemester.addEventListener("click", async () => {
      const code = prompt("Nouveau semestre (ex: 2027-S1)");
      if (!code) return;
      try {
        const normalized = normalizeSemester(code);
        await request(api.semesters, { method: "POST", body: JSON.stringify({ code: normalized }) });
        localStorage.setItem("studentGradesSemester", normalized);
        await initData();
        log(`Semestre créé: ${normalized}`);
      } catch (err) {
        log(`Erreur semestre: ${err.message}`);
      }
    });
  }
  if (localStorage.getItem("studentGradesAuth") === "true") {
    els.loginModal.style.display = "none";
  }
  await checkServer();
  await initData();
  updateViewMeta("overview");
};

init();

window.addEventListener("resize", () => {
  const activeView = document.querySelector(".view.active");
  if (activeView && activeView.dataset.view === "stats") {
    loadStats();
  }
});









