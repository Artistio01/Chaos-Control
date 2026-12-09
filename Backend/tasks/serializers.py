from rest_framework import serializers
from .fields import StrictDateField
from .models import Task


class TaskSerializer(serializers.ModelSerializer):
    due_date = StrictDateField()
    deadline = StrictDateField(required=False, allow_null=True)
    class Meta:
        model = Task
        fields = [
            "id", "title", "description", "due_date", "status", "priority",
            "created_at", "due_time", "due_end_time", "deadline", "deadline_time"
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

        deadline = attrs.get("deadline", getattr(self.instance, "deadline", None))
        deadline_time = attrs.get("deadline_time", getattr(self.instance, "deadline_time", None))
        if deadline_time and not deadline:
            raise serializers.ValidationError(
                {"deadline_time": "Нельзя указать время дедлайна без даты."}
            )
        
        return attrs