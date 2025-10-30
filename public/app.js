// Particle Animation
const canvas = document.getElementById('particleCanvas');
const ctx = canvas.getContext('2d');

canvas.width = window.innerWidth;
canvas.height = window.innerHeight;

const particles = [];
const particleCount = 150;

class Particle {
  constructor() {
    this.x = Math.random() * canvas.width;
    this.y = Math.random() * canvas.height;
    this.size = Math.random() * 2 + 1;
    this.speedX = (Math.random() - 0.5) * 10;
    this.speedY = (Math.random() - 0.5) * 10;
    this.opacity = Math.random() * 0.5 + 0.3;
  }

  update() {
    this.x += this.speedX * 0.1;
    this.y += this.speedY * 0.1;

    if (this.x < 0) this.x = canvas.width;
    if (this.x > canvas.width) this.x = 0;
    if (this.y < 0) this.y = canvas.height;
    if (this.y > canvas.height) this.y = 0;
  }

  draw() {
    ctx.fillStyle = `rgba(255, 255, 255, ${this.opacity})`;
    ctx.beginPath();
    ctx.arc(this.x, this.y, this.size, 0, Math.PI * 2);
    ctx.fill();
  }
}

for (let i = 0; i < particleCount; i++) {
  particles.push(new Particle());
}

function animateParticles() {
  ctx.clearRect(0, 0, canvas.width, canvas.height);
  
  particles.forEach(particle => {
    particle.update();
    particle.draw();
  });

  requestAnimationFrame(animateParticles);
}

animateParticles();

window.addEventListener('resize', () => {
  canvas.width = window.innerWidth;
  canvas.height = window.innerHeight;
});

// Navigation
function navigateTo(pageId) {
  document.querySelectorAll('.page').forEach(page => page.classList.remove('active'));
  document.getElementById(pageId).classList.add('active');
  
  if (pageId === 'teacher-dashboard') loadTeacherDashboard();
  if (pageId === 'student-dashboard') loadStudentDashboard();
  if (pageId === 'teacher-profile') loadTeacherProfile();
  if (pageId === 'student-profile') loadStudentProfile();
  if (pageId === 'mark-attendance') loadAttendance();
  if (pageId === 'quiz-list') loadQuizList();
  if (pageId === 'create-quiz') resetQuizForm();
  if (pageId === 'manage-quizzes') loadManageQuizzes();
  if (pageId === 'screenshot-detection') loadScreenshotLogs();
}

// Toast
function showToast(message, isError = false) {
  const toast = document.getElementById('toast');
  toast.textContent = message;
  toast.className = 'toast show' + (isError ? ' error' : '');
  setTimeout(() => toast.classList.remove('show'), 3000);
}

// Authentication
async function handleLogin(event, role) {
  event.preventDefault();
  
  const username = document.getElementById(`${role}-username`).value.trim();
  const password = document.getElementById(`${role}-password`).value.trim();
  
  try {
    const response = await fetch('api.php?action=login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password, role })
    });
    
    const result = await response.json();
    
    if (result.success) {
      localStorage.setItem('currentUser', JSON.stringify(result.user));
      showToast(`Welcome back, ${username}!`);
      
      // Initialize screenshot detection for students after login
      if (role === 'student') {
        setTimeout(() => setupScreenshotDetection(), 100);
      }
      
      navigateTo(`${role}-dashboard`);
    } else {
      showToast(result.message || `Invalid credentials or not a ${role} account`, true);
    }
  } catch (error) {
    // Fallback to localStorage for demo
    const users = JSON.parse(localStorage.getItem('users') || '[]');
    const user = users.find(u => 
      u.username === username && 
      u.password === password && 
      u.role === role
    );
    
    if (user) {
      localStorage.setItem('currentUser', JSON.stringify(user));
      showToast(`Welcome back, ${username}!`);
      
      // Initialize screenshot detection for students after login
      if (role === 'student') {
        setTimeout(() => setupScreenshotDetection(), 100);
      }
      
      navigateTo(`${role}-dashboard`);
    } else {
      showToast(`Invalid credentials or not a ${role} account`, true);
    }
  }
}

async function handleRegister(event) {
  event.preventDefault();
  
  const username = document.getElementById('reg-username').value.trim();
  const email = document.getElementById('reg-email').value.trim();
  const password = document.getElementById('reg-password').value.trim();
  const role = document.querySelector('input[name="role"]:checked').value;
  
  if (!username || !email || !password) {
    showToast('All fields are required', true);
    return;
  }
  
  try {
    const response = await fetch('api.php?action=register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, email, password, full_name: username })
    });
    
    const result = await response.json();
    
    if (result.success) {
      showToast('Registration successful!');
      navigateTo(`${role}-login`);
    } else {
      showToast(result.message || 'Registration failed', true);
    }
  } catch (error) {
    // Fallback to localStorage for demo
    const users = JSON.parse(localStorage.getItem('users') || '[]');
    
    if (users.find(u => u.username === username)) {
      showToast('Username already taken', true);
      return;
    }
    
    users.push({ username, email, password, role, full_name: username });
    localStorage.setItem('users', JSON.stringify(users));
    
    showToast('Registration successful!');
    navigateTo(`${role}-login`);
  }
}

function handleLogout() {
  localStorage.removeItem('currentUser');
  showToast('Logged out successfully');
  navigateTo('landing-page');
}

// Dashboard
function loadTeacherDashboard() {
  const user = JSON.parse(localStorage.getItem('currentUser') || '{}');
  if (!user.username || user.role !== 'teacher') {
    navigateTo('teacher-login');
    return;
  }
  document.getElementById('teacher-name').textContent = user.username;
}

function loadStudentDashboard() {
  const user = JSON.parse(localStorage.getItem('currentUser') || '{}');
  if (!user.username || user.role !== 'student') {
    navigateTo('student-login');
    return;
  }
  document.getElementById('student-name').textContent = user.full_name || user.username;
  
  // Initialize screenshot detection for students
  setupScreenshotDetection();
}

function loadTeacherProfile() {
  const user = JSON.parse(localStorage.getItem('currentUser') || '{}');
  document.getElementById('teacher-profile-username').textContent = user.username;
  document.getElementById('teacher-profile-email').textContent = user.email;
}

