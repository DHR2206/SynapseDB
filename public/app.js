/**
 * SynapseDB Festival Management System - Frontend JavaScript
 * Handles all CRUD operations and UI interactions
 */

// ============= CONFIGURATION =============
const API_BASE_URL = window.location.origin + '/api';

// ============= STATE MANAGEMENT =============
let festivals = [];
let editingFestivalId = null;
let pendingDeleteId = null;

// ============= DOM ELEMENTS =============
const festivalForm = document.getElementById('festivalForm');
const festivalTableBody = document.getElementById('festivalTableBody');
const loadingSpinner = document.getElementById('loadingSpinner');
const errorMessage = document.getElementById('errorMessage');
const errorText = document.getElementById('errorText');
const emptyState = document.getElementById('emptyState');
const searchInput = document.getElementById('searchInput');
const formTitle = document.getElementById('formTitle');
const submitBtn = document.getElementById('submitBtn');
const submitBtnText = document.getElementById('submitBtnText');
const cancelBtn = document.getElementById('cancelBtn');
const clearBtn = document.getElementById('clearBtn');
const refreshBtn = document.getElementById('refreshBtn');
const confirmModal = document.getElementById('confirmModal');
const confirmDeleteBtn = document.getElementById('confirmDeleteBtn');
const cancelDeleteBtn = document.getElementById('cancelDeleteBtn');
const toast = document.getElementById('toast');

// Stats elements
const totalFestivalsEl = document.getElementById('totalFestivals');
const uniqueYearsEl = document.getElementById('uniqueYears');
const latestFestivalEl = document.getElementById('latestFestival');

// ============= INITIALIZATION =============
document.addEventListener('DOMContentLoaded', () => {
    loadFestivals();
    loadStats();
    initializeEventListeners();
});

// ============= EVENT LISTENERS =============
function initializeEventListeners() {
    festivalForm.addEventListener('submit', handleFormSubmit);
    clearBtn.addEventListener('click', resetForm);
    refreshBtn.addEventListener('click', () => {
        loadFestivals();
        loadStats();
    });
    cancelBtn.addEventListener('click', resetForm);
    searchInput.addEventListener('input', handleSearch);
    cancelDeleteBtn.addEventListener('click', hideConfirmModal);
    confirmDeleteBtn.addEventListener('click', confirmDelete);
}

// ============= API FUNCTIONS =============

/**
 * Fetch all festivals from the API
 */
async function loadFestivals() {
    try {
        showLoading();
        hideError();

        const response = await fetch(`${API_BASE_URL}/festivals`);
        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || 'Failed to load festivals');
        }

        festivals = result.data;
        renderFestivals(festivals);
        hideLoading();

    } catch (error) {
        console.error('Error loading festivals:', error);
        showError(error.message);
        hideLoading();
    }
}

/**
 * Load statistics
 */
async function loadStats() {
    try {
        const response = await fetch(`${API_BASE_URL}/stats`);
        const result = await response.json();

        if (response.ok && result.success) {
            totalFestivalsEl.textContent = result.data.total_festivals;
            uniqueYearsEl.textContent = result.data.unique_years;
            latestFestivalEl.textContent = result.data.latest_festival;
        }
    } catch (error) {
        console.error('Error loading stats:', error);
    }
}

/**
 * Create a new festival
 */
async function createFestival(festivalData) {
    try {
        const response = await fetch(`${API_BASE_URL}/festivals`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(festivalData)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || 'Failed to create festival');
        }

        showToast('Festival added successfully!', 'success');
        loadFestivals();
        loadStats();
        resetForm();

    } catch (error) {
        console.error('Error creating festival:', error);
        showToast(error.message, 'error');
    }
}

/**
 * Update an existing festival
 */
