from rest_framework import serializers
from .models import Task


class TaskSerializer(serializers.ModelSerializer):
    class Meta:
        model = Task
        fields = [
            "id", "title", "description", "due_date", "status", "priority",
            "created_at", "due_time", "due_end_time",
        ]
        read_only_fields = ["id", "created_at"]

    def validate(self, attrs):
        start = attrs.get("due_time", getattr(self.instance, "due_time", None))
        end = attrs.get("due_end_time", getattr(self.instance, "due_end_time", None))

        if end is not None and start is None:
            raise serializers.ValidationError(
                {"due_end_time": "Нельзя указать конец без времени начала."}
            )
        if end is not None and start is not None and end <= start:
            raise serializers.ValidationError(
                {"due_end_time": "Конец должен быть позже начала."}
            )
        return attrs