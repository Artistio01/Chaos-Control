from django.contrib.auth import get_user_model
from django.test import TestCase
from django.urls import reverse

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