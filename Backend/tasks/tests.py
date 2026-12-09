from django.contrib.auth import get_user_model
from django.test import TestCase
from django.urls import reverse
from rest_framework.test import APITestCase

from .models import Task

User = get_user_model()

class TaskDueTimeTests(TestCase):
    def setUp(self):
        self.user = User.objects.create_user(
            username="testuser",
            password="testpassword123",
        )
        self.client.force_login(self.user)
        self.list_url = reverse("task-list")

    def test_create_task_with_due_time(self):
        response = self.client.post(
            self.list_url,
            data={
                "title": "Задача со временем",
                "due_date": "2026-12-10",
                "due_time": "15:00",
            },
            content_type="application/json",
        )

        self.assertEqual(response.status_code, 201)
        self.assertEqual(response.json()["due_time"], "15:00:00")

    def test_create_task_without_due_time_returns_null(self):
        response = self.client.post(
            self.list_url,
            data={
                "title": "Задача без времени",
                "due_date": "2026-12-10",
            },
            content_type="application/json",
        )

        self.assertEqual(response.status_code, 201)
        self.assertIsNone(response.json()["due_time"])

    def test_list_tasks_returns_due_time(self):
        Task.objects.create(
            title="С временем",
            due_date="2026-12-10",
            due_time="15:00",
            owner=self.user,
        )
        Task.objects.create(
            title="Без времени",
            due_date="2026-12-11",
            owner=self.user,
        )

        response = self.client.get(self.list_url)

        self.assertEqual(response.status_code, 200)
        due_times = [item["due_time"] for item in response.json()]
        self.assertEqual(due_times, ["15:00:00", None])

class TaskDateFilterTests(APITestCase):
    url = "/api/v1/tasks/"

    def setUp(self):
        self.user = get_user_model().objects.create_user(username="first", password="test-pass-123")
        self.client.force_authenticate(self.user)
        Task.objects.create(title="Раньше", due_date="2026-11-30", owner=self.user)
        Task.objects.create(title="Внутри", due_date="2026-12-10", owner=self.user)

    def test_date_from(self):
        response = self.client.get(self.url, {"date_from": "2026-12-01"})
        self.assertEqual(response.status_code, 200)
        self.assertEqual([task["title"] for task in response.data], ["Внутри"])

    def test_date_to(self):
        response = self.client.get(self.url, {"date_to": "2026-12-05"})
        self.assertEqual(response.status_code, 200)
        self.assertEqual([task["title"] for task in response.data], ["Раньше"])

    def test_date_from_and_date_to(self):
        Task.objects.create(title="Позже", due_date="2026-12-20", owner=self.user)
        response = self.client.get(
            self.url,
            {"date_from": "2026-12-01", "date_to": "2026-12-15"},
        )
        self.assertEqual(response.status_code, 200)
        self.assertEqual([task["title"] for task in response.data], ["Внутри"])

    def test_boundary_dates_included(self):
        response_from = self.client.get(self.url, {"date_from": "2026-12-10"})
        self.assertEqual(response_from.status_code, 200)
        self.assertEqual([task["title"] for task in response_from.data], ["Внутри"])

        response_to = self.client.get(self.url, {"date_to": "2026-11-30"})
        self.assertEqual(response_to.status_code, 200)
        self.assertEqual([task["title"] for task in response_to.data], ["Раньше"])

    def test_invalid_date_returns_400(self):
        response_text = self.client.get(self.url, {"date_from": "abc"})
        self.assertEqual(response_text.status_code, 400)

        response_bad_day = self.client.get(self.url, {"date_to": "2026-02-30"})
        self.assertEqual(response_bad_day.status_code, 400)

    def test_other_users_tasks_not_visible(self):
        other_user = get_user_model().objects.create_user(
            username="second",
            password="test-pass-123",
        )
        Task.objects.create(title="Чужая", due_date="2026-12-10", owner=other_user)

        response = self.client.get(self.url)
        self.assertEqual(response.status_code, 200)
        titles = [task["title"] for task in response.data]
        self.assertNotIn("Чужая", titles)
        self.assertEqual(titles, ["Раньше", "Внутри"])

    def test_unauthenticated_returns_401(self):
        self.client.force_authenticate(None)
        response = self.client.get(self.url)
        self.assertEqual(response.status_code, 401)

    def test_create_update_and_delete_task(self):
        create_response = self.client.post(
            self.url,
            {"title": "Новая", "due_date": "2026-12-15"},
            format="json",
        )
        self.assertEqual(create_response.status_code, 201)
        task_id = create_response.data["id"]

        update_response = self.client.patch(
            f"{self.url}{task_id}/",
            {"title": "Обновлённая", "status": "done"},
            format="json",
        )
        self.assertEqual(update_response.status_code, 200)
        self.assertEqual(update_response.data["title"], "Обновлённая")
        self.assertEqual(update_response.data["status"], "done")

        delete_response = self.client.delete(f"{self.url}{task_id}/")
        self.assertEqual(delete_response.status_code, 204)
        self.assertFalse(Task.objects.filter(id=task_id).exists())

    def test_same_day_tasks_sorted_by_time(self):
        Task.objects.create(title="Без времени", due_date="2026-12-12", owner=self.user)
        Task.objects.create(title="Вечером", due_date="2026-12-12", due_time="15:00", owner=self.user)
        Task.objects.create(title="Утром", due_date="2026-12-12", due_time="09:00", owner=self.user)

        response = self.client.get(
            self.url,
            {"date_from": "2026-12-12", "date_to": "2026-12-12"},
        )

        self.assertEqual(response.status_code, 200)
        self.assertEqual(
            [task["title"] for task in response.data],
            ["Утром", "Вечером", "Без времени"],
        )