function loadStudentProfile() {
  const user = JSON.parse(localStorage.getItem('currentUser') || '{}');
  document.getElementById('student-profile-username').textContent = user.username;
  document.getElementById('student-profile-email').textContent = user.email;
}

// Quiz Creation
let questionCount = 0;
let editQuestionCount = 0;

function resetQuizForm() {
  document.getElementById('quiz-title').value = '';
  document.getElementById('quiz-description').value = '';
  document.getElementById('quiz-duration').value = '10';
  document.getElementById('questions-container').innerHTML = '';
  questionCount = 0;
}

function addQuestion() {
  const container = document.getElementById('questions-container');
  questionCount++;
  
  const questionHtml = `
    <div class="question-card" data-question="${questionCount}">
      <button type="button" class="remove-question" onclick="removeQuestion(${questionCount})">Remove</button>
      
      <label>Question ${questionCount}</label>
      <input type="text" class="question-text" placeholder="Enter question" required />
      
      <label>Question Type</label>
      <select class="question-type" onchange="toggleQuestionType(${questionCount})" required>
        <option value="multiple-choice">Multiple Choice</option>
        <option value="fill-blank">Fill in the Blanks</option>
      </select>
      
      <div class="multiple-choice-options">
        <label>Option A</label>
        <input type="text" class="option-a" placeholder="Option A" />
        
        <label>Option B</label>
        <input type="text" class="option-b" placeholder="Option B" />
        
        <label>Option C</label>
        <input type="text" class="option-c" placeholder="Option C" />
        
        <label>Option D</label>
        <input type="text" class="option-d" placeholder="Option D" />
        
        <label>Correct Answer</label>
        <select class="correct-answer">
          <option value="A">Option A</option>
          <option value="B">Option B</option>
          <option value="C">Option C</option>
          <option value="D">Option D</option>
        </select>
      </div>
      
      <div class="fill-blank-options" style="display: none;">
        <label>Correct Answer(s)</label>
        <input type="text" class="fill-blank-answer" placeholder="Enter correct answer (separate multiple answers with |)" />
        <small>For multiple correct answers, separate with | (e.g., "answer1|answer2")</small>
        
        <label>Case Sensitive?</label>
        <select class="case-sensitive">
          <option value="false">No (recommended)</option>
          <option value="true">Yes</option>
        </select>
      </div>
    </div>
  `;
  
  container.insertAdjacentHTML('beforeend', questionHtml);
}

function toggleQuestionType(questionId) {
  const questionCard = document.querySelector(`[data-question="${questionId}"]`);
  const questionType = questionCard.querySelector('.question-type').value;
  const mcOptions = questionCard.querySelector('.multiple-choice-options');
  const fbOptions = questionCard.querySelector('.fill-blank-options');
  
  if (questionType === 'multiple-choice') {
    mcOptions.style.display = 'block';
    fbOptions.style.display = 'none';
    // Make MC fields required
    questionCard.querySelectorAll('.option-a, .option-b, .option-c, .option-d').forEach(input => {
      input.required = true;
    });
    questionCard.querySelector('.correct-answer').required = true;
    questionCard.querySelector('.fill-blank-answer').required = false;
  } else {
    mcOptions.style.display = 'none';
    fbOptions.style.display = 'block';
    // Make FB fields required
    questionCard.querySelectorAll('.option-a, .option-b, .option-c, .option-d').forEach(input => {
      input.required = false;
    });
    questionCard.querySelector('.correct-answer').required = false;
    questionCard.querySelector('.fill-blank-answer').required = true;
  }
}

function removeQuestion(id) {
  const question = document.querySelector(`[data-question="${id}"]`);
  if (question) question.remove();
}

function addEditQuestion() {
  const container = document.getElementById('edit-questions-container');
  editQuestionCount++;
  
  const questionHtml = `
    <div class="question-card" data-question="${editQuestionCount}">
      <button type="button" class="remove-question" onclick="removeEditQuestion(${editQuestionCount})">Remove</button>
      
      <label>Question ${editQuestionCount}</label>
      <input type="text" class="question-text" placeholder="Enter question" required />
      
      <label>Option A</label>
      <input type="text" class="option-a" placeholder="Option A" required />
      
      <label>Option B</label>
      <input type="text" class="option-b" placeholder="Option B" required />
      
      <label>Option C</label>
      <input type="text" class="option-c" placeholder="Option C" required />
      
      <label>Option D</label>
      <input type="text" class="option-d" placeholder="Option D" required />
      
      <label>Correct Answer</label>
      <select class="correct-answer" required>
        <option value="A">Option A</option>
        <option value="B">Option B</option>
        <option value="C">Option C</option>
        <option value="D">Option D</option>
      </select>
    </div>
  `;
  
  container.insertAdjacentHTML('beforeend', questionHtml);
}

function removeEditQuestion(id) {
  const question = document.querySelector(`#edit-questions-container [data-question="${id}"]`);
  if (question) question.remove();
}

async function handleCreateQuiz(event) {
  event.preventDefault();
  
  const title = document.getElementById('quiz-title').value.trim();
  const description = document.getElementById('quiz-description').value.trim();
  const duration = parseInt(document.getElementById('quiz-duration').value);
  
  const questionCards = document.querySelectorAll('.question-card');
  
  if (questionCards.length === 0) {
    showToast('Please add at least one question', true);
    return;
  }
  
  const questions = [];
  questionCards.forEach(card => {
    const questionType = card.querySelector('.question-type').value;
    const questionData = {
      question: card.querySelector('.question-text').value,
      type: questionType,
      points: 1
    };
    
    if (questionType === 'multiple-choice') {
      questionData.options = [
        card.querySelector('.option-a').value,
        card.querySelector('.option-b').value,
        card.querySelector('.option-c').value,
        card.querySelector('.option-d').value
      ];
      questionData.correct = card.querySelector('.correct-answer').value;
    } else if (questionType === 'fill-blank') {
      const answers = card.querySelector('.fill-blank-answer').value;
      const caseSensitive = card.querySelector('.case-sensitive').value === 'true';
      questionData.correct_answers = answers.split('|').map(ans => ans.trim());
      questionData.case_sensitive = caseSensitive;
    }
    
    questions.push(questionData);
  });
  
  const user = JSON.parse(localStorage.getItem('currentUser') || '{}');
  
  try {
    const response = await fetch('api.php?action=createQuiz', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        title,
        description,
        time_limit: duration,
        difficulty: 'MEDIUM',
        created_by: user.user_id || 1,
        questions
      })
    });
    
    const result = await response.json();
    
    if (result.success) {
      showToast('Quiz created successfully!');
      navigateTo('teacher-dashboard');
    } else {
      showToast(result.message || 'Failed to create quiz', true);
    }
  } catch (error) {
    // Fallback to localStorage for demo
    const quizzes = JSON.parse(localStorage.getItem('quizzes') || '[]');
    
    quizzes.push({
      id: Date.now(),
      title,
      description,
      duration,
      questions,
      createdBy: user.username
    });
    
    localStorage.setItem('quizzes', JSON.stringify(quizzes));
    showToast('Quiz created successfully!');
    navigateTo('teacher-dashboard');
  }
}

