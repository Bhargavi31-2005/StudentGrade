// script.js
// Handles all frontend logic: fetching students from the Java backend API,
// rendering the table, and submitting the add/edit form.

const API_URL = '/api/students';

const form = document.getElementById('student-form');
const idField = document.getElementById('student-id');
const nameField = document.getElementById('name');
const emailField = document.getElementById('email');
const phoneField = document.getElementById('phone');
const courseField = document.getElementById('course');
const formTitle = document.getElementById('form-title');
const submitBtn = document.getElementById('submit-btn');
const cancelBtn = document.getElementById('cancel-btn');
const statusMessage = document.getElementById('status-message');
const studentsBody = document.getElementById('students-body');
const refreshBtn = document.getElementById('refresh-btn');

document.addEventListener('DOMContentLoaded', loadStudents);
refreshBtn.addEventListener('click', loadStudents);
cancelBtn.addEventListener('click', resetForm);
form.addEventListener('submit', handleSubmit);

// Fetch all students and render the table
async function loadStudents() {
  try {
    const res = await fetch(API_URL);
    if (!res.ok) throw new Error('Failed to load students');
    const students = await res.json();
    renderTable(students);
  } catch (err) {
    showStatus('Could not load students: ' + err.message, 'error');
  }
}

function renderTable(students) {
  studentsBody.innerHTML = '';
  if (students.length === 0) {
    studentsBody.innerHTML = '<tr><td colspan="7" style="text-align:center;color:#999;">No students yet</td></tr>';
    return;
  }

  students.forEach(s => {
    const row = document.createElement('tr');
    row.innerHTML = `
      <td>${s.id}</td>
      <td>${escapeHtml(s.name)}</td>
      <td>${escapeHtml(s.email)}</td>
      <td>${escapeHtml(s.phone)}</td>
      <td>${escapeHtml(s.course)}</td>
      <td>${escapeHtml(s.enrollmentDate)}</td>
      <td>
        <button class="action-btn edit-btn" onclick="editStudent(${s.id}, '${jsAttr(s.name)}', '${jsAttr(s.email)}', '${jsAttr(s.phone)}', '${jsAttr(s.course)}')">Edit</button>
        <button class="action-btn delete-btn" onclick="deleteStudent(${s.id})">Delete</button>
      </td>
    `;
    studentsBody.appendChild(row);
  });
}

// Handle Add or Update form submission
async function handleSubmit(e) {
  e.preventDefault();

  const student = {
    name: nameField.value.trim(),
    email: emailField.value.trim(),
    phone: phoneField.value.trim(),
    course: courseField.value.trim()
  };

  const editingId = idField.value;

  try {
    let res;
    if (editingId) {
      res = await fetch(`${API_URL}/${editingId}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(student)
      });
    } else {
      res = await fetch(API_URL, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(student)
      });
    }

    if (!res.ok) {
      const errBody = await res.json();
      throw new Error(errBody.error || 'Request failed');
    }

    showStatus(editingId ? 'Student updated successfully!' : 'Student added successfully!', 'success');
    resetForm();
    loadStudents();
  } catch (err) {
    showStatus('Error: ' + err.message, 'error');
  }
}

// Populate form for editing
function editStudent(id, name, email, phone, course) {
  idField.value = id;
  nameField.value = name;
  emailField.value = email;
  phoneField.value = phone;
  courseField.value = course;

  formTitle.textContent = 'Edit Student';
  submitBtn.textContent = 'Update Student';
  cancelBtn.style.display = 'inline-block';
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

async function deleteStudent(id) {
  if (!confirm('Are you sure you want to delete this student?')) return;

  try {
    const res = await fetch(`${API_URL}/${id}`, { method: 'DELETE' });
    if (!res.ok) throw new Error('Delete failed');
    showStatus('Student deleted.', 'success');
    loadStudents();
  } catch (err) {
    showStatus('Error: ' + err.message, 'error');
  }
}

function resetForm() {
  form.reset();
  idField.value = '';
  formTitle.textContent = 'Add New Student';
  submitBtn.textContent = 'Add Student';
  cancelBtn.style.display = 'none';
}

function showStatus(message, type) {
  statusMessage.textContent = message;
  statusMessage.className = type;
  setTimeout(() => {
    statusMessage.textContent = '';
    statusMessage.className = '';
  }, 3500);
}

function escapeHtml(str) {
  if (str === null || str === undefined) return '';
  const div = document.createElement('div');
  div.textContent = str;
  return div.innerHTML;
}

function jsAttr(str) {
  if (!str) return '';
  return String(str).replace(/'/g, "\\'");
}
