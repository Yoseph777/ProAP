// ========== Global State ==========
let map;
let markers = [];
let allDormData = [];
let allComplaints = [];
let selectedDorm = null;

// ========== Initialization ==========
document.addEventListener('DOMContentLoaded', () => {
    initMap();
    loadDormData();
    loadComplaints();
    startPeriodicSync();
});

// ========== Map Functions ==========
function initMap() {
    map = L.map('map').setView([40.7128, -74.0060], 15);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '© OpenStreetMap contributors'
    }).addTo(map);
}

async function loadDormData() {
    try {
        const response = await fetch('/api/dormitories');
        allDormData = await response.json();
        renderMarkers(allDormData);
        populateDormSelect(allDormData);
    } catch (error) {
        console.error('Failed to load dorm data:', error);
    }
}

function renderMarkers(dorms) {
    // Clear existing markers
    markers.forEach(m => map.removeLayer(m));
    markers = [];

    dorms.forEach(dorm => {
        const occupancyRate = 1 - (dorm.availableRooms / dorm.totalRooms);
        let color = '#4CAF50'; // Green
        if (occupancyRate > 0.8) color = '#f44336'; // Red
        else if (occupancyRate > 0.5) color = '#FF9800'; // Orange

        const marker = L.circleMarker([dorm.latitude, dorm.longitude], {
            radius: 10,
            fillColor: color,
            color: '#fff',
            weight: 2,
            opacity: 1,
            fillOpacity: 0.8
        }).addTo(map);

        marker.bindPopup(`
            <strong>${dorm.buildingName}</strong><br>
            Code: ${dorm.buildingCode}<br>
            Available: ${dorm.availableRooms}/${dorm.totalRooms}
        `);

        marker.on('click', () => showDormInfo(dorm));
        markers.push(marker);
    });
}

function filterMarkers() {
    const query = document.getElementById('mapSearch').value.toLowerCase();
    const campus = document.getElementById('campusFilter').value;

    let filtered = allDormData;

    if (query) {
        filtered = filtered.filter(d =>
            d.buildingName.toLowerCase().includes(query) ||
            d.buildingCode.toLowerCase().includes(query)
        );
    }

    if (campus !== 'all') {
        filtered = filtered.filter(d =>
            d.campusZone?.toLowerCase() === campus
        );
    }

    renderMarkers(filtered);
}

function showDormInfo(dorm) {
    selectedDorm = dorm;
    document.getElementById('dormInfo').style.display = 'block';
    document.getElementById('dormName').textContent =
        dorm.buildingName + ' [' + dorm.buildingCode + ']';
    document.getElementById('totalRooms').textContent = dorm.totalRooms;
    document.getElementById('availableRooms').textContent = dorm.availableRooms;

    const occupancyRate =
        ((1 - dorm.availableRooms / dorm.totalRooms) * 100).toFixed(1);
    document.getElementById('occupancyRate').textContent = occupancyRate + '%';
}

function navigateToDorm() {
    if (!selectedDorm) return;

    if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(async (position) => {
            const { latitude: startLat, longitude: startLon } = position.coords;
            const { latitude: endLat, longitude: endLon } = selectedDorm;

            try {
                const response = await fetch(
                    `/api/navigate?startLat=${startLat}&startLon=${startLon}` +
                    `&endLat=${endLat}&endLon=${endLon}`
                );
                const data = await response.json();

                // Draw route on map
                const routePoints = data.route.map(step =>
                    [step.lat, step.lon]
                );

                if (window.currentRoute) {
                    map.removeLayer(window.currentRoute);
                }

                window.currentRoute = L.polyline(routePoints, {
                    color: '#2196F3',
                    weight: 5,
                    dashArray: '10, 10'
                }).addTo(map);

                map.fitBounds(window.currentRoute.getBounds(), {
                    padding: [50, 50]
                });
            } catch (error) {
                console.error('Navigation error:', error);
                alert('Failed to calculate route. Please try again.');
            }
        }, () => {
            alert('Geolocation is required for navigation.');
        });
    }
}

// ========== Complaint Functions ==========
function populateDormSelect(dorms) {
    const select = document.getElementById('dormSelect');
    select.innerHTML = '<option value="">Select dormitory...</option>';
    dorms.forEach(d => {
        select.innerHTML +=
            `<option value="${d.buildingCode}">${d.buildingName}</option>`;
    });
}

function previewPhoto(event) {
    const file = event.target.files[0];
    if (file) {
        const reader = new FileReader();
        reader.onload = (e) => {
            const preview = document.getElementById('photoPreview');
            preview.src = e.target.result;
            preview.style.display = 'block';
        };
        reader.readAsDataURL(file);
    }
}

async function submitComplaint(event) {
    event.preventDefault();

    const complaint = {
        dormName: document.getElementById('dormSelect')
            .selectedOptions[0].text,
        roomNumber: document.getElementById('roomInput').value,
        category: document.getElementById('categorySelect').value,
        description: document.getElementById('descriptionInput').value,
        severity: document.querySelector('input[name="severity"]:checked').value
    };

    try {
        const response = await fetch('/api/complaints', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(complaint)
        });

        const result = await response.json();

        if (result.success) {
            // Upload photo if selected
            const photoFile = document.getElementById('photoUpload').files[0];
            if (photoFile) {
                const formData = new FormData();
                formData.append('file', photoFile);

                await fetch(`/api/complaints/${result.complaintId}/photo`, {
                    method: 'POST',
                    body: formData
                });
            }

            showFormMessage('✅ Complaint submitted! ID: ' +
                result.complaintId, 'success');
            clearForm();
            loadComplaints();
        } else {
            showFormMessage('❌ Submission failed. Try again.', 'error');
        }
    } catch (error) {
        showFormMessage('❌ Network error. Stored offline.', 'error');
        // Store in localStorage for offline sync
        storeOffline(complaint);
    }
}