async function handleUpdateQuiz(event) {
  event.preventDefault();
  
  const quizId = document.getElementById('edit-quiz-id').value;
  const title = document.getElementById('edit-quiz-title').value.trim();
  const description = document.getElementById('edit-quiz-description').value.trim();
  const duration = parseInt(document.getElementById('edit-quiz-duration').value);
  
  const questionCards = document.querySelectorAll('#edit-questions-container .question-card');
  
  if (questionCards.length === 0) {
    showToast('Please add at least one question', true);
    return;
  }
  
  const questions = [];
  questionCards.forEach(card => {
    questions.push({
      question_id: card.dataset.questionId || null,
      question: card.querySelector('.question-text').value,
      options: [
        card.querySelector('.option-a').value,
        card.querySelector('.option-b').value,
        card.querySelector('.option-c').value,
        card.querySelector('.option-d').value
      ],
      correct: card.querySelector('.correct-answer').value,
      points: 1
    });
  });
  
  try {
    const response = await fetch('api.php?action=updateQuiz', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        quiz_id: quizId,
        title,
        description,
        time_limit: duration,
        questions
      })
    });
    
    const result = await response.json();
    
    if (result.success) {
      showToast('Quiz updated successfully!');
      navigateTo('manage-quizzes');
      loadManageQuizzes();
    } else {
      showToast(result.message || 'Failed to update quiz', true);
    }
  } catch (error) {
    // Fallback to localStorage
    const quizzes = JSON.parse(localStorage.getItem('quizzes') || '[]');
    const quizIndex = quizzes.findIndex(q => (q.id == quizId || q.quiz_id == quizId));
    
    if (quizIndex !== -1) {
      quizzes[quizIndex] = {
        ...quizzes[quizIndex],
        title,
        description,
        duration,
        time_limit: duration,
        questions: questions.map(q => ({
          question: q.question,
          options: q.options,
          correct: q.correct
        }))
      };
      
      localStorage.setItem('quizzes', JSON.stringify(quizzes));
      showToast('Quiz updated successfully!');
      navigateTo('manage-quizzes');
      loadManageQuizzes();
    } else {
      showToast('Quiz not found!', true);
    }
  }
}

// Manage Quizzes
async function loadManageQuizzes() {
  const container = document.getElementById('manage-quizzes-grid');
  
  try {
    // Try to get quizzes from database first
    const response = await fetch('api.php?action=getQuizzes');
    const quizzes = await response.json();
    
    if (quizzes && quizzes.length > 0) {
      container.innerHTML = quizzes.map(quiz => `
        <div class="manage-quiz-item">
          <div class="icon-wrapper gradient-student">
            <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/>
              <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/>
            </svg>
          </div>
          <h3>${quiz.title}</h3>
          ${quiz.description ? `<p>${quiz.description}</p>` : ''}
          <div class="quiz-meta">
            <div>📝 ${quiz.total_questions} questions</div>
            <div>⏱️ ${quiz.time_limit} min</div>
          </div>
          <div class="quiz-actions">
            <button class="btn btn-gradient btn-sm" onclick="editQuiz(${quiz.quiz_id})">Edit</button>
            <button class="btn btn-destructive btn-sm" onclick="showDeleteModal(${quiz.quiz_id})">Delete</button>
          </div>
        </div>
      `).join('');
    } else {
      throw new Error('No quizzes from database');
    }
  } catch (error) {
    // Fallback to localStorage
    const quizzes = JSON.parse(localStorage.getItem('quizzes') || '[]');
    
    if (quizzes.length === 0) {
      container.innerHTML = `
        <div class="empty-state">
          <h3>No quizzes created yet</h3>
          <p>Create your first quiz to get started</p>
          <button class="btn btn-gradient" onclick="navigateTo('create-quiz')">Create First Quiz</button>
        </div>
      `;
      return;
    }
    
    container.innerHTML = quizzes.map(quiz => `
      <div class="manage-quiz-item">
        <div class="icon-wrapper gradient-student">
          <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/>
            <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/>
          </svg>
        </div>
        <h3>${quiz.title}</h3>
        ${quiz.description ? `<p>${quiz.description}</p>` : ''}
        <div class="quiz-meta">
          <div>📝 ${quiz.questions ? quiz.questions.length : 0} questions</div>
          <div>⏱️ ${quiz.duration || quiz.time_limit} min</div>
        </div>
        <div class="quiz-actions">
          <button class="btn btn-gradient btn-sm" onclick="editQuiz(${quiz.id || quiz.quiz_id})">Edit</button>
          <button class="btn btn-destructive btn-sm" onclick="showDeleteModal(${quiz.id || quiz.quiz_id})">Delete</button>
        </div>
      </div>
    `).join('');
  }
}

let quizToDelete = null;

function showDeleteModal(quizId) {
  quizToDelete = quizId;
  document.getElementById('delete-modal').classList.add('show');
}

function closeDeleteModal() {
  quizToDelete = null;
  document.getElementById('delete-modal').classList.remove('show');
}

async function confirmDelete() {
  if (quizToDelete) {
    try {
      const response = await fetch('api.php?action=deleteQuiz', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ quiz_id: quizToDelete })
      });
      
      const result = await response.json();
      
      if (result.success) {
        showToast('Quiz deleted successfully from database!');
        closeDeleteModal();
        loadManageQuizzes();
      } else {
        showToast(result.message || 'Failed to delete quiz', true);
      }
    } catch (error) {
      // Fallback to localStorage
      const quizzes = JSON.parse(localStorage.getItem('quizzes') || '[]');
      const filtered = quizzes.filter(q => (q.id != quizToDelete && q.quiz_id != quizToDelete));
      localStorage.setItem('quizzes', JSON.stringify(filtered));
      showToast('Quiz deleted successfully');
      closeDeleteModal();
      loadManageQuizzes();
    }
  }
}

