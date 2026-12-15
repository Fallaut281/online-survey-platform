"""
Модульные тесты процедурной реализации (Т-01 – Т-12).
Совместимы с pytest и со стандартным модулем unittest.
"""
import os
import sys
import unittest

sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "src", "python")))
import survey_procedural as sp


class TestSurveyProcedural(unittest.TestCase):
    def setUp(self):
        self.db = sp.create_storage()
        self.creator = sp.register_user(self.db, "Реш А.А.", "resh@mirea.ru", "CREATOR")
        self.r1 = sp.register_user(self.db, "Иванов И.И.", "ivanov@mirea.ru", "RESPONDENT")
        self.r2 = sp.register_user(self.db, "Петрова А.С.", "petrova@mirea.ru", "RESPONDENT")
        self.r3 = sp.register_user(self.db, "Сидоров В.К.", "sidorov@mirea.ru", "RESPONDENT")
        self.sid = sp.create_survey(self.db, self.creator, "Оценка инструментов", "Опрос ИИТ")

    def _build_standard_survey(self):
        q1 = sp.add_question(self.db, self.sid, "Удобна ли VS Code?", "SINGLE_CHOICE", True,
                             ["Полностью", "Скорее да", "Нет"])
        q2 = sp.add_question(self.db, self.sid, "Технологии:", "MULTIPLE_CHOICE", True,
                             ["Python 3", "Java", "PostgreSQL", "Git"])
        q3 = sp.add_question(self.db, self.sid, "Нужен ли Docker?", "SINGLE_CHOICE", False,
                             ["Да", "Нет"])
        q4 = sp.add_question(self.db, self.sid, "Пожелания:", "TEXT", False)
        return q1, q2, q3, q4

    def test_t01_publish_empty_survey_fails(self):
        ok, _ = sp.publish_survey(self.db, self.sid)
        self.assertFalse(ok)
        self.assertEqual(self.db["surveys"][self.sid]["status"], "DRAFT")

    def test_t02_publish_single_option_fails(self):
        sp.add_question(self.db, self.sid, "1 вариант", "SINGLE_CHOICE", True, ["Единственный"])
        ok, _ = sp.publish_survey(self.db, self.sid)
        self.assertFalse(ok)
        self.assertEqual(self.db["surveys"][self.sid]["status"], "DRAFT")

    def test_t03_publish_valid_survey_succeeds(self):
        self._build_standard_survey()
        ok, _ = sp.publish_survey(self.db, self.sid)
        self.assertTrue(ok)
        self.assertEqual(self.db["surveys"][self.sid]["status"], "PUBLISHED")

    def test_t04_submit_to_draft_fails(self):
        q1, q2, _, _ = self._build_standard_survey()
        ok, _ = sp.submit_response(self.db, self.sid, self.r1, {q1: 1, q2: [4]})
        self.assertFalse(ok)
        self.assertEqual(len(self.db["responses"]), 0)

    def test_t05_missing_required_or_blank_fails(self):
        q1, q2, _, _ = self._build_standard_survey()
        sp.publish_survey(self.db, self.sid)
        ok, _ = sp.submit_response(self.db, self.sid, self.r1, {q1: 1})
        self.assertFalse(ok)
        self.assertEqual(len(self.db["responses"]), 0)
        self.assertEqual(len(self.db["response_items"]), 0)

    def test_t06_cross_question_option_rejected_atomically(self):
        q1, q2, _, _ = self._build_standard_survey()
        sp.publish_survey(self.db, self.sid)
        sp.submit_response(self.db, self.sid, self.r1, {q1: 1, q2: [4, 6]})
        before_resp, before_items = len(self.db["responses"]), len(self.db["response_items"])
        ok, msg = sp.submit_response(self.db, self.sid, self.r2, {q1: 4, q2: [4, 7]})
        self.assertFalse(ok)
        self.assertIn("не принадлежит вопросу", msg)
        self.assertEqual(len(self.db["responses"]), before_resp)
        self.assertEqual(len(self.db["response_items"]), before_items)

    def test_t07_duplicate_options_in_multiple_choice_fails(self):
        q1, q2, _, _ = self._build_standard_survey()
        sp.publish_survey(self.db, self.sid)
        ok, _ = sp.submit_response(self.db, self.sid, self.r1, {q1: 1, q2: [4, 4, 7]})
        self.assertFalse(ok)

    def test_t08_duplicate_submission_by_same_respondent_fails(self):
        q1, q2, _, _ = self._build_standard_survey()
        sp.publish_survey(self.db, self.sid)
        self.assertTrue(sp.submit_response(self.db, self.sid, self.r1, {q1: 1, q2: [4]})[0])
        ok, msg = sp.submit_response(self.db, self.sid, self.r1, {q1: 2, q2: [5]})
        self.assertFalse(ok)
        self.assertIn("уже отправлял", msg)
        self.assertEqual(len(self.db["responses"]), 1)

    def test_t09_optional_questions_can_be_skipped(self):
        q1, q2, _, _ = self._build_standard_survey()
        sp.publish_survey(self.db, self.sid)
        ok, _ = sp.submit_response(self.db, self.sid, self.r1, {q1: 1, q2: [4, 7]})
        self.assertTrue(ok)

    def test_t10_statistics_with_zero_respondents(self):
        self._build_standard_survey()
        sp.publish_survey(self.db, self.sid)
        stats = sp.calculate_survey_statistics(self.db, self.sid)
        self.assertEqual(stats["total_respondents"], 0)
        for opt in stats["questions"][0]["options"]:
            self.assertEqual(opt["percentage"], 0.0)

    def test_t11_optional_question_denominator_mq(self):
        q1, q2, q3, q4 = self._build_standard_survey()
        sp.publish_survey(self.db, self.sid)
        sp.submit_response(self.db, self.sid, self.r1, {q1: 1, q2: [4, 6, 7], q3: 8, q4: "CSV"})
        sp.submit_response(self.db, self.sid, self.r2, {q1: 1, q2: [4, 5, 6, 7], q3: 9})
        sp.submit_response(self.db, self.sid, self.r3, {q1: 2, q2: [4, 7]})
        stats = sp.calculate_survey_statistics(self.db, self.sid)
        self.assertEqual(stats["total_respondents"], 3)
        q3_stat = stats["questions"][2]
        self.assertEqual(q3_stat["answered_count"], 2)
        self.assertEqual(q3_stat["options"][0]["percentage"], 50.0)
        self.assertEqual(q3_stat["options"][1]["percentage"], 50.0)

    def test_t12_edit_published_survey_raises(self):
        self._build_standard_survey()
        sp.publish_survey(self.db, self.sid)
        with self.assertRaises(ValueError):
            sp.add_question(self.db, self.sid, "Лишний вопрос", "TEXT", False)


if __name__ == "__main__":
    unittest.main()
