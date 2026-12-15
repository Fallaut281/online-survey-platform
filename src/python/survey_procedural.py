"""
Модуль: survey_procedural.py
Назначение: Процедурная реализация алгоритмов платформы онлайн-опросов (Этап 3).
"""
from datetime import datetime
from typing import Dict, List, Any, Tuple


def create_storage() -> Dict[str, Any]:
    return {
        "users": {}, "surveys": {}, "questions": {},
        "answer_options": {}, "responses": {}, "response_items": [],
        "counters": {"user_id": 1, "survey_id": 1, "question_id": 1,
                     "option_id": 1, "response_id": 1, "item_id": 1}
    }


def _next_id(storage: Dict[str, Any], key: str) -> int:
    val = storage["counters"][key]
    storage["counters"][key] += 1
    return val


def register_user(storage: Dict[str, Any], full_name: str, email: str, role: str) -> int:
    uid = _next_id(storage, "user_id")
    storage["users"][uid] = {
        "user_id": uid, "full_name": full_name.strip(),
        "email": email.strip(), "role": role,
        "created_at": datetime.now().isoformat(timespec="seconds")
    }
    return uid


def create_survey(storage: Dict[str, Any], author_id: int, title: str, description: str) -> int:
    if author_id not in storage["users"]:
        raise ValueError(f"Автор ID={author_id} не найден.")
    sid = _next_id(storage, "survey_id")
    storage["surveys"][sid] = {
        "survey_id": sid, "author_id": author_id,
        "title": title.strip(), "description": description.strip(),
        "status": "DRAFT", "created_at": datetime.now().isoformat(timespec="seconds")
    }
    return sid


def add_question(storage: Dict[str, Any], survey_id: int, question_text: str,
                 question_type: str, is_required: bool = True, options: List[str] = None) -> int:
    survey = storage["surveys"].get(survey_id)
    if not survey or survey["status"] != "DRAFT":
        raise ValueError("Редактирование возможно только для опроса в статусе DRAFT.")
    if question_type not in ("SINGLE_CHOICE", "MULTIPLE_CHOICE", "TEXT"):
        raise ValueError(f"Некорректный тип вопроса: {question_type}")
    pos = sum(1 for q in storage["questions"].values() if q["survey_id"] == survey_id) + 1
    qid = _next_id(storage, "question_id")
    storage["questions"][qid] = {
        "question_id": qid, "survey_id": survey_id, "question_text": question_text.strip(),
        "question_type": question_type, "is_required": is_required, "position": pos
    }
    if options and question_type in ("SINGLE_CHOICE", "MULTIPLE_CHOICE"):
        for idx, opt_text in enumerate(options, start=1):
            oid = _next_id(storage, "option_id")
            storage["answer_options"][oid] = {
                "option_id": oid, "question_id": qid,
                "option_text": opt_text.strip(), "position": idx
            }
    return qid


def publish_survey(storage: Dict[str, Any], survey_id: int) -> Tuple[bool, str]:
    """Алгоритм 1: Предпубликационная валидация и публикация опроса."""
    survey = storage["surveys"].get(survey_id)
    if not survey or survey["status"] != "DRAFT":
        return False, "Ошибка: Опрос не найден или уже опубликован."
    questions = [q for q in storage["questions"].values() if q["survey_id"] == survey_id]
    if not questions:
        return False, "Ошибка публикации: Опрос не содержит вопросов."
    for q in questions:
        if q["question_type"] in ("SINGLE_CHOICE", "MULTIPLE_CHOICE"):
            opts = [o for o in storage["answer_options"].values() if o["question_id"] == q["question_id"]]
            if len(opts) < 2:
                return False, f"Ошибка: Вопрос №{q['position']} содержит менее 2 вариантов ответа."
    survey["status"] = "PUBLISHED"
    return True, f"Опрос «{survey['title']}» (ID={survey_id}) успешно опубликован."