async function editQuiz(quizId) {
  try {
    // Get quiz data from database
    const response = await fetch(`api.php?action=getQuiz&id=${quizId}`);
    const quiz = await response.json();
    
    if (quiz && !quiz.error) {
      // Get questions for this quiz
      const questionsResponse = await fetch(`api.php?action=getQuestions&quiz_id=${quizId}`);
      const questions = await questionsResponse.json();
      
      // Populate edit form
      document.getElementById('edit-quiz-id').value = quiz.quiz_id;
      document.getElementById('edit-quiz-title').value = quiz.title;
      document.getElementById('edit-quiz-description').value = quiz.description || '';
      document.getElementById('edit-quiz-duration').value = quiz.time_limit;
      
      // Clear and populate questions
      const container = document.getElementById('edit-questions-container');
      container.innerHTML = '';
      editQuestionCount = 0;
      
      questions.forEach((q, index) => {
        editQuestionCount++;
        const questionHtml = `
          <div class="question-card" data-question="${editQuestionCount}" data-question-id="${q.question_id}">
            <button type="button" class="remove-question" onclick="removeEditQuestion(${editQuestionCount})">Remove</button>
            
            <label>Question ${editQuestionCount}</label>
            <input type="text" class="question-text" placeholder="Enter question" value="${q.question_text}" required />
            
            <label>Option A</label>
            <input type="text" class="option-a" placeholder="Option A" value="${q.option_a}" required />
            
            <label>Option B</label>
            <input type="text" class="option-b" placeholder="Option B" value="${q.option_b}" required />
            
            <label>Option C</label>
            <input type="text" class="option-c" placeholder="Option C" value="${q.option_c}" required />
            
            <label>Option D</label>
            <input type="text" class="option-d" placeholder="Option D" value="${q.option_d}" required />
            
            <label>Correct Answer</label>
            <select class="correct-answer" required>
              <option value="A" ${q.correct_answer === 'A' ? 'selected' : ''}>Option A</option>
              <option value="B" ${q.correct_answer === 'B' ? 'selected' : ''}>Option B</option>
              <option value="C" ${q.correct_answer === 'C' ? 'selected' : ''}>Option C</option>
              <option value="D" ${q.correct_answer === 'D' ? 'selected' : ''}>Option D</option>
            </select>
          </div>
        `;
        container.insertAdjacentHTML('beforeend', questionHtml);
      });
      
      navigateTo('edit-quiz');
    } else {
      throw new Error('Quiz not found in database');
    }
  } catch (error) {
    // Fallback to localStorage
    const quizzes = JSON.parse(localStorage.getItem('quizzes') || '[]');
    const quiz = quizzes.find(q => q.id === quizId || q.quiz_id === quizId);
    
    if (quiz) {
      document.getElementById('edit-quiz-id').value = quiz.id || quiz.quiz_id;
      document.getElementById('edit-quiz-title').value = quiz.title;
      document.getElementById('edit-quiz-description').value = quiz.description || '';
      document.getElementById('edit-quiz-duration').value = quiz.duration || quiz.time_limit;
      
      const container = document.getElementById('edit-questions-container');
      container.innerHTML = '';
      editQuestionCount = 0;
      
      quiz.questions.forEach((q, index) => {
        editQuestionCount++;
        const questionHtml = `
          <div class="question-card" data-question="${editQuestionCount}">
            <button type="button" class="remove-question" onclick="removeEditQuestion(${editQuestionCount})">Remove</button>
            
            <label>Question ${editQuestionCount}</label>
            <input type="text" class="question-text" placeholder="Enter question" value="${q.question}" required />
            
            <label>Option A</label>
            <input type="text" class="option-a" placeholder="Option A" value="${q.options[0]}" required />
            
            <label>Option B</label>
            <input type="text" class="option-b" placeholder="Option B" value="${q.options[1]}" required />
            
            <label>Option C</label>
            <input type="text" class="option-c" placeholder="Option C" value="${q.options[2]}" required />
            
            <label>Option D</label>
            <input type="text" class="option-d" placeholder="Option D" value="${q.options[3]}" required />
            
            <label>Correct Answer</label>
            <select class="correct-answer" required>
              <option value="A" ${q.correct === 'A' ? 'selected' : ''}>Option A</option>
              <option value="B" ${q.correct === 'B' ? 'selected' : ''}>Option B</option>
              <option value="C" ${q.correct === 'C' ? 'selected' : ''}>Option C</option>
              <option value="D" ${q.correct === 'D' ? 'selected' : ''}>Option D</option>
            </select>
          </div>
        `;
        container.insertAdjacentHTML('beforeend', questionHtml);
      });
      
      navigateTo('edit-quiz');
    } else {
      showToast('Quiz not found!', true);
    }
  }
}

// Attendance
async function loadAttendance() {
  const date = new Date().toISOString().split('T')[0];
  document.getElementById('attendance-date').textContent = new Date().toLocaleDateString();
  
  try {
    // Get all students from database
    const studentsResponse = await fetch('api.php?action=getStudents');
    const students = await studentsResponse.json();
    
    // Get today's attendance records
    const attendanceResponse = await fetch(`api.php?action=getAttendance&date=${date}`);
    const attendanceRecords = await attendanceResponse.json();
    
    const container = document.getElementById('students-list');
    
    if (students.length === 0) {
      container.innerHTML = '<p class="empty-state">No students registered yet</p>';
      return;
    }
    
    container.innerHTML = students.map(student => {
      const attendanceRecord = attendanceRecords.find(record => record.user_id === student.user_id);
      const isPresent = attendanceRecord && attendanceRecord.status === 'PRESENT';
      
      return `
        <div class="student-item">
          <div class="student-info">
            <input type="checkbox" id="student-${student.user_id}" 
                   data-user-id="${student.user_id}" 
                   data-username="${student.username}" 
                   ${isPresent ? 'checked' : ''} />
            <label for="student-${student.user_id}">
              <div class="student-name">${student.full_name || student.username}</div>
              <div class="student-email">${student.email}</div>
              ${attendanceRecord ? `<div class="attendance-status">Status: ${attendanceRecord.status}</div>` : ''}
            </label>
          </div>
        </div>
      `;
    }).join('');
  } catch (error) {
    // Fallback to localStorage
    const users = JSON.parse(localStorage.getItem('users') || '[]');
    const students = users.filter(u => u.role === 'student');
    
    const container = document.getElementById('students-list');
    
    if (students.length === 0) {
      container.innerHTML = '<p class="empty-state">No students registered yet</p>';
      return;
    }
    
    container.innerHTML = students.map(student => `
      <div class="student-item">
        <div class="student-info">
          <input type="checkbox" id="student-${student.username}" data-username="${student.username}" />
          <label for="student-${student.username}">
            <div class="student-name">${student.username}</div>
            <div class="student-email">${student.email}</div>
          </label>
        </div>
      </div>
    `).join('');
  }
}

