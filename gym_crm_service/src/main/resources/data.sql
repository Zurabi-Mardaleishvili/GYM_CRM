-- Clean tables (order matters due to FKs)
DELETE FROM training;
DELETE FROM trainer;
DELETE FROM trainee;
DELETE FROM users;
DELETE FROM training_type;

-- Training types
INSERT INTO training_type (training_type_name) VALUES ('Cardio');
INSERT INTO training_type (training_type_name) VALUES ('Strength');

-- Users
INSERT INTO users (first_name, last_name, username, password, is_active, role) VALUES ('John', 'Doe', 'trainer1', 'password', TRUE, 'USER');
INSERT INTO users (first_name, last_name, username, password, is_active, role) VALUES ('Alice', 'Wong', 'trainee1', 'password', TRUE, 'USER');

-- Trainer linked to USER and specialization
INSERT INTO trainer (specialization_id, user_id)
VALUES ((SELECT id FROM training_type WHERE training_type_name = 'Cardio'),
        (SELECT id FROM users WHERE username = 'trainer1'));

-- Trainee linked to USER
INSERT INTO trainee (user_id, date_of_birth, address)
VALUES ((SELECT id FROM users WHERE username = 'trainee1'), DATE '1995-01-01', '123 Main St');
