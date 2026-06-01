-- COMPASS Database Schema — AASTU Edition
-- Addis Ababa Science and Technology University
-- Coordinates: 8.8872°N, 38.8096°E, Kilinto, Akaki-Kality, Addis Ababa

-- Dormitory table with inventory
CREATE TABLE IF NOT EXISTS dormitories (
    building_code TEXT PRIMARY KEY,
    building_name TEXT NOT NULL,
    latitude REAL NOT NULL,
    longitude REAL NOT NULL,
    total_rooms INTEGER DEFAULT 0,
    available_rooms INTEGER DEFAULT 0,
    facilities TEXT,
    campus_zone TEXT CHECK(campus_zone IN (
        'engineering', 'natural_sciences', 'social_sciences',
        'residential', 'admin', 'research_coe', 'library'
    )),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Room-level inventory
CREATE TABLE IF NOT EXISTS room_inventory (
    room_id TEXT PRIMARY KEY,
    building_code TEXT NOT NULL,
    room_number TEXT NOT NULL,
    floor INTEGER,
    room_type TEXT CHECK(room_type IN ('single', 'double', 'triple', 'suite', 'lab', 'office', 'lecture_hall')),
    occupancy_status TEXT DEFAULT 'VACANT'
        CHECK(occupancy_status IN ('OCCUPIED', 'VACANT', 'MAINTENANCE')),
    last_inspected DATE,
    FOREIGN KEY (building_code) REFERENCES dormitories(building_code)
        ON DELETE CASCADE
);

-- Location metadata for map visualization
CREATE TABLE IF NOT EXISTS location_metadata (
    building_code TEXT PRIMARY KEY,
    geo_json TEXT,
    map_tile_x INTEGER,
    map_tile_y INTEGER,
    zoom_level INTEGER DEFAULT 16,
    pin_color TEXT DEFAULT '#2196F3',
    FOREIGN KEY (building_code) REFERENCES dormitories(building_code)
        ON DELETE CASCADE
);

-- Complaints table
CREATE TABLE IF NOT EXISTS complaints (
    id TEXT PRIMARY KEY,
    dormitory_code TEXT NOT NULL,
    room_number TEXT NOT NULL,
    category TEXT NOT NULL,
    description TEXT NOT NULL,
    severity TEXT DEFAULT 'low' CHECK(severity IN ('low', 'medium', 'high')),
    status TEXT DEFAULT 'SUBMITTED'
        CHECK(status IN ('SUBMITTED', 'IN_PROGRESS', 'RESOLVED', 'REJECTED')),
    photo_path TEXT,
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP,
    assigned_to TEXT,
    FOREIGN KEY (dormitory_code) REFERENCES dormitories(building_code)
);

-- Create indexes for search optimization
CREATE INDEX IF NOT EXISTS idx_dorm_name ON dormitories(building_name);
CREATE INDEX IF NOT EXISTS idx_dorm_zone ON dormitories(campus_zone);
CREATE INDEX IF NOT EXISTS idx_complaint_status ON complaints(status);
CREATE INDEX IF NOT EXISTS idx_complaint_dorm ON complaints(dormitory_code);
CREATE INDEX IF NOT EXISTS idx_room_building ON room_inventory(building_code);
CREATE INDEX IF NOT EXISTS idx_room_status ON room_inventory(occupancy_status);

-- ============================================================
-- AASTU Campus Buildings & Facilities
-- ============================================================

-- College of Engineering Buildings
INSERT OR IGNORE INTO dormitories VALUES
    ('ARCH', 'Architecture Building', 8.8890, 38.8105, 30, 8,
     'WiFi,Studios,Computer Lab,Workshop', 'engineering', datetime('now'), datetime('now')),
    ('CHME', 'Chemical Engineering Building', 8.8895, 38.8110, 25, 5,
     'WiFi,Laboratories,Workshop', 'engineering', datetime('now'), datetime('now')),
    ('CVL', 'Civil Engineering Building', 8.8885, 38.8115, 35, 10,
     'WiFi,Laboratories,Computer Lab,Surveying Equipment', 'engineering', datetime('now'), datetime('now')),
    ('ECE', 'Electrical & Computer Engineering Building', 8.8892, 38.8098, 40, 12,
     'WiFi,Laboratories,Computer Lab,Electronics Workshop', 'engineering', datetime('now'), datetime('now')),
    ('EMCE', 'Electromechanical Engineering Building', 8.8880, 38.8100, 30, 7,
     'WiFi,Laboratories,Workshop', 'engineering', datetime('now'), datetime('now')),
    ('ENE', 'Environmental Engineering Building', 8.8878, 38.8112, 20, 6,
     'WiFi,Laboratories,Field Equipment', 'engineering', datetime('now'), datetime('now')),
    ('MCE', 'Mechanical Engineering Building', 8.8888, 38.8108, 35, 9,
     'WiFi,Laboratories,Workshop,CAD Lab', 'engineering', datetime('now'), datetime('now')),
    ('MNE', 'Mining Engineering Building', 8.8875, 38.8102, 20, 4,
     'WiFi,Laboratories,Mineral Sample Room', 'engineering', datetime('now'), datetime('now')),
    ('SWE', 'Software Engineering Building', 8.8898, 38.8095, 45, 15,
     'WiFi,Computer Labs,Server Room,Study Room', 'engineering', datetime('now'), datetime('now'));

-- College of Natural and Applied Sciences Buildings
INSERT OR IGNORE INTO dormitories VALUES
    ('BIOT', 'Biotechnology Building', 8.8865, 38.8085, 25, 7,
     'WiFi,Laboratories,Bioreactor Lab,Block 76 Microbial Lab', 'natural_sciences', datetime('now'), datetime('now')),
    ('GEO', 'Geology Building', 8.8860, 38.8090, 20, 5,
     'WiFi,Laboratories,Sample Archive', 'natural_sciences', datetime('now'), datetime('now')),
    ('FSC', 'Food Science & Applied Nutrition Building', 8.8858, 38.8082, 20, 4,
     'WiFi,Laboratories,Kitchen Lab,Pilot Plant', 'natural_sciences', datetime('now'), datetime('now')),
    ('ICHE', 'Industrial Chemistry Building', 8.8863, 38.8095, 25, 6,
     'WiFi,Laboratories,Analytical Equipment', 'natural_sciences', datetime('now'), datetime('now')),
    ('MPS', 'Maths-Physics-Statistics Division', 8.8855, 38.8088, 30, 10,
     'WiFi,Computer Lab,Study Room', 'natural_sciences', datetime('now'), datetime('now'));

-- College of Social Sciences and Humanities Buildings
INSERT OR IGNORE INTO dormitories VALUES
    ('BMG', 'Business & Management Division', 8.8850, 38.8075, 25, 8,
     'WiFi,Computer Lab,Study Room,Library Access', 'social_sciences', datetime('now'), datetime('now')),
    ('HUM', 'Humanities Division', 8.8845, 38.8080, 20, 6,
     'WiFi,Study Room,Language Lab', 'social_sciences', datetime('now'), datetime('now')),
    ('SOC', 'Social Sciences Division', 8.8848, 38.8070, 20, 5,
     'WiFi,Computer Lab,Study Room', 'social_sciences', datetime('now'), datetime('now'));

-- Administrative Buildings
INSERT OR IGNORE INTO dormitories VALUES
    ('ADMIN', 'Main Administration Building', 8.8872, 38.8096, 50, 15,
     'WiFi,Offices,Conference Hall,Registry', 'admin', datetime('now'), datetime('now')),
    ('REG', 'Registrar Office', 8.8870, 38.8090, 15, 3,
     'WiFi,Offices', 'admin', datetime('now'), datetime('now')),
    ('CAF', 'Main Cafeteria', 8.8875, 38.8085, 10, 2,
     'WiFi,Kitchen,Dining Hall', 'admin', datetime('now'), datetime('now'));

-- Library
INSERT OR IGNORE INTO dormitories VALUES
    ('LIB', 'Main Library', 8.8870, 38.8100, 60, 20,
     'WiFi,550+ Computers,37K+ E-Books,Study Rooms,E-Library', 'library', datetime('now'), datetime('now'));

-- Centers of Excellence
INSERT OR IGNORE INTO dormitories VALUES
    ('AIR', 'AI & Robotics Center of Excellence', 8.8895, 38.8090, 20, 5,
     'WiFi,Robotics Lab,GPU Cluster,AI Research Lab', 'research_coe', datetime('now'), datetime('now')),
    ('BTC', 'Biotechnology & Bioprocess Center', 8.8860, 38.8080, 15, 3,
     'WiFi,Bioreactor Lab,Research Lab', 'research_coe', datetime('now'), datetime('now')),
    ('CQT', 'Construction Quality & Technology Center', 8.8880, 38.8115, 15, 4,
     'WiFi,Testing Lab,Materials Lab', 'research_coe', datetime('now'), datetime('now')),
    ('HPC', 'HPC & Big Data Analytics Center', 8.8892, 38.8092, 15, 3,
     'WiFi,Server Room,Data Center,Visualization Lab', 'research_coe', datetime('now'), datetime('now')),
    ('MINX', 'Mineral Exploration/Extraction/Processing Center', 8.8878, 38.8105, 15, 4,
     'WiFi,Analytical Lab,Mineral Processing Lab', 'research_coe', datetime('now'), datetime('now')),
    ('NANO', 'Nanotechnology Center', 8.8885, 38.8098, 10, 2,
     'WiFi,Clean Room,Characterization Lab', 'research_coe', datetime('now'), datetime('now')),
    ('NUC', 'Nuclear Reactor Technology Center', 8.8868, 38.8110, 10, 2,
     'WiFi,Radiation Lab,Control Room', 'research_coe', datetime('now'), datetime('now')),
    ('SENR', 'Sustainable Energy Center', 8.8882, 38.8095, 15, 4,
     'WiFi,Solar Lab,Wind Lab,Energy Systems Lab', 'research_coe', datetime('now'), datetime('now'));

-- Residential / Dormitory Blocks
INSERT OR IGNORE INTO dormitories VALUES
    ('FB16', 'Freshman Block 16 - Male', 8.8860, 38.8120, 120, 30,
     'WiFi,Laundry,Study Room', 'residential', datetime('now'), datetime('now')),
    ('FB17', 'Freshman Block 17 - Female', 8.8855, 38.8125, 100, 20,
     'WiFi,Laundry,Study Room', 'residential', datetime('now'), datetime('now')),
    ('SB18', 'Senior Block 18 - Male', 8.8850, 38.8120, 80, 15,
     'WiFi,Laundry,Study Room,Kitchen', 'residential', datetime('now'), datetime('now')),
    ('SB19', 'Senior Block 19 - Female', 8.8845, 38.8125, 80, 12,
     'WiFi,Laundry,Study Room,Kitchen', 'residential', datetime('now'), datetime('now')),
    ('PB20', 'Postgraduate Block 20', 8.8840, 38.8130, 40, 10,
     'WiFi,Laundry,Study Room,Kitchen', 'residential', datetime('now'), datetime('now'));

-- ============================================================
-- AASTU Location Metadata
-- ============================================================

-- Engineering Buildings
INSERT OR IGNORE INTO location_metadata VALUES
    ('ARCH', '{"type":"Point","coordinates":[38.8105,8.8890]}', 145, 82, 16, '#4CAF50'),
    ('CHME', '{"type":"Point","coordinates":[38.8110,8.8895]}', 148, 80, 16, '#4CAF50'),
    ('CVL',  '{"type":"Point","coordinates":[38.8115,8.8885]}', 150, 84, 16, '#4CAF50'),
    ('ECE',  '{"type":"Point","coordinates":[38.8098,8.8892]}', 143, 81, 16, '#4CAF50'),
    ('EMCE', '{"type":"Point","coordinates":[38.8100,8.8880]}', 144, 85, 16, '#4CAF50'),
    ('ENE',  '{"type":"Point","coordinates":[38.8112,8.8878]}', 149, 86, 16, '#4CAF50'),
    ('MCE',  '{"type":"Point","coordinates":[38.8108,8.8888]}', 147, 83, 16, '#4CAF50'),
    ('MNE',  '{"type":"Point","coordinates":[38.8102,8.8875]}', 145, 87, 16, '#4CAF50'),
    ('SWE',  '{"type":"Point","coordinates":[38.8095,8.8898]}', 142, 79, 16, '#4CAF50');

-- Natural Sciences Buildings
INSERT OR IGNORE INTO location_metadata VALUES
    ('BIOT', '{"type":"Point","coordinates":[38.8085,8.8865]}', 138, 90, 16, '#FF9800'),
    ('GEO',  '{"type":"Point","coordinates":[38.8090,8.8860]}', 140, 92, 16, '#FF9800'),
    ('FSC',  '{"type":"Point","coordinates":[38.8082,8.8858]}', 136, 91, 16, '#FF9800'),
    ('ICHE', '{"type":"Point","coordinates":[38.8095,8.8863]}', 141, 89, 16, '#FF9800'),
    ('MPS',  '{"type":"Point","coordinates":[38.8088,8.8855]}', 139, 93, 16, '#FF9800');

-- Social Sciences Buildings
INSERT OR IGNORE INTO location_metadata VALUES
    ('BMG', '{"type":"Point","coordinates":[38.8075,8.8850]}', 133, 95, 16, '#9C27B0'),
    ('HUM', '{"type":"Point","coordinates":[38.8080,8.8845]}', 135, 97, 16, '#9C27B0'),
    ('SOC', '{"type":"Point","coordinates":[38.8070,8.8848]}', 131, 96, 16, '#9C27B0');

-- Admin & Library
INSERT OR IGNORE INTO location_metadata VALUES
    ('ADMIN', '{"type":"Point","coordinates":[38.8096,8.8872]}', 142, 85, 16, '#2196F3'),
    ('REG', '{"type":"Point","coordinates":[38.8090,8.8870]}', 140, 86, 16, '#2196F3'),
    ('CAF', '{"type":"Point","coordinates":[38.8085,8.8875]}', 138, 88, 16, '#2196F3'),
    ('LIB', '{"type":"Point","coordinates":[38.8100,8.8870]}', 144, 87, 16, '#00BCD4');

-- Centers of Excellence
INSERT OR IGNORE INTO location_metadata VALUES
    ('AIR', '{"type":"Point","coordinates":[38.8090,8.8895]}', 143, 80, 16, '#E91E63'),
    ('BTC', '{"type":"Point","coordinates":[38.8080,8.8860]}', 136, 90, 16, '#E91E63'),
    ('CQT', '{"type":"Point","coordinates":[38.8115,8.8880]}', 150, 84, 16, '#E91E63'),
    ('HPC', '{"type":"Point","coordinates":[38.8092,8.8892]}', 142, 81, 16, '#E91E63'),
    ('MINX', '{"type":"Point","coordinates":[38.8105,8.8878]}', 146, 86, 16, '#E91E63'),
    ('NANO', '{"type":"Point","coordinates":[38.8098,8.8885]}', 143, 84, 16, '#E91E63'),
    ('NUC', '{"type":"Point","coordinates":[38.8110,8.8868]}', 148, 88, 16, '#E91E63'),
    ('SENR', '{"type":"Point","coordinates":[38.8095,8.8882]}', 141, 85, 16, '#E91E63');

-- Residential
INSERT OR IGNORE INTO location_metadata VALUES
    ('FB16', '{"type":"Point","coordinates":[38.8120,8.8860]}', 155, 90, 16, '#795548'),
    ('FB17', '{"type":"Point","coordinates":[38.8125,8.8855]}', 157, 92, 16, '#795548'),
    ('SB18', '{"type":"Point","coordinates":[38.8120,8.8850]}', 155, 94, 16, '#795548'),
    ('SB19', '{"type":"Point","coordinates":[38.8125,8.8845]}', 157, 96, 16, '#795548'),
    ('PB20', '{"type":"Point","coordinates":[38.8130,8.8840]}', 160, 98, 16, '#795548');

-- ============================================================
-- Sample Room Inventory Data
-- ============================================================

INSERT OR IGNORE INTO room_inventory VALUES
    ('ARCH-101', 'ARCH', 'A-101', 1, 'lab', 'OCCUPIED', '2024-12-01'),
    ('ARCH-102', 'ARCH', 'A-102', 1, 'office', 'OCCUPIED', '2024-12-01'),
    ('ARCH-201', 'ARCH', 'A-201', 2, 'lecture_hall', 'OCCUPIED', '2024-11-15'),
    ('SWE-101', 'SWE', 'S-101', 1, 'lab', 'OCCUPIED', '2024-12-05'),
    ('SWE-102', 'SWE', 'S-102', 1, 'lab', 'VACANT', '2024-12-05'),
    ('SWE-201', 'SWE', 'S-201', 2, 'lecture_hall', 'OCCUPIED', '2024-11-20'),
    ('ECE-101', 'ECE', 'E-101', 1, 'lab', 'OCCUPIED', '2024-12-01'),
    ('ECE-102', 'ECE', 'E-102', 1, 'lab', 'MAINTENANCE', '2024-10-15'),
    ('LIB-101', 'LIB', 'L-101', 1, 'lab', 'OCCUPIED', '2024-12-10'),
    ('LIB-102', 'LIB', 'L-102', 1, 'lab', 'OCCUPIED', '2024-12-10'),
    ('FB16-101', 'FB16', 'F16-101', 1, 'double', 'OCCUPIED', '2024-11-01'),
    ('FB16-102', 'FB16', 'F16-102', 1, 'double', 'VACANT', '2024-11-01'),
    ('FB16-103', 'FB16', 'F16-103', 1, 'double', 'OCCUPIED', '2024-11-01'),
    ('FB17-101', 'FB17', 'F17-101', 1, 'double', 'OCCUPIED', '2024-11-01'),
    ('FB17-102', 'FB17', 'F17-102', 1, 'double', 'MAINTENANCE', '2024-10-20');

-- ============================================================
-- Sample Complaints Data
-- ============================================================

INSERT OR IGNORE INTO complaints VALUES
    ('CMP-AASTU01', 'FB16', 'F16-103', 'Plumbing',
     'Leaking faucet in bathroom sink - Block 16 3rd floor', 'medium',
     'IN_PROGRESS', NULL, '2024-12-15 09:30:00', NULL, 'Maintenance Unit'),
    ('CMP-AASTU02', 'ECE', 'E-102', 'Electrical',
     'Power outage in Electronics Lab - faulty wiring', 'high',
     'SUBMITTED', NULL, '2024-12-16 14:00:00', NULL, NULL),
    ('CMP-AASTU03', 'SWE', 'S-102', 'Internet',
     'WiFi access point not working in Software Engineering Lab 2', 'medium',
     'SUBMITTED', NULL, '2024-12-17 08:15:00', NULL, NULL),
    ('CMP-AASTU04', 'LIB', 'L-102', 'HVAC',
     'Air conditioning not cooling in E-Library section', 'low',
     'IN_PROGRESS', NULL, '2024-12-14 11:45:00', NULL, 'Facilities Mgmt'),
    ('CMP-AASTU05', 'FB17', 'F17-102', 'Pest Control',
     'Cockroach infestation in Freshman Block 17 Room 102', 'high',
     'SUBMITTED', NULL, '2024-12-18 07:00:00', NULL, NULL);
