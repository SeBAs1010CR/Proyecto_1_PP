<<<<<<< HEAD
:- consult('src/carga').
:- use_module('src/politicas').
:- use_module('src/recorrido').
:- use_module('src/exportador').

% Lee ../output/combinaciones.csv (formato de Etapa 2: cursos;creditos_totales;carreras)
% y registra recorrido:combinacion(Id, Cursos) con el grupo real de cada curso.
cargar_combinaciones_etapa2(Ruta) :-
    retractall(recorrido:combinacion(_, _)),
    leer_lineas(Ruta, [_Encabezado | Filas]),
    foldl(registrar_fila_etapa2, Filas, 1, _).

registrar_fila_etapa2(Linea, Id, SiguienteId) :-
    split_string(Linea, ";", "", [CursosCol | _]),
    split_string(CursosCol, ",", " ", ParesS),
    findall(
        curso(Codigo, Grupo, Creditos, Area, Carrera),
        (
            member(ParS, ParesS),
            split_string(ParS, "-", "", [CodS, GrupoGS]),
            sub_string(GrupoGS, 1, _, 0, GrupoNumS),
            atom_string(Codigo, CodS),
            number_string(Grupo, GrupoNumS),
            curso(Codigo, Creditos, Carrera, Area)
        ),
        Cursos
    ),
    assertz(recorrido:combinacion(Id, Cursos)),
    SiguienteId is Id + 1.

main :-
    (   exists_directory('output') -> true ; make_directory('output') ),
    cargar_catalogo('../output/catalogo_salida.csv'),
    cargar_combinaciones_etapa2('../output/combinaciones.csv'),
    cargar_politicas('data/politicas.pl'),
    exportar_resultados('output/resultados_etapa3.csv', Total),
    format('Exportadas ~w combinaciones.~n', [Total]).
=======
% ========================================================
% PUNTO DE ENTRADA: Etapa 3 (Prolog)
% Descripción: integra la carga de datos (Persona 1), la evaluación por
%              backtracking (Persona 3) y la exportación del veredicto.
%
% Uso desde Etapa3/:
%   ?- [main].
%   ?- ejecutar('../output/catalogo_salida.csv',
%               '../output/combinaciones.csv',
%               '../output/resultados_etapa3.csv', Total).
% ========================================================

:- use_module(src/carga).
:- use_module(src/exportador).

% ejecutar(+Catalogo, +Combinaciones, +Salida, -Total)
%
% Carga el catálogo de C y las combinaciones de Racket, evalúa cada una
% contra las políticas y escribe el resultado en Salida.
ejecutar(Catalogo, Combinaciones, Salida, Total) :-
    cargar_catalogo(Catalogo),
    cargar_combinaciones(Combinaciones),
    exportar_resultados(Salida, Total).
>>>>>>> origin/etapa4-rol1
