-- Файл: sql/analytics.sql
-- Расчёт частот (c_j) и долей (p_j = c_j / M_q * 100%) с учётом необязательных вопросов
WITH question_respondents AS (
    SELECT
        ri.question_id,
        COUNT(DISTINCT ri.response_id) AS m_q
    FROM response_items ri
    JOIN responses r ON r.response_id = ri.response_id
    WHERE r.survey_id = 1
    GROUP BY ri.question_id
)
SELECT
    q.position                                                     AS question_pos,
    q.question_text,
    q.question_type,
    COALESCE(qr.m_q, 0)                                            AS answered_m_q,
    ao.option_text,
    COUNT(ri.item_id)                                              AS votes_count,
    COALESCE(
        ROUND(COUNT(ri.item_id)::NUMERIC * 100.0 / NULLIF(qr.m_q, 0), 2),
        0.00
    )                                                              AS share_percent
FROM questions q
JOIN answer_options ao
    ON ao.question_id = q.question_id
LEFT JOIN question_respondents qr
    ON qr.question_id = q.question_id
LEFT JOIN response_items ri
    ON ri.question_id = q.question_id
   AND ri.option_id   = ao.option_id
   AND ri.response_id IN (SELECT response_id FROM responses WHERE survey_id = 1)
WHERE q.survey_id = 1
  AND q.question_type IN ('SINGLE_CHOICE', 'MULTIPLE_CHOICE')
GROUP BY q.position, q.question_text, q.question_type, qr.m_q, ao.position, ao.option_text
ORDER BY q.position, ao.position;
