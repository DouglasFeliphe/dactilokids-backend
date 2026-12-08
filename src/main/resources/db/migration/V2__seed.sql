INSERT INTO users (id, name, email, password, role) VALUES
  (1, 'Professora Carla Mendes', 'prof@dactilokids.com', 'admin123', 'professor');

INSERT INTO classes (id, name, grade, period, school) VALUES
  (1, '1º Ano A', '1º Ano', 'Manhã', 'Escola Municipal Estrela do Saber'),
  (2, '2º Ano B', '2º Ano', 'Tarde', 'Escola Municipal Estrela do Saber'),
  (3, '3º Ano A', '3º Ano', 'Manhã', 'Escola Municipal Estrela do Saber');

INSERT INTO students (id, name, class_id, avatar_color) VALUES
  (1, 'Ana Beatriz', 1, '#f43f5e'),
  (2, 'Breno Rocha', 1, '#3b82f6'),
  (3, 'Clara Lopes', 1, '#10b981'),
  (4, 'Davi Souza', 2, '#f59e0b'),
  (5, 'Emilly Costa', 2, '#8b5cf6'),
  (6, 'Felipe Nunes', 2, '#14b8a6'),
  (7, 'Gabriela Ramos', 3, '#ec4899'),
  (8, 'Heitor Alves', 3, '#6366f1'),
  (9, 'Isadora Lima', 3, '#f97316');

INSERT INTO assessments (id, student_id, student_name, class_id, date, mode, ppm, accuracy, grade, hits, attempts) VALUES
  (1, 1, 'Ana Beatriz', 1, '2026-09-14T10:20:00.000Z', 'Avaliação', 22, 96, '9.0', 48, 50),
  (2, 1, 'Ana Beatriz', 1, '2026-09-10T09:05:00.000Z', 'Letras Divertidas', 18, 92, '8.0', 30, 33),
  (3, 2, 'Breno Rocha', 1, '2026-09-15T08:45:00.000Z', 'Avaliação', 15, 88, '7.3', 30, 34),
  (4, 2, 'Breno Rocha', 1, '2026-09-08T10:10:00.000Z', 'Super Shift', 12, 84, '6.5', 18, 21),
  (5, 3, 'Clara Lopes', 1, '2026-09-16T09:30:00.000Z', 'Avaliação', 30, 98, '9.7', 58, 59),
  (6, 3, 'Clara Lopes', 1, '2026-09-11T14:00:00.000Z', 'Mestre dos Acentos', 26, 95, '8.9', 40, 42),
  (7, 4, 'Davi Souza', 2, '2026-09-12T15:20:00.000Z', 'Avaliação', 20, 90, '8.0', 38, 42),
  (8, 4, 'Davi Souza', 2, '2026-09-09T16:05:00.000Z', 'Amigos do Espaço', 17, 86, '7.1', 24, 28),
  (9, 5, 'Emilly Costa', 2, '2026-09-15T15:40:00.000Z', 'Avaliação', 28, 97, '9.4', 54, 56),
  (10, 5, 'Emilly Costa', 2, '2026-09-07T13:55:00.000Z', 'Digitação Fluida', 25, 93, '8.6', 45, 48),
  (11, 6, 'Felipe Nunes', 2, '2026-09-14T14:15:00.000Z', 'Avaliação', 14, 82, '6.4', 26, 32),
  (12, 6, 'Felipe Nunes', 2, '2026-09-05T15:10:00.000Z', 'Letras Divertidas', 11, 79, '5.9', 15, 19),
  (13, 7, 'Gabriela Ramos', 3, '2026-09-16T08:50:00.000Z', 'Avaliação', 35, 99, '10.0', 62, 63),
  (14, 7, 'Gabriela Ramos', 3, '2026-09-10T09:25:00.000Z', 'Super Shift', 32, 96, '9.2', 55, 57),
  (15, 8, 'Heitor Alves', 3, '2026-09-13T10:40:00.000Z', 'Avaliação', 19, 89, '7.5', 35, 39),
  (16, 8, 'Heitor Alves', 3, '2026-09-11T09:15:00.000Z', 'Mestre dos Acentos', 16, 85, '7.0', 22, 26),
  (17, 9, 'Isadora Lima', 3, '2026-09-15T09:35:00.000Z', 'Avaliação', 27, 95, '8.9', 50, 53),
  (18, 9, 'Isadora Lima', 3, '2026-09-08T10:30:00.000Z', 'Digitação Fluida', 24, 91, '8.2', 42, 46),
  (19, 4, 'Davi Souza', 2, '2026-09-16T14:05:00.000Z', 'Letras Divertidas', 21, 91, '8.1', 34, 37),
  (20, 2, 'Breno Rocha', 1, '2026-09-16T08:30:00.000Z', 'Amigos do Espaço', 13, 83, '6.5', 20, 24),
  (21, 6, 'Felipe Nunes', 2, '2026-09-16T14:40:00.000Z', 'Super Shift', 15, 84, '6.8', 24, 29),
  (22, 1, 'Ana Beatriz', 1, '2026-09-12T09:00:00.000Z', 'Digitação Fluida', 20, 93, '8.4', 38, 41),
  (23, 8, 'Heitor Alves', 3, '2026-09-16T08:55:00.000Z', 'Letras Divertidas', 18, 90, '8.0', 30, 33),
  (24, 5, 'Emilly Costa', 2, '2026-09-09T15:30:00.000Z', 'Mestre dos Acentos', 23, 92, '8.3', 39, 42);

