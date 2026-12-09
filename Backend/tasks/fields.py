import re

from rest_framework import serializers

STRICT_DATE_RE = re.compile(r"^\d{4}-\d{2}-\d{2}$")


class StrictDateField(serializers.DateField):
    """Дата строго в формате ГГГГ-ММ-ДД (месяц и день из двух цифр)."""

    def to_internal_value(self, value):
        if isinstance(value, str) and not STRICT_DATE_RE.match(value.strip()):
            self.fail("invalid", format="ГГГГ-ММ-ДД")
        return super().to_internal_value(value)