from unittest import mock

from django.test import SimpleTestCase

from . import resultados_competencias


class _Coleccion:
    def __init__(self, docs):
        self.docs = docs

    def find(self, filtro):
        return [d for d in self.docs if d.get('estado') == filtro.get('estado')]


class EquiposPorDepartamentoTests(SimpleTestCase):
    """En las competencias por equipos, cada departamento con inscritos es un participante."""

    def test_agrupa_por_departamento_y_no_por_estudiante(self):
        docs = [
            {'_id': 'a', 'estudianteId': 'e1', 'estado': 'inscrita', 'rolEquipo': 'departamento', 'equipoId': 'td', 'nombreEquipo': 'TD'},
            {'_id': 'b', 'estudianteId': 'e2', 'estado': 'inscrita', 'rolEquipo': 'departamento', 'equipoId': 'td', 'nombreEquipo': 'TD'},
            {'_id': 'c', 'estudianteId': 'e3', 'estado': 'inscrita', 'rolEquipo': 'departamento', 'equipoId': 'mecanica', 'nombreEquipo': 'Mecánica'},
            {'_id': 'd', 'estudianteId': 'e4', 'estado': 'inscrita', 'rolEquipo': 'departamento', 'equipoId': None},
            {'_id': 'x', 'estudianteId': 'e5', 'estado': 'cancelada', 'rolEquipo': 'departamento', 'equipoId': 'dpg'},
        ]
        with mock.patch.object(resultados_competencias.mongo, 'inscripciones', return_value=_Coleccion(docs)):
            validos = resultados_competencias.participantes_confirmados({'_id': 'act1'})
        self.assertEqual(sorted(validos), ['mecanica', 'td'])
