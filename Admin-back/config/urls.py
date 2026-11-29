from django.urls import include, path

urlpatterns = [
    path("api/usuarios/", include("usuarios.urls")),
    path("api/", include("actividades.urls")),
]

# Con DJANGO_DEBUG=false los errores salen en JSON y en español, sin detalles internos.
handler400 = "config.errores.solicitud_invalida"
handler403 = "config.errores.sin_permiso"
handler404 = "config.errores.no_encontrado"
handler500 = "config.errores.error_servidor"
