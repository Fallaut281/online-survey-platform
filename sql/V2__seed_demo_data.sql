-- Файл: sql/V2__seed_demo_data.sql
-- Контрольный набор данных (1 создатель, 3 респондента, 1 опрос, 4 вопроса)

INSERT INTO users (full_name, email, role) VALUES
    ('Реш А.А.',      'resh@mirea.ru',    'CREATOR'),
    ('Иванов И.И.',   'ivanov@mirea.ru',  'RESPONDENT'),
    ('Петрова А.С.',  'petrova@mirea.ru', 'RESPONDENT'),
    ('Сидоров В.К.',  'sidorov@mirea.ru', 'RESPONDENT');

INSERT INTO surveys (author_id, title, description, status) VALUES
    (1, 'Оценка удобства инструментов разработки', 'Опрос ИИТ', 'PUBLISHED');

INSERT INTO questions (survey_id, question_text, question_type, is_required, position) VALUES
    (1, 'Удобна ли среда VS Code?', 'SINGLE_CHOICE', TRUE, 1),
    (1, 'Используемые вами технологии:', 'MULTIPLE_CHOICE', TRUE, 2),
    (1, 'Планируете ли вы использовать Docker? (необязательный)', 'SINGLE_CHOICE', FALSE, 3),
    (1, 'Ваши пожелания по платформе:', 'TEXT', FALSE, 4);

INSERT INTO answer_options (question_id, option_text, position) VALUES
    (1, 'Полностью удобна', 1),
    (1, 'Скорее удобна', 2),
    (1, 'Требует настройки', 3),
    (2, 'Python 3', 1),
    (2, 'Java', 2),
    (2, 'PostgreSQL', 3),
    (2, 'Git / GitHub', 4),
    (3, 'Да, планирую', 1),
    (3, 'Нет', 2);

INSERT INTO responses (survey_id, respondent_id) VALUES
    (1, 2),
    (1, 3),
    (1, 4);

-- Ответы респондента 2 (сессия 1)
INSERT INTO response_items (response_id, question_id, option_id, text_answer) VALUES
    (1, 1, 1, NULL),
    (1, 2, 4, NULL),
    (1, 2, 6, NULL),
    (1, 2, 7, NULL),
    (1, 3, 8, NULL),
    (1, 4, NULL, 'Добавить экспорт в CSV.');

-- Ответы респондента 3 (сессия 2)
INSERT INTO response_items (response_id, question_id, option_id, text_answer) VALUES
    (2, 1, 1, NULL),
    (2, 2, 4, NULL),
    (2, 2, 5, NULL),
    (2, 2, 6, NULL),
    (2, 2, 7, NULL),
    (2, 3, 9, NULL);

-- Ответы респондента 4 (сессия 3, пропускает необязательные вопросы 3 и 4)
INSERT INTO response_items (response_id, question_id, option_id, text_answer) VALUES
    (3, 1, 2, NULL),
    (3, 2, 4, NULL),
    (3, 2, 7, NULL);
