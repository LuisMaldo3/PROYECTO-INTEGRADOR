"""Respuestas de error en JSON y en español (con DJANGO_DEBUG=false; en desarrollo Django muestra su página de detalle)."""
import logging

from django.http import JsonResponse

log = logging.getLogger(__name__)


def _json(codigo, mensaje):
    return JsonResponse({"status": codigo, "detail": mensaje, "mensaje": mensaje}, status=codigo)


def no_encontrado(request, exception=None):
    return _json(404, "El recurso solicitado no existe o fue eliminado.")


def sin_permiso(request, exception=None):
    return _json(403, "No tienes permiso para hacer esto.")


def solicitud_invalida(request, exception=None):
    return _json(400, "Hay datos incompletos o con formato incorrecto. Revísalos y vuelve a intentarlo.")


def error_servidor(request):
    log.error("Error inesperado en %s %s", request.method, request.path)
    return _json(500, "Error en el servidor. Vuelve a intentarlo en unos minutos.")