async function saveAttendance() {
  const checkboxes = document.querySelectorAll('#students-list input[type="checkbox"]');
  const user = JSON.parse(localStorage.getItem('currentUser') || '{}');
  const date = new Date().toISOString().split('T')[0];
  
  let successCount = 0;
  let totalCount = checkboxes.length;
  
  try {
    for (const checkbox of checkboxes) {
      const userId = checkbox.dataset.userId || checkbox.dataset.username;
      const status = checkbox.checked ? 'PRESENT' : 'ABSENT';
      
      const response = await fetch('api.php?action=markAttendance', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          user_id: userId,
          quiz_id: null,
          status: status,
          marked_by: user.user_id || 1,
          notes: 'Manual attendance marking',
          date: date
        })
      });
      
      const result = await response.json();
      if (result.success) {
        successCount++;
      }
    }
    
    if (successCount === totalCount) {
      showToast('Attendance saved successfully to database!');
    } else {
      showToast(`Partial success: ${successCount}/${totalCount} records saved`);
    }
  } catch (error) {
    // Fallback to localStorage
    const attendance = {};
    checkboxes.forEach(cb => {
      attendance[cb.dataset.username] = cb.checked;
    });
    
    const records = JSON.parse(localStorage.getItem('attendance') || '[]');
    records.push({
      date: new Date().toLocaleDateString(),
      records: attendance,
      markedBy: user.username
    });
    
    localStorage.setItem('attendance', JSON.stringify(records));
    showToast('Attendance saved to local storage!');
  }
  
  navigateTo('teacher-dashboard');
}

// Quiz List
async function loadQuizList() {
  const container = document.getElementById('quizzes-grid');
  
  try {
    const response = await fetch('api.php?action=getQuizzes');
    const quizzes = await response.json();
    
    if (quizzes.length === 0) {
      container.innerHTML = `
        <div class="empty-state">
          <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/>
            <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/>
          </svg>
          <h3>No quizzes available</h3>
          <p>Check back later for new quizzes from your teachers</p>
        </div>
      `;
      return;
    }
    
    container.innerHTML = quizzes.map(quiz => `
      <div class="quiz-item" onclick="startQuiz(${quiz.quiz_id})">
        <div class="icon-wrapper gradient-student">
          <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/>
            <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/>
          </svg>
        </div>
        <h3>${quiz.title}</h3>
        ${quiz.description ? `<p>${quiz.description}</p>` : ''}
        <div class="quiz-meta">
          <div>📝 ${quiz.total_questions} questions</div>
          <div>⏱️ ${quiz.time_limit} min</div>
        </div>
        <button class="btn btn-student">Start Quiz</button>
      </div>
    `).join('');
  } catch (error) {
    // Fallback to localStorage for demo
    const quizzes = JSON.parse(localStorage.getItem('quizzes') || '[]');
    
    if (quizzes.length === 0) {
      container.innerHTML = `
        <div class="empty-state">
          <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/>
            <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/>
          </svg>
          <h3>No quizzes available</h3>
          <p>Check back later for new quizzes from your teachers</p>
        </div>
      `;
      return;
    }
    
    container.innerHTML = quizzes.map(quiz => `
      <div class="quiz-item" onclick="startQuiz(${quiz.id})">
        <div class="icon-wrapper gradient-student">
          <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/>
            <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/>
          </svg>
        </div>
        <h3>${quiz.title}</h3>
        ${quiz.description ? `<p>${quiz.description}</p>` : ''}
        <div class="quiz-meta">
          <div>📝 ${quiz.questions.length} questions</div>
          <div>⏱️ ${quiz.duration} min</div>
        </div>
        <button class="btn btn-student">Start Quiz</button>
      </div>
    `).join('');
  }
}

// Quiz Attempt
let currentQuiz = null;
let timeRemaining = 0;
let timerInterval = null;
let userAnswers = {};

async function startQuiz(quizId) {
  try {
    // Try to get quiz from database first
    const response = await fetch(`api.php?action=getQuiz&id=${quizId}`);
    const quizData = await response.json();
    
    if (quizData && !quizData.error) {
      // Get questions for this quiz
      const questionsResponse = await fetch(`api.php?action=getQuestions&quiz_id=${quizId}`);
      const questions = await questionsResponse.json();
      
      currentQuiz = {
        ...quizData,
        questions: questions.map(q => ({
          question: q.question_text,
          options: [q.option_a, q.option_b, q.option_c, q.option_d],
          correct: q.correct_answer
        }))
      };
    } else {
      throw new Error('Database not available');
    }
  } catch (error) {
    // Fallback to localStorage
    const quizzes = JSON.parse(localStorage.getItem('quizzes') || '[]');
    currentQuiz = quizzes.find(q => q.id === quizId || q.quiz_id === quizId);
  }
  
  if (!currentQuiz) {
    showToast('Quiz not found', true);
    return;
  }
  
  document.getElementById('attempt-title').textContent = currentQuiz.title;
  document.getElementById('attempt-description').textContent = currentQuiz.description || '';
  
  timeRemaining = (currentQuiz.duration || currentQuiz.time_limit || 10) * 60;
  userAnswers = {};
  
  updateTimer();
  updateProgress();
  
  const questionsList = document.getElementById('questions-list');
  questionsList.innerHTML = currentQuiz.questions.map((q, idx) => `
    <div class="question-item">
      <h3>${idx + 1}. ${q.question}</h3>
      ${q.options.map((opt, oIdx) => `
        <label class="option-label">
          <input type="radio" name="question-${idx}" value="${String.fromCharCode(65 + oIdx)}" 
                 onchange="selectAnswer(${idx}, '${String.fromCharCode(65 + oIdx)}')"/>
          <span><strong>${String.fromCharCode(65 + oIdx)}.</strong> ${opt}</span>
        </label>
      `).join('')}
    </div>
  `).join('');
  
  // Auto-mark attendance when quiz is started
  markAttendanceForQuiz();
  
  navigateTo('quiz-attempt');
  
  timerInterval = setInterval(() => {
    timeRemaining--;
    updateTimer();
    
    if (timeRemaining <= 0) {
      clearInterval(timerInterval);
      autoSubmitQuiz();
    }
  }, 1000);
}

