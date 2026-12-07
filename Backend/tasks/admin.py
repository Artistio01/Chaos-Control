from django.contrib import admin

from .models import Task


@admin.register(Task)
class TaskAdmin(admin.ModelAdmin):
    list_display = ("title", "due_date", "status", "owner")
    list_filter = ("status", "due_date")
    search_fields = ("title", "description")