def submit_response(storage: Dict[str, Any], survey_id: int,
                    respondent_id: int, answers: Dict[int, Any]) -> Tuple[bool, str]:
    """Алгоритм 2: Валидация ответов и атомарное сохранение при отсутствии ошибок."""
    survey = storage["surveys"].get(survey_id)
    if not survey or survey["status"] != "PUBLISHED":
        return False, "Ошибка: Опрос недоступен для прохождения."
    for r in storage["responses"].values():
        if r["survey_id"] == survey_id and r["respondent_id"] == respondent_id:
            return False, f"Отказ: Респондент ID={respondent_id} уже отправлял анкету по данному опросу."

    questions = sorted(
        [q for q in storage["questions"].values() if q["survey_id"] == survey_id],
        key=lambda x: x["position"]
    )
    buffer_items = []

    for q in questions:
        qid, qtype, ans = q["question_id"], q["question_type"], answers.get(q["question_id"])
        is_empty = (ans is None) or (isinstance(ans, str) and not ans.strip()) or (isinstance(ans, list) and len(ans) == 0)
        if is_empty:
            if q["is_required"]:
                return False, f"Отказ: Не заполнен обязательный вопрос №{q['position']}."
            continue

        valid_opts = {o["option_id"] for o in storage["answer_options"].values() if o["question_id"] == qid}
        if qtype == "SINGLE_CHOICE":
            if not isinstance(ans, int) or isinstance(ans, bool) or ans not in valid_opts:
                return False, f"Отказ: Вариант ID={ans} не принадлежит вопросу №{q['position']} (ID={qid})."
            buffer_items.append({"question_id": qid, "option_id": ans, "text_answer": None})
        elif qtype == "MULTIPLE_CHOICE":
            if not isinstance(ans, list) or len(set(ans)) != len(ans):
                return False, f"Отказ: Некорректный список вариантов в вопросе №{q['position']}."
            for oid in ans:
                if not isinstance(oid, int) or isinstance(oid, bool) or oid not in valid_opts:
                    return False, f"Отказ: Вариант ID={oid} не принадлежит вопросу №{q['position']} (ID={qid})."
                buffer_items.append({"question_id": qid, "option_id": oid, "text_answer": None})
        elif qtype == "TEXT":
            if not isinstance(ans, str):
                return False, f"Отказ: Ожидается строка в вопросе №{q['position']}."
            buffer_items.append({"question_id": qid, "option_id": None, "text_answer": ans.strip()})

    rid = _next_id(storage, "response_id")
    storage["responses"][rid] = {
        "response_id": rid, "survey_id": survey_id,
        "respondent_id": respondent_id, "submitted_at": datetime.now().isoformat(timespec="seconds")
    }
    for item in buffer_items:
        storage["response_items"].append({
            "item_id": _next_id(storage, "item_id"), "response_id": rid,
            "question_id": item["question_id"], "option_id": item["option_id"],
            "text_answer": item["text_answer"]
        })
    return True, f"Ответ респондента ID={respondent_id} успешно сохранён (сессия №{rid})."