function selectAnswer(questionIndex, answer) {
  userAnswers[questionIndex] = answer;
  updateProgress();
}

async function markAttendanceForQuiz() {
  const user = JSON.parse(localStorage.getItem('currentUser') || '{}');
  if (user.role === 'student') {
    try {
      const response = await fetch('api.php?action=markAttendance', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          user_id: user.user_id || 1,
          quiz_id: currentQuiz.quiz_id || currentQuiz.id,
          status: 'PRESENT',
          marked_by: user.user_id || 1,
          notes: `Auto-marked for quiz: ${currentQuiz.title}`,
          date: new Date().toISOString().split('T')[0]
        })
      });
      
      const result = await response.json();
      if (result.success) {
        showToast('Attendance marked automatically!');
      }
    } catch (error) {
      // Fallback to localStorage
      const attendance = JSON.parse(localStorage.getItem('attendance') || '[]');
      const today = new Date().toLocaleDateString();
      
      const todayRecord = attendance.find(record => record.date === today);
      
      if (todayRecord) {
        todayRecord.records[user.username] = true;
      } else {
        attendance.push({
          date: today,
          records: { [user.username]: true },
          markedBy: 'auto-quiz-attempt'
        });
      }
      
      localStorage.setItem('attendance', JSON.stringify(attendance));
      showToast('Attendance marked automatically!');
    }
  }
}

function updateTimer() {
  const minutes = Math.floor(timeRemaining / 60);
  const seconds = timeRemaining % 60;
  const timeString = `${minutes}:${seconds.toString().padStart(2, '0')}`;
  
  const timerElement = document.getElementById('timer');
  document.getElementById('time-left').textContent = timeString;
  
  if (timeRemaining < 60) {
    timerElement.classList.add('warning');
  } else {
    timerElement.classList.remove('warning');
  }
}

function updateProgress() {
  const answered = Object.keys(userAnswers).length;
  const total = currentQuiz.questions.length;
  const percentage = (answered / total) * 100;
  
  document.getElementById('progress-fill').style.width = percentage + '%';
  document.getElementById('progress-text').textContent = `${answered} / ${total}`;
}

function submitQuiz(event) {
  event.preventDefault();
  
  if (Object.keys(userAnswers).length !== currentQuiz.questions.length) {
    if (!confirm('You haven\'t answered all questions. Submit anyway?')) {
      return;
    }
  }
  
  clearInterval(timerInterval);
  calculateAndShowResults();
}

function autoSubmitQuiz() {
  showToast('Time\'s up! Quiz submitted automatically');
  calculateAndShowResults();
}

async function calculateAndShowResults() {
  let score = 0;
  
  currentQuiz.questions.forEach((q, idx) => {
    if (userAnswers[idx] === q.correct) {
      score++;
    }
  });
  
  const total = currentQuiz.questions.length;
  const percentage = (score / total) * 100;
  const user = JSON.parse(localStorage.getItem('currentUser') || '{}');
  
  // Try to save to database first
  try {
    const response = await fetch('api.php?action=submitQuiz', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        user_id: user.user_id || 1,
        quiz_id: currentQuiz.quiz_id || currentQuiz.id,
        answers: userAnswers,
        time_taken: ((currentQuiz.duration || currentQuiz.time_limit || 10) * 60) - timeRemaining
      })
    });
    
    const result = await response.json();
    if (result.success) {
      showToast('Quiz results saved to database!');
    }
  } catch (error) {
    console.log('Database save failed, using localStorage');
  }
  
  // Also save to localStorage for demo
  const results = JSON.parse(localStorage.getItem('results') || '[]');
  results.push({
    quizId: currentQuiz.quiz_id || currentQuiz.id,
    quizTitle: currentQuiz.title,
    username: user.username,
    score,
    total,
    percentage,
    date: new Date().toLocaleDateString()
  });
  localStorage.setItem('results', JSON.stringify(results));
  
  document.getElementById('score-fraction').textContent = `${score}/${total}`;
  document.getElementById('score-percentage').textContent = `${percentage.toFixed(0)}%`;
  
  let message = '';
  if (percentage >= 80) {
    message = '🌟 Excellent Work!';
  } else if (percentage >= 60) {
    message = '👍 Good Job!';
  } else if (percentage >= 40) {
    message = '💪 Keep Practicing!';
  } else {
    message = '📚 Need More Practice';
  }
  
  document.getElementById('score-message').textContent = message;
  
  navigateTo('quiz-result');
}

// Screenshot Detection
let screenshotLogs = JSON.parse(localStorage.getItem('screenshotLogs') || '[]');

