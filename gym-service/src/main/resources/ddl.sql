drop table if exists trainer_trainee;
drop table if exists training;
drop table if exists trainee;
drop table if exists trainer;
drop table if exists users;
drop table if exists training_type;
drop type if exists Specialization CASCADE;

CREATE TYPE Specialization AS ENUM ('PHYSICAL_THERAPY', 'STRENGTH_AND_CONDITIONING', 'GENERAL');

CREATE TABLE users (
    id Serial PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    username VARCHAR(50) NOT NULL,
	password VARCHAR(255),
	is_active BOOL NOT NULL
);

CREATE TABLE training_type (
    id SERIAL PRIMARY KEY,
    training_type_name Specialization NOT NULL
);

CREATE TABLE trainee(
	id INTEGER PRIMARY KEY,
	date_of_birth DATE,
	address VARCHAR(255),
	CONSTRAINT user_id FOREIGN KEY(id) REFERENCES "users"(id) ON DELETE CASCADE
);

CREATE TABLE trainer(
	id INTEGER PRIMARY KEY,
	training_type_id INTEGER REFERENCES training_type(id),
	CONSTRAINT user_id FOREIGN KEY(id) REFERENCES "users"(id) ON DELETE CASCADE
);


CREATE TABLE training(
	id SERIAL PRIMARY KEY,
	trainee_id INTEGER NOT NULL,
	trainer_id INTEGER NOT NULL,
	training_name VARCHAR(50) NOT NULL,
	training_type_id INTEGER REFERENCES training_type(id),
	training_date TIMESTAMP NOT NULL,
	training_duration SMALLINT NOT NULL,
	CONSTRAINT fk_trainer FOREIGN KEY(trainer_id) REFERENCES trainer(id),
	CONSTRAINT fk_trainee FOREIGN KEY(trainee_id) REFERENCES trainee(id) ON DELETE CASCADE
);

CREATE TABLE trainer_trainee (
    trainer_id INT NOT NULL,
    trainee_id INT NOT NULL,
    PRIMARY KEY (trainer_id, trainee_id),
    CONSTRAINT fk_trainer FOREIGN KEY (trainer_id) REFERENCES trainer(id),
    CONSTRAINT fk_trainee FOREIGN KEY (trainee_id) REFERENCES trainee(id)
);