class TaskPriorityTests(APITestCase):
    def setUp(self):
        self.user = User.objects.create_user(
            username="priouser",
            password="testpassword123",
        )
        self.client.force_authenticate(self.user)
        self.list_url = reverse("task-list")

    def test_default_priority_is_none(self):
        response = self.client.post(
            self.list_url,
            {"title": "Без приоритета", "due_date": "2026-12-10"},
            format="json",
        )
        self.assertEqual(response.status_code, 201)
        self.assertEqual(response.json()["priority"], "none")

    def test_create_with_high_priority(self):
        response = self.client.post(
            self.list_url,
            {"title": "Важная", "due_date": "2026-12-10", "priority": "high"},
            format="json",
        )
        self.assertEqual(response.status_code, 201)
        self.assertEqual(response.json()["priority"], "high")

    def test_invalid_priority_returns_400(self):
        response = self.client.post(
            self.list_url,
            {"title": "Ошибка", "due_date": "2026-12-10", "priority": "urgent"},
            format="json",
        )
        self.assertEqual(response.status_code, 400)

class TaskEndTimeTests(APITestCase):
    def setUp(self):
        self.user = User.objects.create_user(
            username="endtimeuser",
            password="testpassword123",
        )
        self.client.force_authenticate(self.user)
        self.list_url = reverse("task-list")

    def test_create_with_end_time(self):
        response = self.client.post(
            self.list_url,
            {"title": "Пара", "due_date": "2026-12-10",
             "due_time": "10:00", "due_end_time": "11:30"},
            format="json",
        )
        self.assertEqual(response.status_code, 201)
        self.assertEqual(response.json()["due_end_time"], "11:30:00")

    def test_end_time_defaults_to_null(self):
        response = self.client.post(
            self.list_url,
            {"title": "Без конца", "due_date": "2026-12-10", "due_time": "10:00"},
            format="json",
        )
        self.assertEqual(response.status_code, 201)
        self.assertIsNone(response.json()["due_end_time"])

    def test_end_before_start_returns_400(self):
        response = self.client.post(
            self.list_url,
            {"title": "Ошибка", "due_date": "2026-12-10",
             "due_time": "12:00", "due_end_time": "11:00"},
            format="json",
        )
        self.assertEqual(response.status_code, 400)

    def test_end_equal_to_start_returns_400(self):
        response = self.client.post(
            self.list_url,
            {"title": "Ошибка", "due_date": "2026-12-10",
             "due_time": "12:00", "due_end_time": "12:00"},
            format="json",
        )
        self.assertEqual(response.status_code, 400)

    def test_end_without_start_returns_400(self):
        response = self.client.post(
            self.list_url,
            {"title": "Ошибка", "due_date": "2026-12-10", "due_end_time": "12:00"},
            format="json",
        )
        self.assertEqual(response.status_code, 400)

    def test_patch_end_time_checks_saved_start(self):
        task = Task.objects.create(
            title="Задача", due_date="2026-12-10",
            due_time="10:00", owner=self.user,
        )
        url = f"{self.list_url}{task.id}/"

        bad = self.client.patch(url, {"due_end_time": "09:00"}, format="json")
        self.assertEqual(bad.status_code, 400)

        good = self.client.patch(url, {"due_end_time": "12:00"}, format="json")
        self.assertEqual(good.status_code, 200)
        self.assertEqual(good.json()["due_end_time"], "12:00:00")

    def test_create_with_low_priority(self):
        response = self.client.post(
            self.list_url,
            {"title": "Несрочная", "due_date": "2026-12-10", "priority": "low"},
            format="json",
        )
        self.assertEqual(response.status_code, 201)
        self.assertEqual(response.json()["priority"], "low")

    def test_create_with_deadline_time(self):
        response = self.client.post("/api/v1/tasks/", {
            "title": "Домашка",
            "due_date": "2026-12-09",
            "due_time": "12:00",
            "due_end_time": "13:00",
            "deadline": "2026-12-10",
            "deadline_time": "18:00",
        }, format="json")
        self.assertEqual(response.status_code, 201)
        self.assertEqual(response.data["deadline_time"], "18:00:00")

    def test_deadline_time_without_date(self):
        response = self.client.post("/api/v1/tasks/", {
            "title": "Домашка",
            "due_date": "2026-12-09",
            "deadline_time": "18:00",
        }, format="json")
        self.assertEqual(response.status_code, 400)

