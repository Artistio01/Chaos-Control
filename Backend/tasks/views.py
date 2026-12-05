from rest_framework import permissions, viewsets

from .models import Task
from .serializers import TaskSerializer

class TaskViewSet(viewsets.ModelViewSet):
    serializer_class = TaskSerializer
    permission_classes = [permissions.IsAuthenticated]

    def get_queryset(self):
        queryset = Task.objects.filter(owner=self.request.user)
        return queryset.order_by("due_date", "due_time", "id")

    def perform_create(self, serializer):
        serializer.save(owner=self.request.user)
