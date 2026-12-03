from django.contrib.auth.password_validation import validate_password
from rest_framework import serializers

from .models import User


class RegisterSerializer(serializers.ModelSerializer):
    password = serializers.CharField(write_only=True)

    class Meta:
        model = User
        fields = ["id", "username", "email", "password"]

    def validate(self, data):
        user = User(username=data.get("username"), email=data.get("email", ""))
        validate_password(data["password"], user)
        return data

    def create(self, validated_data):
        return User.objects.create_user(**validated_data)