// ========== Global State ==========
let map;
let markers = [];
let allDormData = [];
let allComplaints = [];
let selectedDorm = null;

// ========== AASTU Campus Configuration ==========
const AASTU_LAT = 8.8872;
const AASTU_LON = 38.8096;
const AASTU_ZOOM = 16;

// Zone display name mapping
const ZONE_LABELS = {
    'engineering': 'Engineering Campus',
    'natural_sciences': 'Natural Sciences Campus',
    'social_sciences': 'Social Sciences Campus',
    'residential': 'Residential Area',
    'admin': 'Administration',
    'research_coe': 'Research Centers',
    'library': 'Library'
};

const ZONE_COLORS = {
    'engineering': '#4CAF50',
    'natural_sciences': '#FF9800',
    'social_sciences': '#9C27B0',
    'residential': '#795548',
    'admin': '#2196F3',
    'research_coe': '#E91E63',
    'library': '#00BCD4'
};

// ========== Initialization ==========
document.addEventListener('DOMContentLoaded', () => {
    initMap();
    loadDormData();
    loadComplaints();
    startPeriodicSync();
});

// ========== Map Functions ==========
function initMap() {
    map = L.map('map').setView([AASTU_LAT, AASTU_LON], AASTU_ZOOM);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '&copy; OpenStreetMap contributors'
    }).addTo(map);

    // Add AASTU campus label
    L.marker([AASTU_LAT, AASTU_LON], {
        icon: L.divIcon({
            className: 'campus-label',
            html: '<div style="background:#1a237e;color:white;padding:4px 8px;border-radius:4px;font-size:12px;font-weight:bold;white-space:nowrap;">AASTU Main Campus</div>',
            iconSize: [150, 24],
            iconAnchor: [75, 12]
        })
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
        const zoneColor = ZONE_COLORS[dorm.campusZone] || '#757575';

        const marker = L.circleMarker([dorm.latitude, dorm.longitude], {
            radius: 10,
            fillColor: zoneColor,
            color: '#fff',
            weight: 2,
            opacity: 1,
            fillOpacity: 0.8
        }).addTo(map);

        const zoneLabel = ZONE_LABELS[dorm.campusZone] || dorm.campusZone || 'Unknown';

        marker.bindPopup(`
            <strong>${dorm.buildingName}</strong><br>
            Code: ${dorm.buildingCode}<br>
            Zone: ${zoneLabel}<br>
            Available: ${dorm.availableRooms}/${dorm.totalRooms}
        `);

        marker.on('click', () => showDormInfo(dorm));
        markers.push(marker);
    });

    // Fit map to show all markers if there are any
    if (markers.length > 0) {
        const group = L.featureGroup(markers);
        map.fitBounds(group.getBounds().pad(0.1));
    }
}

function filterMarkers() {
    const query = document.getElementById('mapSearch').value.toLowerCase();
    const campus = document.getElementById('campusFilter').value;

    let filtered = allDormData;

    if (query) {
        filtered = filtered.filter(d =>
            d.buildingName.toLowerCase().includes(query) ||
            d.buildingCode.toLowerCase().includes(query) ||
            (d.campusZone && ZONE_LABELS[d.campusZone]?.toLowerCase().includes(query))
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

    const zoneLabel = ZONE_LABELS[dorm.campusZone] || dorm.campusZone || 'Unknown';
    document.getElementById('campusZone').textContent = zoneLabel;

    const occupancyRate = dorm.totalRooms > 0
        ? ((1 - dorm.availableRooms / dorm.totalRooms) * 100).toFixed(1)
        : 0;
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
                    color: '#1a237e',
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
    select.innerHTML = '<option value="">Select building/dormitory...</option>';
    dorms.forEach(d => {
        const zoneLabel = ZONE_LABELS[d.campusZone] || '';
        select.innerHTML +=
            `<option value="${d.buildingCode}">${d.buildingName} (${zoneLabel})</option>`;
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
        dormitoryCode: document.getElementById('dormSelect').value,
        dormName: document.getElementById('dormSelect')
            .selectedOptions[0].textContent.split(' (')[0],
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
            <td>${c.dormName || c.dormitoryCode || 'N/A'}</td>
            <td>${c.roomNumber || 'N/A'}</td>
            <td>${c.category || 'N/A'}</td>
            <td><span class="status-badge status-${(c.status || '').toLowerCase()}">
                ${c.status || 'SUBMITTED'}</span></td>
            <td>${c.submittedAt ?
                new Date(c.submittedAt).toLocaleString() : 'N/A'}</td>
            <td>
                <button onclick="viewComplaint('${c.id}')"
                        class="btn-small">👁 View</button>
                <button onclick="cancelComplaint('${c.id}')"
                        class="btn-small danger">✖ Cancel</button>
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
            (c.dormitoryCode || '').toLowerCase().includes(query) ||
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

        const severity = complaint.severity || 'low';
        const assignedTo = complaint.assignedTo || 'Unassigned';

        alert(`
            Complaint #${complaint.id}
            Building: ${complaint.dormName || complaint.dormitoryCode || 'N/A'}
            Room: ${complaint.roomNumber}
            Category: ${complaint.category}
            Severity: ${severity}
            Status: ${complaint.status}
            Assigned To: ${assignedTo}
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
        'ID,Building Code,Building Name,Room,Category,Severity,Status,Description,Assigned To,Submitted',
        ...allComplaints.map(c =>
            `"${c.id}","${c.dormitoryCode || ''}","${c.dormName || ''}",` +
            `"${c.roomNumber}","${c.category}","${c.severity || 'low'}",` +
            `"${c.status}","${c.description}","${c.assignedTo || ''}","${c.submittedAt}"`
        )
    ].join('\n');

    const blob = new Blob([csv], { type: 'text/csv' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `aastu_compass_report_${new Date().toISOString().split('T')[0]}.csv`;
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
