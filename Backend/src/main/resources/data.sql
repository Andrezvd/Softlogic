-- ============================================
-- Script de datos de prueba (Seeders)
-- H2 Database - Se ejecuta automáticamente al iniciar
-- ============================================

-- NOTA: Los datos iniciales se cargan mediante DataInitializer.java
-- (clase Java @Component que inserta datos vía JPA).
-- Este archivo SQL es de referencia para otros entornos (MySQL, PostgreSQL, etc.)

-- ============================================
-- USUARIOS
-- ============================================
-- Admin por defecto (password: admin123)
-- INSERT INTO usuarios (nombre, documento, email, password_hash, rol, created_at)
-- VALUES ('Admin Clinica', 'ADMIN001', 'admin@clinica.com',
--         '$2a$10$...hash...', 'ADMIN', NOW());

-- ============================================
-- ESPECIALIDADES
-- ============================================
INSERT INTO especialidades (nombre, descripcion) VALUES ('Cardiología', 'Atención médica especializada en el corazón y sistema circulatorio');
INSERT INTO especialidades (nombre, descripcion) VALUES ('Pediatría', 'Atención médica para niños y adolescentes');
INSERT INTO especialidades (nombre, descripcion) VALUES ('Dermatología', 'Diagnóstico y tratamiento de enfermedades de la piel');

-- ============================================
-- MÉDICOS
-- ============================================
INSERT INTO medicos (nombre, especialidad_id, horario_inicio, horario_fin, activo)
VALUES ('Dr. García', (SELECT id FROM especialidades WHERE nombre = 'Cardiología'), '08:00:00', '16:00:00', TRUE);

INSERT INTO medicos (nombre, especialidad_id, horario_inicio, horario_fin, activo)
VALUES ('Dra. López', (SELECT id FROM especialidades WHERE nombre = 'Pediatría'), '09:00:00', '17:00:00', TRUE);

INSERT INTO medicos (nombre, especialidad_id, horario_inicio, horario_fin, activo)
VALUES ('Dr. Martínez', (SELECT id FROM especialidades WHERE nombre = 'Dermatología'), '10:00:00', '18:00:00', TRUE);
