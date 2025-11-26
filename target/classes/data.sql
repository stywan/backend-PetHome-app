-- Datos iniciales para testing

-- Insertar usuarios de prueba (password: 123456 encriptado con BCrypt)
-- BCrypt de "123456": $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
INSERT INTO users (id, email, password, name, role, active, created_at, updated_at) VALUES
('550e8400-e29b-41d4-a716-446655440001', 'carla.rojas@gmail.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Carla Rojas', 'USER', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('550e8400-e29b-41d4-a716-446655440002', 'test@test.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Test User', 'USER', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insertar mascotas de ejemplo para Carla Rojas
INSERT INTO pets (id, name, species, breed, age, weight, gender, color, image_url, user_id, created_at, updated_at) VALUES
('650e8400-e29b-41d4-a716-446655440001', 'Max', 'Dog', 'Labrador Retriever', 5, 30.5, 'Male', 'Golden', null, '550e8400-e29b-41d4-a716-446655440001', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('650e8400-e29b-41d4-a716-446655440002', 'Luna', 'Cat', 'Persian', 3, 4.2, 'Female', 'White', null, '550e8400-e29b-41d4-a716-446655440001', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('650e8400-e29b-41d4-a716-446655440003', 'Rocky', 'Dog', 'German Shepherd', 7, 35.0, 'Male', 'Black and Tan', null, '550e8400-e29b-41d4-a716-446655440001', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insertar mascotas de ejemplo para Test User
INSERT INTO pets (id, name, species, breed, age, weight, gender, color, image_url, user_id, created_at, updated_at) VALUES
('650e8400-e29b-41d4-a716-446655440004', 'Bella', 'Dog', 'Beagle', 2, 12.0, 'Female', 'Tricolor', null, '550e8400-e29b-41d4-a716-446655440002', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('650e8400-e29b-41d4-a716-446655440005', 'Milo', 'Cat', 'Siamese', 4, 5.5, 'Male', 'Cream', null, '550e8400-e29b-41d4-a716-446655440002', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
