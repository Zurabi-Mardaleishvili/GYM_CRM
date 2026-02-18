DELETE FROM trainer_workload;

INSERT INTO trainer_workload (username, first_name, last_name, is_active, training_year, training_month, training_duration)
VALUES
  ('trainer1', 'John', 'Doe', TRUE, 2026, 1, 120),
  ('trainer1', 'John', 'Doe', TRUE, 2026, 2, 90),
  ('trainer2', 'Jane', 'Smith', TRUE, 2026, 2, 45);
