-- ============================================================
--  Smart Traffic Management System — Sample Data (Pune City)
-- ============================================================
USE smart_traffic;

-- 10 key intersections in Pune
INSERT INTO traffic_nodes (node_name, location, latitude, longitude) VALUES
('Swargate',         'Swargate Bus Stand Area',          18.5018, 73.8572),
('Shivajinagar',     'FC Road Junction',                 18.5308, 73.8474),
('Deccan Gymkhana',  'Deccan Corner',                    18.5157, 73.8401),
('Kothrud',          'Kothrud Depot',                    18.5074, 73.8077),
('Hinjewadi',        'Hinjewadi IT Park Phase 1',        18.5914, 73.7384),
('Baner',            'Baner Road Junction',              18.5593, 73.7873),
('Viman Nagar',      'Airport Road Junction',            18.5679, 73.9143),
('Hadapsar',         'Magarpatta Road',                  18.5018, 73.9256),
('Katraj',           'Katraj Chowk',                     18.4530, 73.8676),
('Wakad',            'Wakad Bridge',                     18.5986, 73.7614);

-- Roads (bidirectional = 2 rows each, weights = travel time in mins at free flow)
INSERT INTO traffic_edges (from_node, to_node, road_name, distance_km, speed_limit_kph, base_weight) VALUES
(1, 2, 'Swargate-Shivajinagar Rd',  5.2, 40, 8.0),
(2, 1, 'Shivajinagar-Swargate Rd',  5.2, 40, 8.0),
(2, 3, 'FC Road',                   2.1, 30, 4.5),
(3, 2, 'FC Road',                   2.1, 30, 4.5),
(3, 4, 'Karve Road',                4.8, 50, 6.0),
(4, 3, 'Karve Road',                4.8, 50, 6.0),
(4, 5, 'Mumbai-Pune Expressway',   18.0, 80, 14.0),
(5, 4, 'Mumbai-Pune Expressway',   18.0, 80, 14.0),
(5, 6, 'Hinjewadi-Baner Rd',        5.5, 50, 7.0),
(6, 5, 'Baner-Hinjewadi Rd',        5.5, 50, 7.0),
(6, 2, 'Baner-Shivajinagar Rd',     8.0, 50, 10.0),
(2, 6, 'Shivajinagar-Baner Rd',     8.0, 50, 10.0),
(2, 7, 'Airport Road',             12.0, 60, 12.0),
(7, 2, 'Airport Road',             12.0, 60, 12.0),
(7, 8, 'Viman Nagar-Hadapsar Rd',   6.0, 40, 9.0),
(8, 7, 'Hadapsar-Viman Nagar Rd',   6.0, 40, 9.0),
(8, 1, 'Hadapsar-Swargate Rd',      7.5, 40, 11.0),
(1, 8, 'Swargate-Hadapsar Rd',      7.5, 40, 11.0),
(1, 9, 'Swargate-Katraj Rd',        5.0, 40, 7.5),
(9, 1, 'Katraj-Swargate Rd',        5.0, 40, 7.5),
(5,10, 'Hinjewadi-Wakad Rd',        3.5, 50, 4.5),
(10, 5, 'Wakad-Hinjewadi Rd',       3.5, 50, 4.5),
(10, 6, 'Wakad-Baner Rd',           4.2, 50, 5.5),
(6, 10, 'Baner-Wakad Rd',           4.2, 50, 5.5);

-- Simulated vehicle counts (morning peak)
INSERT INTO vehicle_logs (node_id, vehicle_count, density_level) VALUES
(1, 320, 'HIGH'),
(2, 280, 'HIGH'),
(3, 190, 'MEDIUM'),
(4, 150, 'MEDIUM'),
(5, 410, 'CRITICAL'),
(6, 230, 'MEDIUM'),
(7, 175, 'MEDIUM'),
(8, 260, 'HIGH'),
(9, 110, 'LOW'),
(10, 195, 'MEDIUM');
