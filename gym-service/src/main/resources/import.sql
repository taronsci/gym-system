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
INSERT INTO trainee (id, date_of_birth, address) SELECT user_id, '1990-04-15', '123 Main St' FROM users WHERE username = 'Alice.Smith';
INSERT INTO trainee (id, date_of_birth, address) SELECT user_id, '1985-09-20', '456 Oak Ave' FROM users WHERE username = 'Bob.Johnson';
INSERT INTO trainee (id, date_of_birth, address) SELECT user_id, '1992-01-10', '789 Pine Rd' FROM users WHERE username = 'Carol.Davis';

-- trainer table
INSERT INTO trainer (id, training_type_id) SELECT u.user_id, tt.id FROM users u JOIN training_type tt ON tt.training_type_name = 'PHYSICAL_THERAPY' WHERE u.username = 'David.Miller';
INSERT INTO trainer (id, training_type_id) SELECT u.user_id, tt.id FROM users u JOIN training_type tt ON tt.training_type_name = 'STRENGTH_AND_CONDITIONING' WHERE u.username = 'Eva.Wilson';
INSERT INTO trainer (id, training_type_id) SELECT u.user_id, tt.id FROM users u JOIN training_type tt ON tt.training_type_name = 'GENERAL' WHERE u.username = 'Frank.Taylor';

-- trainer_trainee table
INSERT INTO trainer_trainee (trainer_id, trainee_id) SELECT tr.id, te.id FROM trainer tr JOIN users u ON u.user_id = tr.id JOIN trainee te ON te.id = (SELECT u.user_id FROM users u WHERE u.username = 'Alice.Smith') WHERE u.username = 'David.Miller';
INSERT INTO trainer_trainee (trainer_id, trainee_id) SELECT tr.id, te.id FROM trainer tr JOIN users u ON u.user_id = tr.id JOIN trainee te ON te.id = (SELECT u.user_id FROM users u WHERE u.username = 'Bob.Johnson') WHERE u.username = 'Eva.Wilson';
INSERT INTO trainer_trainee (trainer_id, trainee_id) SELECT tr.id, te.id FROM trainer tr JOIN users u ON u.user_id = tr.id JOIN trainee te ON te.id = (SELECT u.user_id FROM users u WHERE u.username = 'Carol.Davis') WHERE u.username = 'Frank.Taylor';

-- training table
INSERT INTO training (trainee_id, trainer_id, training_name, training_type_id, training_date, training_duration) SELECT tr_te.trainee_id, tr_te.trainer_id,'Weightlifting Basics', tt.id, '2025-11-30 10:00:00', 90 FROM trainer_trainee tr_te JOIN trainer tr ON tr.id = tr_te.trainer_id JOIN users u ON u.user_id = tr.id JOIN training_type tt ON tt.training_type_name = 'STRENGTH_AND_CONDITIONING' WHERE u.username = 'David.Miller';
INSERT INTO training (trainee_id, trainer_id, training_name, training_type_id, training_date, training_duration) SELECT tr_te.trainee_id, tr_te.trainer_id, 'Nutrition Plan', tt.id, '2025-11-30 12:00:00', 60 FROM trainer_trainee tr_te JOIN trainer tr ON tr.id = tr_te.trainer_id JOIN users u ON u.user_id = tr.id JOIN training_type tt ON tt.training_type_name = 'PHYSICAL_THERAPY' WHERE u.username = 'Eva.Wilson';
INSERT INTO training (trainee_id, trainer_id, training_name, training_type_id, training_date, training_duration) SELECT tr_te.trainee_id, tr_te.trainer_id, 'General Fitness', tt.id, '2025-11-30 14:00:00', 120 FROM trainer_trainee tr_te JOIN trainer tr ON tr.id = tr_te.trainer_id JOIN users u ON u.user_id = tr.id JOIN training_type tt ON tt.training_type_name = 'GENERAL' WHERE u.username = 'Frank.Taylor';