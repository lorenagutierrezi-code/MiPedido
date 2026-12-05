# Cómo trabajamos en MiPedido

## Ramas

- `main`: versión entregable. Solo recibe merges desde `develop` por pull request.
- `develop`: integración del equipo.
- `feature/<rol>-<tema>`: una rama por issue, por ejemplo `feature/movil-carrito` o `test/web-productos`.

## Commits

Mensajes en español, en imperativo y con prefijo:

| Prefijo | Uso |
| --- | --- |
| `feat:` | funcionalidad nueva |
| `fix:` | corrección de un defecto |
| `test:` | pruebas nuevas o corregidas |
| `docs:` | documentación, UML, informes |
| `refactor:` | cambio interno sin cambiar comportamiento |
| `ci:` | workflow, SonarCloud, configuración de calidad |

Ejemplo: `test: agrega casos CP-PED-04 a CP-PED-07 de pedidos inválidos (#12)`. Incluir el número del issue cierra el seguimiento en el tablero.

Cada integrante hace commits pequeños y frecuentes **con su propia cuenta**: el balance de commits del equipo es parte de la evaluación.

## Pull requests

1. Abrir el PR hacia `develop` y enlazar el issue (`Closes #12`).
2. El workflow **Calidad** debe quedar en verde (pruebas, cobertura ≥ 70 %).
3. Otro integrante revisa y aprueba. Rotar revisores para que todos revisen.
4. Merge con *Squash and merge* solo si el PR es de una sola persona; si no, *Create a merge commit* para conservar los commits de cada autor.

## Pruebas del backend

```powershell
venv\Scripts\Activate.ps1
python -m pip install -r requirements-dev.txt
python -m pytest                 # pruebas + cobertura (htmlcov/index.html)
python -m pytest -m api          # solo pruebas de la API
python -m pytest tests/test_api_pedidos.py -k estado
flake8                           # estilo
radon cc pedidos -a -s           # complejidad
```

Las pruebas con `pytest.skip("PENDIENTE (integrante …)")` son casos ya diseñados en `docs/calidad/plan-de-pruebas-iso29119.md` que le tocan a cada integrante: quita el `skip`, escribe el cuerpo siguiendo los ejemplos resueltos del mismo archivo y haz commit.

## Documentación

- UML en `docs/uml/*.puml` (PlantUML). Se ven con la extensión *PlantUML* de VS Code o en <https://www.plantuml.com/plantuml>.
- Calidad: `docs/calidad/` (plan de pruebas, informe de métricas, evidencias ISO).
- Gestión: `docs/gestion/` (backlog del tablero).