async function updateFestival(festivalId, festivalData) {
    try {
        const response = await fetch(`${API_BASE_URL}/festivals/${festivalId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(festivalData)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || 'Failed to update festival');
        }

        showToast('Festival updated successfully!', 'success');
        loadFestivals();
        loadStats();
        resetForm();

    } catch (error) {
        console.error('Error updating festival:', error);
        showToast(error.message, 'error');
    }
}

/**
 * Delete a festival
 */
async function deleteFestival(festivalId) {
    try {
        const response = await fetch(`${API_BASE_URL}/festivals/${festivalId}`, {
            method: 'DELETE'
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || 'Failed to delete festival');
        }

        showToast('Festival deleted successfully!', 'success');
        loadFestivals();
        loadStats();

    } catch (error) {
        console.error('Error deleting festival:', error);
        showToast(error.message, 'error');
    }
}

// ============= UI RENDERING =============

/**
 * Render festivals in the table
 */
function renderFestivals(festivalsToRender) {
    festivalTableBody.innerHTML = '';

    if (!festivalsToRender || festivalsToRender.length === 0) {
        showEmptyState();
        return;
    }

    hideEmptyState();

    festivalsToRender.forEach(festival => {
        const row = createFestivalRow(festival);
        festivalTableBody.appendChild(row);
    });
}

/**
 * Create a table row for a festival
 */
function createFestivalRow(festival) {
    const row = document.createElement('tr');

    const duration = calculateDuration(festival.start_date, festival.end_date);
    const startDate = formatDate(festival.start_date);
    const endDate = formatDate(festival.end_date);

    row.innerHTML = `
        <td><strong>${escapeHtml(festival.festival_id)}</strong></td>
        <td>${escapeHtml(festival.theme)}</td>
        <td>${escapeHtml(festival.festival_year)}</td>
        <td>${startDate}</td>
        <td>${endDate}</td>
        <td>${duration} days</td>
        <td>
            <div class="action-buttons">
                <button class="btn btn-sm btn-primary" onclick="editFestival('${festival.festival_id}')">
                    <span class="btn-icon">✏️</span>
                    Edit
                </button>
                <button class="btn btn-sm btn-danger" onclick="showDeleteConfirm('${festival.festival_id}', '${escapeHtml(festival.theme)}')">
                    <span class="btn-icon">🗑️</span>
                    Delete
                </button>
            </div>
        </td>
    `;

    return row;
}

// ============= FORM HANDLING =============

/**
 * Handle form submission
 */
async function handleFormSubmit(event) {
    event.preventDefault();

    const formData = new FormData(festivalForm);
    const festivalData = {
        festival_id: formData.get('festival_id'),
        theme: formData.get('theme'),
        festival_year: formData.get('festival_year'),
        start_date: formData.get('start_date'),
        end_date: formData.get('end_date')
    };

    // Validate dates
    if (new Date(festivalData.start_date) > new Date(festivalData.end_date)) {
        showToast('Start date must be before or equal to end date', 'error');
        return;
    }

    if (editingFestivalId) {
        // Update existing festival
        await updateFestival(editingFestivalId, festivalData);
    } else {
        // Create new festival
        await createFestival(festivalData);
    }
}

/**
 * Edit a festival
 */
function editFestival(festivalId) {
    const festival = festivals.find(f => f.festival_id === festivalId);
    if (!festival) return;

    editingFestivalId = festivalId;

    // Populate form
    document.getElementById('festivalId').value = festival.festival_id;
    document.getElementById('festivalId').disabled = true;
    document.getElementById('theme').value = festival.theme;
    document.getElementById('festivalYear').value = festival.festival_year;
    document.getElementById('startDate').value = festival.start_date;
    document.getElementById('endDate').value = festival.end_date;

    // Update UI
    formTitle.textContent = 'Edit Festival';
    submitBtnText.textContent = 'Update Festival';
    submitBtn.classList.remove('btn-primary');
    submitBtn.classList.add('btn-warning');
    cancelBtn.style.display = 'inline-flex';

    // Scroll to form
    document.querySelector('.form-section').scrollIntoView({ behavior: 'smooth' });
}

/**
 * Reset form to initial state
 */
function resetForm() {
    festivalForm.reset();
    editingFestivalId = null;

    document.getElementById('festivalId').disabled = false;
    formTitle.textContent = 'Add New Festival';
    submitBtnText.textContent = 'Add Festival';
    submitBtn.classList.remove('btn-warning');
    submitBtn.classList.add('btn-primary');
    cancelBtn.style.display = 'none';
}

// ============= DELETE CONFIRMATION =============

/**
 * Show delete confirmation modal
 */
function showDeleteConfirm(festivalId, festivalTheme) {
    pendingDeleteId = festivalId;
    document.getElementById('confirmMessage').textContent =
        `Are you sure you want to delete "${festivalTheme}"? This action cannot be undone.`;
    confirmModal.classList.add('show');
}

/**
 * Hide delete confirmation modal
 */
function hideConfirmModal() {
    pendingDeleteId = null;
    confirmModal.classList.remove('show');
}

/**
 * Confirm and execute delete
 */
async function confirmDelete() {
    if (pendingDeleteId) {
        await deleteFestival(pendingDeleteId);
        hideConfirmModal();
    }
}

// ============= SEARCH FUNCTIONALITY =============

/**
 * Handle search input
 */
function handleSearch(event) {
    const searchTerm = event.target.value.toLowerCase();

    if (!searchTerm) {
        renderFestivals(festivals);
        return;
    }

    const filtered = festivals.filter(festival =>
        festival.festival_id.toLowerCase().includes(searchTerm) ||
        festival.theme.toLowerCase().includes(searchTerm) ||
        festival.festival_year.includes(searchTerm)
    );

    renderFestivals(filtered);
}

// ============= UI HELPERS =============

function showLoading() {
    loadingSpinner.style.display = 'flex';
    document.getElementById('festivalTable').style.display = 'none';
}

function hideLoading() {
    loadingSpinner.style.display = 'none';
    document.getElementById('festivalTable').style.display = 'table';
}

function showError(message) {
    errorText.textContent = message;
    errorMessage.style.display = 'block';
}

function hideError() {
    errorMessage.style.display = 'none';
}

function showEmptyState() {
    emptyState.style.display = 'block';
    document.getElementById('festivalTable').style.display = 'none';
}

function hideEmptyState() {
    emptyState.style.display = 'none';
    document.getElementById('festivalTable').style.display = 'table';
}

/**
 * Show toast notification
 */
function showToast(message, type = 'success') {
    const toastMessage = document.getElementById('toastMessage');
    toastMessage.textContent = message;

    toast.className = `toast ${type}`;
    toast.classList.add('show');

    setTimeout(() => {
        toast.classList.remove('show');
    }, 3000);
}

// ============= UTILITY FUNCTIONS =============

/**
 * Format date to readable string
 */
function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric'
    });
}

/**
 * Calculate duration between two dates
 */
function calculateDuration(startDate, endDate) {
    const start = new Date(startDate);
    const end = new Date(endDate);
    const diffTime = Math.abs(end - start);
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24)) + 1;
    return diffDays;
}

/**
 * Escape HTML to prevent XSS
 */
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// ============= EXPORT FUNCTIONS FOR GLOBAL ACCESS =============
window.editFestival = editFestival;
window.showDeleteConfirm = showDeleteConfirm;
