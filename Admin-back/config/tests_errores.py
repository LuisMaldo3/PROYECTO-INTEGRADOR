from django.test import SimpleTestCase, override_settings


@override_settings(DEBUG=False)
class ErroresEnEspanolTests(SimpleTestCase):
    def test_ruta_inexistente_responde_json_en_espanol(self):
        r = self.client.get("/api/no-existe-esta-ruta/")
        self.assertEqual(r.status_code, 404)
        self.assertEqual(r.json()["detail"], "El recurso solicitado no existe o fue eliminado.")

    def test_error_inesperado_no_muestra_detalles(self):
        from config import errores
        r = errores.error_servidor(type("R", (), {"method": "GET", "path": "/x"})())
        self.assertEqual(r.status_code, 500)
        self.assertNotIn("Traceback", r.content.decode())