def calculate_survey_statistics(storage: Dict[str, Any], survey_id: int) -> Dict[str, Any]:
    """Алгоритм 3: Расчёт статистики; знаменатель p_j = число ответивших на вопрос M_q."""
    survey = storage["surveys"][survey_id]
    resp_ids = {r["response_id"] for r in storage["responses"].values() if r["survey_id"] == survey_id}
    questions = sorted(
        [q for q in storage["questions"].values() if q["survey_id"] == survey_id],
        key=lambda x: x["position"]
    )
    report_questions = []
    for q in questions:
        qid = q["question_id"]
        q_items = [it for it in storage["response_items"] if it["response_id"] in resp_ids and it["question_id"] == qid]
        m_q = len({it["response_id"] for it in q_items})

        if q["question_type"] in ("SINGLE_CHOICE", "MULTIPLE_CHOICE"):
            opts = sorted([o for o in storage["answer_options"].values() if o["question_id"] == qid], key=lambda x: x["position"])
            counts = {o["option_id"]: 0 for o in opts}
            for it in q_items:
                counts[it["option_id"]] += 1
            opt_stats = [
                {"option_text": o["option_text"], "count": counts[o["option_id"]],
                 "percentage": round((counts[o["option_id"]] / m_q) * 100.0, 2) if m_q > 0 else 0.0}
                for o in opts
            ]
            report_questions.append({
                "position": q["position"], "question_text": q["question_text"],
                "question_type": q["question_type"], "answered_count": m_q, "options": opt_stats
            })
        else:
            texts = [it["text_answer"] for it in q_items if it["text_answer"]]
            report_questions.append({
                "position": q["position"], "question_text": q["question_text"],
                "question_type": q["question_type"], "answered_count": m_q, "text_answers": texts
            })
    return {"survey_id": survey_id, "title": survey["title"],
            "total_respondents": len(resp_ids), "questions": report_questions}


if __name__ == "__main__":
    db = create_storage()
    creator = register_user(db, "Реш А.А.", "resh@mirea.ru", "CREATOR")
    r1 = register_user(db, "Иванов И.И.", "ivanov@mirea.ru", "RESPONDENT")
    r2 = register_user(db, "Петрова А.С.", "petrova@mirea.ru", "RESPONDENT")
    r3 = register_user(db, "Сидоров В.К.", "sidorov@mirea.ru", "RESPONDENT")

    sid = create_survey(db, creator, "Оценка удобства инструментов разработки", "Опрос ИИТ")
    q1 = add_question(db, sid, "Удобна ли среда VS Code?", "SINGLE_CHOICE", True,
                      ["Полностью удобна", "Скорее удобна", "Требует настройки"])
    q2 = add_question(db, sid, "Используемые вами технологии:", "MULTIPLE_CHOICE", True,
                      ["Python 3", "Java", "PostgreSQL", "Git / GitHub"])
    q3 = add_question(db, sid, "Планируете ли вы использовать Docker? (необязательный)",
                      "SINGLE_CHOICE", False, ["Да, планирую", "Нет"])
    q4 = add_question(db, sid, "Ваши пожелания по платформе:", "TEXT", False)

    print(publish_survey(db, sid)[1])
    print(submit_response(db, sid, r1, {q1: 1, q2: [4, 6, 7], q3: 8, q4: "Добавить экспорт в CSV."})[1])
    print(submit_response(db, sid, r2, {q1: 1, q2: [4, 5, 6, 7], q3: 9})[1])

    print("\n--- Проверка отказа при выборе варианта из чужого вопроса ---")
    print("Состояние БД до попытки: сессий =", len(db["responses"]), ", элементов =", len(db["response_items"]))
    print(submit_response(db, sid, r3, {q1: 4, q2: [4, 7]})[1])
    print("Состояние БД после отказа: сессий =", len(db["responses"]), ", элементов =", len(db["response_items"]))

    print("\n--- Проверка отказа при повторной отправке анкеты ---")
    print(submit_response(db, sid, r1, {q1: 2, q2: [4]})[1])

    print("\n--- Корректное прохождение респондентом r3 (без необязательных вопросов) ---")
    print(submit_response(db, sid, r3, {q1: 2, q2: [4, 7]})[1])

    stats = calculate_survey_statistics(db, sid)
    print(f"\nОтчёт: «{stats['title']}» (Всего прошло опрос N = {stats['total_respondents']} чел.)")
    for qs in stats["questions"]:
        print(f"Вопрос {qs['position']}: {qs['question_text']} [знаменатель M_q = {qs['answered_count']} чел.]")
        if "options" in qs:
            for op in qs["options"]:
                print(f"  - {op['option_text']}: {op['count']} чел. ({op['percentage']}%)")
        else:
            for t in qs["text_answers"]:
                print(f"  * «{t}»")
