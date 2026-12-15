-- Файл: sql/V1__init_schema.sql
-- СУБД: PostgreSQL 16+ | Назначение: Физическая модель данных платформы онлайн-опросов (3НФ)

CREATE TABLE users (
    user_id    INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name  VARCHAR(150) NOT NULL CHECK (length(trim(full_name)) > 0),
    email      VARCHAR(120) NOT NULL UNIQUE,
    role       VARCHAR(20)  NOT NULL CHECK (role IN ('CREATOR', 'RESPONDENT')),
    created_at TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE surveys (
    survey_id   INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    author_id   INTEGER      NOT NULL REFERENCES users (user_id) ON DELETE RESTRICT,
    title       VARCHAR(255) NOT NULL CHECK (length(trim(title)) > 0),
    description TEXT         NOT NULL DEFAULT '',
    status      VARCHAR(20)  NOT NULL DEFAULT 'DRAFT'
                CHECK (status IN ('DRAFT', 'PUBLISHED', 'CLOSED')),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE questions (
    question_id   INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    survey_id     INTEGER     NOT NULL REFERENCES surveys (survey_id) ON DELETE CASCADE,
    question_text TEXT        NOT NULL CHECK (length(trim(question_text)) > 0),
    question_type VARCHAR(30) NOT NULL
                  CHECK (question_type IN ('SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'TEXT')),
    is_required   BOOLEAN     NOT NULL DEFAULT TRUE,
    position      INTEGER     NOT NULL CHECK (position > 0),
    CONSTRAINT uq_questions_survey_pos UNIQUE (survey_id, position)
);

CREATE TABLE answer_options (
    option_id   INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    question_id INTEGER      NOT NULL REFERENCES questions (question_id) ON DELETE CASCADE,
    option_text VARCHAR(255) NOT NULL CHECK (length(trim(option_text)) > 0),
    position    INTEGER      NOT NULL CHECK (position > 0),
    CONSTRAINT uq_options_question_pos UNIQUE (question_id, position),
    CONSTRAINT uq_options_id_question  UNIQUE (option_id, question_id)
);

CREATE TABLE responses (
    response_id   INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    survey_id     INTEGER     NOT NULL REFERENCES surveys (survey_id) ON DELETE CASCADE,
    respondent_id INTEGER     NOT NULL REFERENCES users (user_id) ON DELETE RESTRICT,
    submitted_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_responses_survey_respondent UNIQUE (survey_id, respondent_id)
);

CREATE TABLE response_items (
    item_id     INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    response_id INTEGER NOT NULL REFERENCES responses (response_id) ON DELETE CASCADE,
    question_id INTEGER NOT NULL REFERENCES questions (question_id) ON DELETE CASCADE,
    option_id   INTEGER NULL,
    text_answer TEXT    NULL,
    CONSTRAINT fk_items_option_belongs_to_question
        FOREIGN KEY (option_id, question_id)
        REFERENCES answer_options (option_id, question_id) ON DELETE RESTRICT,
    CONSTRAINT chk_items_value_xor CHECK (
        (option_id IS NOT NULL AND text_answer IS NULL)
        OR
        (option_id IS NULL AND text_answer IS NOT NULL AND length(trim(text_answer)) > 0)
    )
);

CREATE INDEX idx_surveys_author_status ON surveys (author_id, status);
CREATE INDEX idx_questions_survey      ON questions (survey_id);
CREATE INDEX idx_options_question      ON answer_options (question_id);
CREATE INDEX idx_responses_survey      ON responses (survey_id);
CREATE INDEX idx_items_resp_question   ON response_items (response_id, question_id);

CREATE UNIQUE INDEX uq_items_response_question_option
    ON response_items (response_id, question_id, option_id)
    WHERE option_id IS NOT NULL;
