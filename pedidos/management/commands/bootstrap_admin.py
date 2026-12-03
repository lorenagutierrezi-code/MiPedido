import os

from django.contrib.auth import get_user_model
from django.core.management.base import BaseCommand


class Command(BaseCommand):
    """Create the first hosted admin from private environment variables."""

    help = "Create the initial administrator when deployment credentials are set."

    def handle(self, *args, **options):
        username = os.environ.get("DJANGO_BOOTSTRAP_ADMIN_USERNAME")
        email = os.environ.get("DJANGO_BOOTSTRAP_ADMIN_EMAIL")
        password = os.environ.get("DJANGO_BOOTSTRAP_ADMIN_PASSWORD")

        if not any((username, email, password)):
            self.stdout.write("No hay credenciales iniciales; se omite la creación.")
            return
        if not all((username, email, password)):
            raise ValueError(
                "Configura username, email y password para crear el administrador inicial."
            )

        user_model = get_user_model()
        if user_model.objects.filter(username=username).exists():
            self.stdout.write("El administrador inicial ya existe; no se hicieron cambios.")
            return

        user_model.objects.create_superuser(
            username=username,
            email=email,
            password=password,
        )
        self.stdout.write("Administrador inicial creado.")
