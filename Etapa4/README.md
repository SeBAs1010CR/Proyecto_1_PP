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
