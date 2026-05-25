-- COMPASS Database Schema

-- Dormitory table with inventory
CREATE TABLE IF NOT EXISTS dormitories (
                                           building_code TEXT PRIMARY KEY,
                                           building_name TEXT NOT NULL,
                                           latitude REAL NOT NULL,
                                           longitude REAL NOT NULL,
                                           total_rooms INTEGER DEFAULT 0,
                                           available_rooms INTEGER DEFAULT 0,
                                           facilities TEXT,
                                           campus_zone TEXT CHECK(campus_zone IN ('north', 'south', 'east', 'west')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

-- Room-level inventory
CREATE TABLE IF NOT EXISTS room_inventory (
                                              room_id TEXT PRIMARY KEY,
                                              building_code TEXT NOT NULL,
                                              room_number TEXT NOT NULL,
                                              floor INTEGER,
                                              room_type TEXT CHECK(room_type IN ('single', 'double', 'triple', 'suite')),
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

-- Insert sample data
INSERT OR IGNORE INTO dormitories VALUES
    ('AND', 'Anderson Hall', 40.7128, -74.0060, 200, 45,
     'WiFi,Laundry,Gym', 'north', datetime('now'), datetime('now')),
    ('BAK', 'Baker House', 40.7135, -74.0050, 150, 30,
     'WiFi,Laundry,Study Room', 'north', datetime('now'), datetime('now')),
    ('COL', 'Collins Residence', 40.7115, -74.0070, 180, 12,
     'WiFi,Laundry,Gym,Cafeteria', 'south', datetime('now'), datetime('now')),
    ('DAV', 'Davidson Dormitory', 40.7140, -74.0040, 220, 78,
     'WiFi,Laundry', 'east', datetime('now'), datetime('now')),
    ('EDW', 'Edwards Hall', 40.7120, -74.0080, 160, 25,
     'WiFi,Laundry,Gym,Pool', 'west', datetime('now'), datetime('now')),
    ('FRA', 'Franklin House', 40.7130, -74.0035, 190, 55,
     'WiFi,Laundry,Study Room,Cafeteria', 'south', datetime('now'), datetime('now'));

-- Insert sample location metadata
INSERT OR IGNORE INTO location_metadata VALUES
    ('AND', '{"type":"Point","coordinates":[-74.0060,40.7128]}', 120, 85, 16, '#4CAF50'),
    ('BAK', '{"type":"Point","coordinates":[-74.0050,40.7135]}', 130, 80, 16, '#FF9800'),
    ('COL', '{"type":"Point","coordinates":[-74.0070,40.7115]}', 115, 95, 16, '#f44336'),
    ('DAV', '{"type":"Point","coordinates":[-74.0040,40.7140]}', 140, 75, 16, '#4CAF50'),
    ('EDW', '{"type":"Point","coordinates":[-74.0080,40.7120]}', 110, 88, 16, '#FF9800'),
    ('FRA', '{"type":"Point","coordinates":[-74.0035,40.7130]}', 145, 82, 16, '#2196F3');