INSERT INTO missions (id, key, name, description, icon, enabled, sort_order, difficulty, items) VALUES
  (1, 'letters', 'Letras Divertidas', 'Digite letras minúsculas para estourar os blocos que caem.', '🔤', TRUE, 1, 'Fácil',
   '["a","e","i","o","u","b","c","d","f","g","h","j","k","l","m","n","p","q","r","s","t","v","x","z"]'::jsonb),
  (2, 'shift', 'Super Shift', 'Digite nomes próprios usando a tecla Shift para as letras maiúsculas.', '🔠', TRUE, 2, 'Médio',
   '["Ana","Pedro","Maria","Ruan","Sofia","Gato","Casa","Brasil","Escola"]'::jsonb),
  (3, 'spacebar', 'Amigos do Espaço', 'Separe as palavras usando a barra de espaço.', '🪐', TRUE, 3, 'Médio',
   '["sol azul","lua cheia","casa linda","gato fofo","rio doce","mar calmo","bolo bom","livro novo"]'::jsonb),
  (4, 'accents', 'Mestre dos Acentos', 'Digite palavras acentuadas com o passo a passo do Tuki.', '✨', TRUE, 4, 'Difícil',
   '["café","pássaro","avó","maçã","pão","árvore","mãe","chá","irmão","balão","útil","bebê"]'::jsonb),
  (5, 'monkeytype', 'Digitação Fluida', 'Digitação livre estilo Monkeytype, por temas.', '⌨️', TRUE, 5, 'Desafio',
   '["O sapo pula no lago. O gato dorme na cama. A pipa voa bem alto."]'::jsonb);

INSERT INTO sessions (id, student_id, student_name, class_id, class_name, started_at, last_activity, status, mode, ppm, accuracy, combo, last_key) VALUES
  (1, 3, 'Clara Lopes', 1, '1º Ano A', '2026-09-16T09:20:00.000Z', '2026-09-16T09:42:00.000Z', 'active', 'Digitação Fluida', 28, 95, 12, 'Ç'),
  (2, 7, 'Gabriela Ramos', 3, '3º Ano A', '2026-09-16T09:15:00.000Z', '2026-09-16T09:41:30.000Z', 'active', 'Super Shift', 33, 98, 25, 'P'),
  (3, 5, 'Emilly Costa', 2, '2º Ano B', '2026-09-16T09:30:00.000Z', '2026-09-16T09:40:00.000Z', 'paused', 'Letras Divertidas', 25, 92, 8, 'E');

INSERT INTO settings (id, institution_name, allow_register_screens) VALUES
  (1, 'Escola Municipal Estrela do Saber', TRUE);

SELECT setval(pg_get_serial_sequence('users', 'id'),       (SELECT MAX(id) FROM users));
SELECT setval(pg_get_serial_sequence('classes', 'id'),     (SELECT MAX(id) FROM classes));
SELECT setval(pg_get_serial_sequence('students', 'id'),    (SELECT MAX(id) FROM students));
SELECT setval(pg_get_serial_sequence('assessments', 'id'), (SELECT MAX(id) FROM assessments));
SELECT setval(pg_get_serial_sequence('missions', 'id'),    (SELECT MAX(id) FROM missions));
SELECT setval(pg_get_serial_sequence('sessions', 'id'),    (SELECT MAX(id) FROM sessions));
SELECT setval(pg_get_serial_sequence('settings', 'id'),    (SELECT MAX(id) FROM settings));
