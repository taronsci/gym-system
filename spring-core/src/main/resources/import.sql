-- Training types
INSERT INTO training_type (training_type_name) VALUES ('PHYSICAL_THERAPY');
INSERT INTO training_type (training_type_name) VALUES ('STRENGTH_AND_CONDITIONING');
INSERT INTO training_type (training_type_name) VALUES ('GENERAL');

-- Trainers
INSERT INTO users (first_name, last_name, username, password, is_active) VALUES ('David', 'Miller', 'David.Miller', 'pass123', TRUE);
INSERT INTO users (first_name, last_name, username, password, is_active) VALUES ('Eva',   'Wilson', 'Eva.Wilson',   'pass123', TRUE);
INSERT INTO users (first_name, last_name, username, password, is_active) VALUES ('Frank', 'Taylor', 'Frank.Taylor', 'pass123', TRUE);

-- Trainees
INSERT INTO users (first_name, last_name, username, password, is_active) VALUES ('Alice', 'Smith',  'Alice.Smith',  'pass123', TRUE);
INSERT INTO users (first_name, last_name, username, password, is_active) VALUES ('Bob',   'Johnson','Bob.Johnson',  'pass123', TRUE);
INSERT INTO users (first_name, last_name, username, password, is_active) VALUES ('Carol', 'Davis',  'Carol.Davis',  'pass123', TRUE);

-- trainee table
INSERT INTO trainee (id, date_of_birth, address) VALUES (4, '1990-04-15', '123 Main St');
INSERT INTO trainee (id, date_of_birth, address) VALUES (5, '1985-09-20', '456 Oak Ave');
INSERT INTO trainee (id, date_of_birth, address) VALUES (6, '1992-01-10', '789 Pine Rd');

-- trainer table
INSERT INTO trainer (id, training_type_id) VALUES (1, 1);
INSERT INTO trainer (id, training_type_id) VALUES (2, 2);
INSERT INTO trainer (id, training_type_id) VALUES (3, 3);

-- training table
INSERT INTO training (trainee_id, trainer_id, training_name, training_type_id, training_date, training_duration) VALUES (4, 1, 'Weightlifting Basics', 2, '2025-11-30 10:00:00',  90);
INSERT INTO training (trainee_id, trainer_id, training_name, training_type_id, training_date, training_duration) VALUES (5, 2, 'Nutrition Plan',       1, '2025-11-30 12:00:00',  60);
INSERT INTO training (trainee_id, trainer_id, training_name, training_type_id, training_date, training_duration) VALUES (6, 3, 'General Fitness',      3, '2025-11-30 14:00:00', 120);

-- trainer_trainee table
INSERT INTO trainer_trainee (trainer_id, trainee_id) VALUES (1, 4);
INSERT INTO trainer_trainee (trainer_id, trainee_id) VALUES (2, 5);
INSERT INTO trainer_trainee (trainer_id, trainee_id) VALUES (3, 6);