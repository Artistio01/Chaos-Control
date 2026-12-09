from rest_framework import permissions, viewsets, serializers

from .models import Task
from .fields import StrictDateField
from .serializers import TaskSerializer

class TaskViewSet(viewsets.ModelViewSet):
    serializer_class = TaskSerializer
    permission_classes = [permissions.IsAuthenticated]

    def get_queryset(self):
        queryset = Task.objects.filter(owner=self.request.user)
        params = self.request.query_params
        lookups = {"date_from": "due_date__gte", "date_to": "due_date__lte"}
        for name, lookup in lookups.items():
            value = params.get(name)
            if value:
                try:
                    date = StrictDateField().run_validation(value)
                except serializers.ValidationError as error:
                    raise serializers.ValidationError({name: error.detail})
                queryset = queryset.filter(**{lookup: date})
        return queryset.order_by("due_date", "due_time", "id")

    def perform_create(self, serializer):
        serializer.save(owner=self.request.user)
