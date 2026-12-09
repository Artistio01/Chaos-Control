
from django.contrib.auth import get_user_model
from rest_framework.test import APITestCase


class AuthTests(APITestCase):
    register_url = "/api/v1/auth/register/"
    login_url = "/api/v1/auth/login/"
    refresh_url = "/api/v1/auth/refresh/"
    tasks_url = "/api/v1/tasks/"
    health_url = "/api/v1/health/"

    def setUp(self):
        self.data = {
            "username": "student",
            "email": "student@example.com",
            "password": "test-pass-123"
        }

    def test_register(self):
        response = self.client.post(self.register_url, self.data)
        self.assertEqual(response.status_code, 201)
        self.assertTrue(
            get_user_model().objects.filter(username="student").exists()
        )

    def test_password_not_returned(self):
        response = self.client.post(self.register_url, self.data)
        self.assertNotIn("password", response.data)

    def test_password_is_hashed(self):
        self.client.post(self.register_url, self.data)
        user = get_user_model().objects.get(username="student")
        self.assertTrue(user.check_password("test-pass-123"))
        self.assertNotEqual(user.password, "test-pass-123")

    def test_duplicate_username(self):
        self.client.post(self.register_url, self.data)
        response = self.client.post(self.register_url, self.data)
        self.assertEqual(response.status_code, 400)

    def test_register_without_username(self):
        data = self.data.copy()
        data.pop("username")
        response = self.client.post(self.register_url, data)
        self.assertEqual(response.status_code, 400)

    def test_register_without_password(self):
        data = self.data.copy()
        data.pop("password")
        response = self.client.post(self.register_url, data)
        self.assertEqual(response.status_code, 400)

    def test_login(self):
        self.client.post(self.register_url, self.data)
        response = self.client.post(self.login_url, {
            "username": "student",
            "password": "test-pass-123"
        })
        self.assertEqual(response.status_code, 200)
        self.assertIn("access", response.data)
        self.assertIn("refresh", response.data)

    def test_login_wrong_password(self):
        self.client.post(self.register_url, self.data)
        response = self.client.post(self.login_url, {
            "username": "student",
            "password": "wrong-password"
        })
        self.assertEqual(response.status_code, 401)

    def test_login_nonexistent_user(self):
        response = self.client.post(self.login_url, {
            "username": "unknown",
            "password": "test-pass-123"
        })
        self.assertEqual(response.status_code, 401)

    def test_refresh_token(self):
        self.client.post(self.register_url, self.data)
        login = self.client.post(self.login_url, {
            "username": "student",
            "password": "test-pass-123"
        })
        response = self.client.post(self.refresh_url, {
            "refresh": login.data["refresh"]
        })
        self.assertEqual(response.status_code, 200)

    def test_invalid_refresh_token(self):
        response = self.client.post(self.refresh_url, {
            "refresh": "invalid-token"
        })
        self.assertEqual(response.status_code, 401)

    def test_tasks_with_access_token(self):
        self.client.post(self.register_url, self.data)
        login = self.client.post(self.login_url, {
            "username": "student",
            "password": "test-pass-123"
        })
        access = login.data["access"]
        self.client.credentials(
            HTTP_AUTHORIZATION=f"Bearer {access}"
        )
        response = self.client.get(self.tasks_url)
        self.assertEqual(response.status_code, 200)

    def test_tasks_without_token(self):
        response = self.client.get(self.tasks_url)
        self.assertEqual(response.status_code, 401)

    def test_health_without_login(self):
        response = self.client.get(self.health_url)
        self.assertEqual(response.status_code, 200)

    def test_register_weak_password_returns_password_error(self):
        data = self.data.copy()
        data["password"] = "12345678"
        response = self.client.post(self.register_url, data)
        self.assertEqual(response.status_code, 400)
        self.assertIn("password", response.json())