function storeOffline(complaint) {
    const offline = JSON.parse(
        localStorage.getItem('offlineComplaints') || '[]'
    );
    offline.push({ ...complaint, id: 'OFF-' + Date.now() });
    localStorage.setItem('offlineComplaints', JSON.stringify(offline));
}

function clearForm() {
    document.getElementById('complaintForm').reset();
    document.getElementById('photoPreview').style.display = 'none';
    document.getElementById('formMessage').style.display = 'none';
}

function showFormMessage(msg, type) {
    const msgEl = document.getElementById('formMessage');
    msgEl.textContent = msg;
    msgEl.className = 'form-message ' + type;
    msgEl.style.display = 'block';
}

// ========== Status Functions ==========
async function loadComplaints() {
    try {
        const response = await fetch('/api/complaints');
        allComplaints = await response.json();
        renderComplaintsTable(allComplaints);
    } catch (error) {
        console.error('Failed to load complaints:', error);
    }
}

function renderComplaintsTable(complaints) {
    const tbody = document.getElementById('complaintsBody');

    if (complaints.length === 0) {
        tbody.innerHTML =
            '<tr class="empty-row"><td colspan="7">No complaints found</td></tr>';
        return;
    }

    tbody.innerHTML = complaints.map(c => `
        <tr>
            <td>${c.id || 'N/A'}</td>
            <td>${c.dormName || 'N/A'}</td>
            <td>${c.roomNumber || 'N/A'}</td>
            <td>${c.category || 'N/A'}</td>
            <td><span class="status-badge status-${(c.status || '').toLowerCase()}">
                ${c.status || 'SUBMITTED'}</span></td>
            <td>${c.submittedAt ?
                new Date(c.submittedAt).toLocaleString() : 'N/A'}</td>
            <td>
                <button onclick="viewComplaint('${c.id}')"
                        class="btn-small">👁</button>
                <button onclick="cancelComplaint('${c.id}')"
                        class="btn-small danger">✖</button>
            </td>
        </tr>
    `).join('');

    document.getElementById('resultCount').textContent =
        `Showing ${complaints.length} complaints`;
}

function filterComplaints() {
    const query = document.getElementById('statusSearch').value.toLowerCase();
    const status = document.getElementById('statusFilter').value;

    let filtered = allComplaints;

    if (query) {
        filtered = filtered.filter(c =>
            (c.id || '').toLowerCase().includes(query) ||
            (c.dormName || '').toLowerCase().includes(query) ||
            (c.roomNumber || '').toLowerCase().includes(query)
        );
    }

    if (status !== 'all') {
        filtered = filtered.filter(c => c.status === status);
    }

    renderComplaintsTable(filtered);
}

async function viewComplaint(id) {
    try {
        const response = await fetch(`/api/complaints/${id}`);
        const complaint = await response.json();

        alert(`
            Complaint #${complaint.id}
            Dormitory: ${complaint.dormName}
            Room: ${complaint.roomNumber}
            Category: ${complaint.category}
            Status: ${complaint.status}
            Description: ${complaint.description}
            ${complaint.photoPath ? 'Photo: ' + complaint.photoPath : ''}
        `);
    } catch (error) {
        console.error('Failed to fetch complaint:', error);
    }
}

async function cancelComplaint(id) {
    if (!confirm('Cancel complaint #' + id + '?')) return;

    try {
        await fetch(`/api/complaints/${id}/status`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ status: 'REJECTED' })
        });
        loadComplaints();
    } catch (error) {
        console.error('Failed to cancel complaint:', error);
    }
}

function exportReport() {
    const csv = [
        'ID,Dormitory,Room,Category,Status,Description,Submitted',
        ...allComplaints.map(c =>
            `"${c.id}","${c.dormName}","${c.roomNumber}",` +
            `"${c.category}","${c.status}","${c.description}","${c.submittedAt}"`
        )
    ].join('\n');

    const blob = new Blob([csv], { type: 'text/csv' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `compass_report_${new Date().toISOString().split('T')[0]}.csv`;
    a.click();
    URL.revokeObjectURL(url);
}

// ========== Tab Navigation ==========
function showTab(tabName) {
    document.querySelectorAll('.tab-content').forEach(t =>
        t.classList.remove('active'));
    document.querySelectorAll('.nav-links a').forEach(a =>
        a.classList.remove('active'));

    document.getElementById(tabName + 'Tab').classList.add('active');
    document.querySelector(`[href="#${tabName}"]`).classList.add('active');

    if (tabName === 'map') {
        setTimeout(() => map.invalidateSize(), 100);
    }
}

// ========== Background Sync ==========
function startPeriodicSync() {
    setInterval(() => {
        loadComplaints();
        document.getElementById('lastSync').textContent =
            'Last sync: ' + new Date().toLocaleTimeString();

        // Sync offline complaints
        const offline = JSON.parse(
            localStorage.getItem('offlineComplaints') || '[]'
        );
        if (offline.length > 0) {
            offline.forEach(async (c) => {
                try {
                    const response = await fetch('/api/complaints', {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify(c)
                    });
                    if (response.ok) {
                        offline.splice(offline.indexOf(c), 1);
                        localStorage.setItem('offlineComplaints',
                            JSON.stringify(offline));
                    }
                } catch (e) {
                    // Will retry on next sync
                }
            });
        }
    }, 30000); // Every 30 seconds
}

function reportIssue() {
    showTab('report');
    document.getElementById('dormSelect').value =
        selectedDorm?.buildingCode || '';
}