function detectScreenshot() {
  const user = JSON.parse(localStorage.getItem('currentUser') || '{}');
  if (user.role === 'student') {
    const timestamp = new Date().toISOString().replace('T', ' ').substring(0, 19);
    const fullName = user.full_name || user.username || 'Unknown Student';
    const logEntry = {
      id: Date.now(),
      username: user.username || 'unknown',
      full_name: fullName,
      fullName: fullName, // Keep both for compatibility
      timestamp: timestamp,
      page: getCurrentPage(),
      userAgent: navigator.userAgent.substring(0, 100)
    };
    
    screenshotLogs.unshift(logEntry);
    localStorage.setItem('screenshotLogs', JSON.stringify(screenshotLogs));
    
    // Send to database with proper error handling
    console.log('Sending screenshot log to database:', logEntry);
    fetch('api.php?action=logScreenshot', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(logEntry)
    })
    .then(response => {
      console.log('Database response status:', response.status);
      return response.text(); // Get raw text first
    })
    .then(text => {
      console.log('Raw database response:', text);
      try {
        const result = JSON.parse(text);
        if (result.success) {
          console.log('✅ Screenshot logged to database successfully:', result.message);
          showToast('📸 Screenshot detected and saved to database!', true);
        } else {
          console.error('❌ Failed to log screenshot to database:', result.message);
          showToast('⚠️ Screenshot detected but database save failed!', true);
        }
      } catch (parseError) {
        console.error('❌ Database response parsing error:', parseError, 'Raw text:', text);
        showToast('⚠️ Screenshot detected - database connection issue!', true);
      }
    })
    .catch(error => {
      console.error('❌ Database connection error, screenshot saved locally only:', error);
      showToast('⚠️ Screenshot detected - saved locally only!', true);
    });
  }
}

function getCurrentPage() {
  const activePage = document.querySelector('.page:not([style*="display: none"])');
  return activePage ? activePage.id : 'unknown';
}

// Screenshot detection methods
function setupScreenshotDetection() {
  const user = JSON.parse(localStorage.getItem('currentUser') || '{}');
  console.log('Setting up screenshot detection for user:', user);
  
  if (user.role === 'student') {
    console.log('✅ User is student - initializing screenshot detection');
    
    // Method 1: Keyboard shortcuts
    document.addEventListener('keydown', function(e) {
      console.log('Key pressed:', e.key, 'Ctrl:', e.ctrlKey, 'Shift:', e.shiftKey, 'Meta:', e.metaKey, 'Alt:', e.altKey);
      
      // Print Screen key
      if (e.key === 'PrintScreen') {
        console.log('PrintScreen detected');
        detectScreenshot();
      }
      
      // Ctrl+Shift+S (some browsers)
      if (e.ctrlKey && e.shiftKey && e.key === 'S') {
        console.log('Ctrl+Shift+S detected');
        detectScreenshot();
      }
      
      // Windows+Shift+S (Windows Snipping Tool) - Windows key is detected differently
      if (e.shiftKey && e.key === 'S' && (e.metaKey || e.getModifierState('OS'))) {
        console.log('Windows+Shift+S detected');
        detectScreenshot();
      }
      
      // Alternative Windows key detection
      if (e.shiftKey && e.key.toLowerCase() === 's' && e.code === 'KeyS') {
        // Check if Windows key might be pressed (harder to detect)
        console.log('Potential Windows+Shift+S detected');
        detectScreenshot();
      }
      
      // Cmd+Shift+3/4/5 (Mac)
      if (e.metaKey && e.shiftKey && ['3', '4', '5'].includes(e.key)) {
        console.log('Mac screenshot shortcut detected');
        detectScreenshot();
      }
      
      // Alt+PrintScreen (Windows)
      if (e.altKey && e.key === 'PrintScreen') {
        console.log('Alt+PrintScreen detected');
        detectScreenshot();
      }
    });
    
    // Method 2: Visibility change (when user switches tabs)
    document.addEventListener('visibilitychange', function() {
      if (document.hidden) {
        // User might be taking screenshot or switched tabs
        setTimeout(() => {
          if (!document.hidden) {
            detectScreenshot();
          }
        }, 100);
      }
    });
    
    // Method 3: Focus events
    window.addEventListener('blur', function() {
      setTimeout(() => {
        if (document.hasFocus()) {
          detectScreenshot();
        }
      }, 200);
    });
    
    // Method 4: Page visibility API for screenshot detection
    let wasVisible = true;
    document.addEventListener('visibilitychange', function() {
      if (document.visibilityState === 'hidden') {
        wasVisible = false;
      } else if (document.visibilityState === 'visible' && !wasVisible) {
        // Page became visible again - might indicate screenshot
        console.log('Page visibility changed - potential screenshot');
        detectScreenshot();
        wasVisible = true;
      }
    });
    
    // Method 5: Add manual test button for debugging
    const testBtn = document.createElement('button');
    testBtn.textContent = '🔍 Test Screenshot';
    testBtn.style.cssText = 'position:fixed;top:10px;right:10px;z-index:9999;padding:10px;background:#ff4444;color:white;border:none;border-radius:5px;cursor:pointer;font-size:12px;';
    testBtn.onclick = () => {
      console.log('Manual screenshot test triggered by button');
      detectScreenshot();
    };
    document.body.appendChild(testBtn);
    
    console.log('✅ Screenshot detection setup complete with manual test button');
  }
}

// Teacher functions for screenshot management
function loadScreenshotLogs() {
  console.log('Loading screenshot logs...');
  
  fetch('api.php?action=getScreenshotLogs')
    .then(response => {
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      return response.json();
    })
    .then(logs => {
      console.log('Received logs from database:', logs);
      if (logs && Array.isArray(logs) && logs.length > 0) {
        // Merge database logs with local logs, removing duplicates
        const localLogs = JSON.parse(localStorage.getItem('screenshotLogs') || '[]');
        const allLogs = [...logs, ...localLogs];
        
        // Remove duplicates based on timestamp and username
        const uniqueLogs = allLogs.filter((log, index, self) => 
          index === self.findIndex(l => l.timestamp === log.timestamp && l.username === log.username)
        );
        
        screenshotLogs = uniqueLogs.sort((a, b) => new Date(b.created_at || b.timestamp) - new Date(a.created_at || a.timestamp));
        console.log('Total unique logs:', screenshotLogs.length);
      } else {
        console.log('No database logs found, using localStorage');
        screenshotLogs = JSON.parse(localStorage.getItem('screenshotLogs') || '[]');
      }
      displayScreenshotLogs();
    })
    .catch(error => {
      console.error('Failed to load screenshot logs from database:', error);
      showToast('Using local screenshot logs only - database connection failed', true);
      screenshotLogs = JSON.parse(localStorage.getItem('screenshotLogs') || '[]');
      displayScreenshotLogs();
    });
}

