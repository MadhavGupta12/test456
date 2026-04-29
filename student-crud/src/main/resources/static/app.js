const API_BASE = '/students';

const form = document.getElementById('studentForm');
const idInput = document.getElementById('studentId');
const nameInput = document.getElementById('name');
const emailInput = document.getElementById('email');
const courseInput = document.getElementById('course');
const submitBtn = document.getElementById('submitBtn');
const cancelBtn = document.getElementById('cancelBtn');
const refreshBtn = document.getElementById('refreshBtn');
const tableBody = document.getElementById('studentTableBody');
const formTitle = document.getElementById('formTitle');
const totalStudentsEl = document.getElementById('totalStudents');
const activeRecordsEl = document.getElementById('activeRecords');
const loadingOverlay = document.getElementById('loadingOverlay');
const toastContainer = document.getElementById('toastContainer');

const studentsById = new Map();

document.addEventListener('DOMContentLoaded', () => {
    setupFormValidation();
    loadStudents();
});

form.addEventListener('submit', async (event) => {
    event.preventDefault();

    if (!validateForm()) {
        showToast('Please fix validation errors', 'warning');
        return;
    }

    const student = {
        name: nameInput.value.trim(),
        email: emailInput.value.trim(),
        course: courseInput.value.trim()
    };

    showLoading();
    try {
        if (idInput.value) {
            await updateStudent(Number(idInput.value), student);
        } else {
            await createStudent(student);
        }
        resetForm();
        await loadStudents({ silent: true });
    } catch (error) {
        showToast(error.message || 'Operation failed', 'error');
    } finally {
        hideLoading();
    }
});

cancelBtn.addEventListener('click', () => {
    resetForm();
    showToast('Edit cancelled', 'warning');
});

refreshBtn.addEventListener('click', () => {
    loadStudents();
});

tableBody.addEventListener('click', async (event) => {
    const button = event.target.closest('button[data-action]');
    if (!button) {
        return;
    }

    const id = Number(button.dataset.id);
    const student = studentsById.get(id);

    if (button.dataset.action === 'edit' && student) {
        editStudent(student);
        return;
    }

    if (button.dataset.action === 'delete') {
        await deleteStudent(id);
    }
});

function setupFormValidation() {
    nameInput.addEventListener('input', () => validateField(
        nameInput,
        'Name must be at least 2 characters',
        value => value.trim().length >= 2
    ));

    emailInput.addEventListener('input', () => validateField(
        emailInput,
        'Enter a valid email',
        value => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)
    ));

    courseInput.addEventListener('input', () => validateField(
        courseInput,
        'Course must be at least 2 characters',
        value => value.trim().length >= 2
    ));
}

function validateField(input, errorMessage, validator) {
    const errorEl = document.getElementById(`${input.id}Error`);
    const isValid = validator(input.value);

    errorEl.textContent = isValid ? '' : errorMessage;
    input.style.borderColor = isValid ? 'var(--border-color)' : 'var(--danger-color)';

    return isValid;
}

function validateForm() {
    const isNameValid = validateField(
        nameInput,
        'Name must be at least 2 characters',
        value => value.trim().length >= 2
    );
    const isEmailValid = validateField(
        emailInput,
        'Enter a valid email',
        value => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)
    );
    const isCourseValid = validateField(
        courseInput,
        'Course must be at least 2 characters',
        value => value.trim().length >= 2
    );

    return isNameValid && isEmailValid && isCourseValid;
}

async function loadStudents(options = {}) {
    showLoading();
    try {
        const students = await requestJson(API_BASE);
        renderTable(students);
        updateStats(students.length);

        if (!options.silent && students.length === 0) {
            showToast('No students found', 'warning');
        }
    } catch (error) {
        showToast(error.message || 'Failed to load students', 'error');
        renderTable([]);
        updateStats(0);
    } finally {
        hideLoading();
    }
}

async function createStudent(student) {
    const created = await requestJson(API_BASE, {
        method: 'POST',
        body: JSON.stringify(student)
    });

    showToast(`Student "${created.name}" created successfully`);
}

async function updateStudent(id, student) {
    const updated = await requestJson(`${API_BASE}/${id}`, {
        method: 'PUT',
        body: JSON.stringify(student)
    });

    showToast(`Student "${updated.name}" updated successfully`);
}

async function deleteStudent(id) {
    if (!confirm('Are you sure you want to delete this student?')) {
        return;
    }

    showLoading();
    try {
        await requestJson(`${API_BASE}/${id}`, { method: 'DELETE' });
        showToast('Student deleted successfully');
        await loadStudents({ silent: true });
    } catch (error) {
        showToast(error.message || 'Failed to delete student', 'error');
    } finally {
        hideLoading();
    }
}