class TaskStrictDateTests(APITestCase):
    def setUp(self):
        self.user = User.objects.create_user(
            username="datetester", password="testpassword123"
        )
        self.client.force_authenticate(self.user)
        self.url = reverse("task-list")

    def test_create_without_leading_zero_returns_400(self):
        response = self.client.post(
            self.url, {"title": "QA", "due_date": "2026-12-9"}, format="json"
        )
        self.assertEqual(response.status_code, 400)
        self.assertIn("due_date", response.data)

    def test_deadline_without_leading_zero_returns_400(self):
        response = self.client.post(
            self.url,
            {"title": "QA", "due_date": "2026-12-09", "deadline": "2026-12-1"},
            format="json",
        )
        self.assertEqual(response.status_code, 400)
        self.assertIn("deadline", response.data)

    def test_filter_without_leading_zero_returns_400(self):
        response = self.client.get(self.url, {"date_from": "2026-12-9"})
        self.assertEqual(response.status_code, 400)
        response = self.client.get(self.url, {"date_to": "2026-1-31"})
        self.assertEqual(response.status_code, 400)

    def test_padded_dates_still_work(self):
        response = self.client.post(
            self.url,
            {"title": "QA", "due_date": "2026-12-09", "deadline": "2026-12-11"},
            format="json",
        )
        self.assertEqual(response.status_code, 201)
        response = self.client.get(self.url, {"date_from": "2026-12-09"})
        self.assertEqual(response.status_code, 200)
        self.assertEqual(len(response.data), 1)

    def test_null_deadline_allowed(self):
        response = self.client.post(
            self.url,
            {"title": "QA", "due_date": "2026-12-09", "deadline": None},
            format="json",
        )
        self.assertEqual(response.status_code, 201)