function displayScreenshotLogs() {
  const container = document.getElementById('screenshot-logs');
  const countElement = document.getElementById('screenshot-count');
  
  // Update statistics
  updateScreenshotStats();
  
  if (screenshotLogs.length === 0) {
    container.innerHTML = `
      <div class="empty-state">
        <h3>No screenshots detected</h3>
        <p>Students haven't taken any screenshots yet</p>
        <div class="empty-actions">
          <button class="btn btn-gradient" onclick="refreshScreenshotLogs()">Check for Updates</button>
        </div>
      </div>
    `;
    countElement.textContent = '0';
    return;
  }
  
  countElement.textContent = screenshotLogs.length;
  
  // Populate filter options
  populateFilterOptions();
  
  container.innerHTML = screenshotLogs.map(log => `
    <div class="screenshot-log-item" data-student="${log.username}" data-page="${log.page}">
      <div class="log-header">
        <div class="student-info">
          <strong>${log.full_name || log.fullName || log.username || 'Unknown Student'}</strong>
          <span class="username-small">(${log.username || 'unknown'})</span>
        </div>
        <div class="log-timestamp">${log.timestamp}</div>
      </div>
      <div class="log-details">
        <span class="log-page">📄 ${log.page}</span>
        <span class="log-id">ID: ${log.id}</span>
      </div>
    </div>
  `).join('');
}

function updateScreenshotStats() {
  const totalElement = document.getElementById('total-detections');
  const uniqueElement = document.getElementById('unique-students');
  const todayElement = document.getElementById('today-count');
  
  if (totalElement) totalElement.textContent = screenshotLogs.length;
  
  // Count unique students
  const uniqueStudents = new Set(screenshotLogs.map(log => log.username)).size;
  if (uniqueElement) uniqueElement.textContent = uniqueStudents;
  
  // Count today's screenshots
  const today = new Date().toDateString();
  const todayCount = screenshotLogs.filter(log => {
    const logDate = new Date(log.timestamp).toDateString();
    return logDate === today;
  }).length;
  if (todayElement) todayElement.textContent = todayCount;
}

function populateFilterOptions() {
  const studentFilter = document.getElementById('filter-student');
  const pageFilter = document.getElementById('filter-page');
  
  if (studentFilter) {
    const students = [...new Set(screenshotLogs.map(log => log.username))];
    studentFilter.innerHTML = '<option value="">All Students</option>' + 
      students.map(student => `<option value="${student}">${student}</option>`).join('');
  }
  
  if (pageFilter) {
    const pages = [...new Set(screenshotLogs.map(log => log.page))];
    pageFilter.innerHTML = '<option value="">All Pages</option>' + 
      pages.map(page => `<option value="${page}">${page}</option>`).join('');
  }
}

function filterLogs() {
  const studentFilter = document.getElementById('filter-student')?.value || '';
  const pageFilter = document.getElementById('filter-page')?.value || '';
  const logItems = document.querySelectorAll('.screenshot-log-item');
  
  logItems.forEach(item => {
    const student = item.dataset.student;
    const page = item.dataset.page;
    
    const matchesStudent = !studentFilter || student === studentFilter;
    const matchesPage = !pageFilter || page === pageFilter;
    
    if (matchesStudent && matchesPage) {
      item.style.display = 'block';
    } else {
      item.style.display = 'none';
    }
  });
}

function exportScreenshotLogs() {
  if (screenshotLogs.length === 0) {
    showToast('No data to export', true);
    return;
  }
  
  const csvContent = [
    ['Username', 'Full Name', 'Timestamp', 'Page', 'ID'].join(','),
    ...screenshotLogs.map(log => [
      log.username,
      log.fullName || log.full_name || '',
      log.timestamp,
      log.page,
      log.id
    ].join(','))
  ].join('\n');
  
  const blob = new Blob([csvContent], { type: 'text/csv' });
  const url = window.URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = `screenshot_logs_${new Date().toISOString().split('T')[0]}.csv`;
  a.click();
  window.URL.revokeObjectURL(url);
  
  showToast('Screenshot logs exported successfully!');
}

function refreshScreenshotLogs() {
  loadScreenshotLogs();
  showToast('Screenshot logs refreshed');
}

function clearScreenshotLogs() {
  if (confirm('Are you sure you want to clear all screenshot logs?')) {
    screenshotLogs = [];
    localStorage.setItem('screenshotLogs', JSON.stringify(screenshotLogs));
    
    // Clear from database too
    try {
      fetch('api.php?action=clearScreenshotLogs', { method: 'POST' });
    } catch (error) {
      console.log('Could not clear from database');
    }
    
    displayScreenshotLogs();
    showToast('Screenshot logs cleared');
  }
}

// Initialize
window.addEventListener('DOMContentLoaded', () => {
  // Create sample data if none exists
  if (!localStorage.getItem('users')) {
    const sampleUsers = [
      { username: 'teacher1', email: 'teacher@test.com', password: 'password123', role: 'teacher', user_id: 1, full_name: 'Teacher One' },
      { username: 'student1', email: 'student@test.com', password: 'password123', role: 'student', user_id: 2, full_name: 'Alice Johnson' },
      { username: 'john_doe', email: 'john@test.com', password: 'password123', role: 'student', user_id: 3, full_name: 'John Doe' },
      { username: 'jane_smith', email: 'jane@test.com', password: 'password123', role: 'student', user_id: 4, full_name: 'Jane Smith' }
    ];
    localStorage.setItem('users', JSON.stringify(sampleUsers));
  }
  
  if (!localStorage.getItem('quizzes')) {
    const sampleQuizzes = [
      {
        id: 1,
        quiz_id: 1,
        title: 'Sample Quiz',
        description: 'A test quiz for demonstration',
        duration: 10,
        time_limit: 10,
        total_questions: 2,
        questions: [
          {
            question: 'What is 2 + 2?',
            options: ['3', '4', '5', '6'],
            correct: 'B'
          },
          {
            question: 'What is the capital of France?',
            options: ['London', 'Berlin', 'Paris', 'Madrid'],
            correct: 'C'
          }
        ],
        createdBy: 'teacher1'
      }
    ];
    localStorage.setItem('quizzes', JSON.stringify(sampleQuizzes));
  }
  
  // Setup screenshot detection for students
  setupScreenshotDetection();
  
  const currentUser = localStorage.getItem('currentUser');
  if (currentUser) {
    const user = JSON.parse(currentUser);
    navigateTo(`${user.role}-dashboard`);
  }
});