async function requestJson(url, options = {}) {
    const headers = {
        Accept: 'application/json',
        ...options.headers
    };

    if (options.body) {
        headers['Content-Type'] = 'application/json';
    }

    const response = await fetch(url, {
        ...options,
        headers
    });

    if (response.status === 204) {
        return null;
    }

    const text = await response.text();
    const data = text ? JSON.parse(text) : null;

    if (!response.ok) {
        throw new Error(data?.message || 'Request failed');
    }

    return data;
}

function editStudent(student) {
    clearValidationState();

    idInput.value = student.id;
    nameInput.value = student.name;
    emailInput.value = student.email;
    courseInput.value = student.course;

    submitBtn.innerHTML = '<i class="fas fa-save"></i> Update Student';
    cancelBtn.style.display = 'inline-flex';
    formTitle.innerHTML = '<i class="fas fa-edit"></i> Edit Student';
    nameInput.focus();
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function resetForm() {
    form.reset();
    idInput.value = '';
    submitBtn.innerHTML = '<i class="fas fa-save"></i> Create Student';
    cancelBtn.style.display = 'none';
    formTitle.innerHTML = '<i class="fas fa-plus-circle"></i> Add New Student';
    clearValidationState();
}

function clearValidationState() {
    [nameInput, emailInput, courseInput].forEach(input => {
        input.style.borderColor = 'var(--border-color)';
        const errorEl = document.getElementById(`${input.id}Error`);
        if (errorEl) {
            errorEl.textContent = '';
        }
    });
}

function renderTable(students) {
    studentsById.clear();
    tableBody.replaceChildren();

    if (!students || students.length === 0) {
        renderEmptyRow();
        return;
    }

    const fragment = document.createDocumentFragment();

    students.forEach(student => {
        studentsById.set(student.id, student);
        fragment.appendChild(createStudentRow(student));
    });

    tableBody.appendChild(fragment);
}

function renderEmptyRow() {
    const row = document.createElement('tr');
    row.className = 'empty-row';

    const cell = document.createElement('td');
    cell.colSpan = 5;

    const emptyState = document.createElement('div');
    emptyState.className = 'empty-state';
    emptyState.innerHTML = '<i class="fas fa-inbox"></i>';

    const message = document.createElement('p');
    message.textContent = 'No students found. Add your first student above!';

    emptyState.appendChild(message);
    cell.appendChild(emptyState);
    row.appendChild(cell);
    tableBody.appendChild(row);
}

function createStudentRow(student) {
    const row = document.createElement('tr');

    const idCell = document.createElement('td');
    const idText = document.createElement('strong');
    idText.textContent = `#${student.id}`;
    idCell.appendChild(idText);

    const nameCell = document.createElement('td');
    const userInfo = document.createElement('div');
    userInfo.className = 'user-info';
    userInfo.innerHTML = '<i class="fas fa-user-circle"></i>';
    userInfo.appendChild(document.createTextNode(student.name));
    nameCell.appendChild(userInfo);

    const emailCell = document.createElement('td');
    emailCell.textContent = student.email;

    const courseCell = document.createElement('td');
    const courseBadge = document.createElement('span');
    courseBadge.className = 'course-badge';
    courseBadge.textContent = student.course;
    courseCell.appendChild(courseBadge);

    const actionsCell = document.createElement('td');
    actionsCell.appendChild(createActionButton('edit', student.id, 'btn-edit', 'fa-edit', 'Edit'));
    actionsCell.appendChild(createActionButton('delete', student.id, 'btn-delete', 'fa-trash', 'Delete'));

    row.append(idCell, nameCell, emailCell, courseCell, actionsCell);
    return row;
}

function createActionButton(action, id, className, iconClass, title) {
    const button = document.createElement('button');
    button.type = 'button';
    button.className = `btn btn-icon ${className}`;
    button.dataset.action = action;
    button.dataset.id = id;
    button.title = title;
    button.setAttribute('aria-label', title);
    button.innerHTML = `<i class="fas ${iconClass}"></i>`;
    return button;
}

function updateStats(count) {
    totalStudentsEl.textContent = count;
    activeRecordsEl.textContent = count;
}

function showLoading() {
    loadingOverlay.style.display = 'flex';
}

function hideLoading() {
    loadingOverlay.style.display = 'none';
}

function showToast(message, type = 'success') {
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;

    const icons = {
        success: 'fa-check-circle',
        error: 'fa-exclamation-circle',
        warning: 'fa-exclamation-triangle'
    };

    const icon = document.createElement('i');
    icon.className = `fas ${icons[type] || icons.success}`;

    const text = document.createElement('span');
    text.textContent = message;

    toast.append(icon, text);
    toastContainer.appendChild(toast);

    setTimeout(() => {
        toast.style.animation = 'slideOut 0.3s ease forwards';
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}
