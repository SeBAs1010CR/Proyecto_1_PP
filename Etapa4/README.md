# CEmestre - Etapa 4 (Java)

Integra los resultados de las etapas anteriores y los muestra en una interfaz
gráfica (Swing) que permite ver las combinaciones válidas y rechazadas, ordenarlas
y ver el horario de la combinación seleccionada.

## Estructura de paquetes

```
Etapa4/
├── src/cemestre/
│   ├── datos/        Carga de la salida de Prolog (y, opcional, del catálogo de C)
│   ├── dominio/      Clases del modelo (curso, grupo, combinación, horario)
│   ├── orden/        Criterios de orden intercambiables
│   ├── patrones/     Patrones de diseño (Adapter, Factory, Strategy, etc.)
│   └── gui/          Interfaz gráfica (Swing)
└── datos/            Archivos de entrada de prueba
```

## Compilar y ejecutar

Desde `Etapa4/` (requiere JDK 17 o superior):

```sh
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out cemestre.gui.Principal
```

Para generar el `.jar` ejecutable:

```sh
jar --create --file cemestre.jar --main-class cemestre.gui.Principal -C out .
java -jar cemestre.jar
```

Cuando exista la clase principal, `cemestre.gui.Principal` debe ser la que
contenga `main`.

## Entradas

- Salida de Prolog (`Etapa3/` genera `resultados_etapa3.csv`).
- Opcional: catálogo de C (`output/catalogo_salida.csv`).

Este módulo no genera combinaciones, no valida reglas y no recalcula choques.

## Etapa 4 — Ordenamiento (Strategy) y Consulta (Builder)

Responsabilidad centrada en el ordenamiento desacoplado de combinaciones evaluadas y en la construcción fluida de consultas sobre el CSV exportado por la Etapa 3 (`combinacion;cursos;veredicto;razon`):

- **Patrón Strategy (`cemestre.orden`):**
  - `EstrategiaOrdenCombinacion`: interfaz que define `nombre()`, `comparador()` y `ordenar(List<ResultadoCombinacion>)`.
  - `OrdenPorVeredicto`: prioriza las combinaciones que cumplen (`cumple`) y desempata por ID ascendente.
  - `OrdenPorId`: ordena por identificador de combinación ascendente.
  - `OrdenPorCantidadCursos`: ordena de mayor a menor cantidad de cursos y desempata por ID ascendente.
  - `OrdenPorCantidadCursosAscendente`: ordena de menor a mayor cantidad de cursos y desempata por ID ascendente.
- **Patrón Builder (`cemestre.patrones`):**
  - `ConsultaResultadosBuilder`: configura ruta del CSV, separador, filtro `soloCumplen`, filtro por curso (`filtrarPorCurso`) y estrategia de ordenamiento antes de ejecutar `consultar()`.

### Compilar clases en PowerShell (desde `Etapa4/`)

```powershell
New-Item -ItemType Directory -Force -Path out
$files = Get-ChildItem -Path src -Filter *.java -Recurse \vert{} ForEach-Object {$_.FullName }
javac -encoding UTF-8 -d out $files