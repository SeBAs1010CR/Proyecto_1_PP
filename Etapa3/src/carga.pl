% ========================================================
% MÓDULO: Carga de datos (carga.pl)
% Autor: Persona 1 (Gestión y preparación de datos)
% Descripción: Lee el catálogo que exporta C y las combinaciones que exporta
%              Racket, y registra cada combinación como
%              recorrido:combinacion(Id, Cursos), que es el contrato del
%              recorrido por backtracking.
% ========================================================

:- module(carga, [cargar_catalogo/1, cargar_combinaciones/1]).

:- use_module(recorrido).

% Catálogo de C, un hecho por curso (el primer registro de cada código).
:- dynamic catalogo_curso/4.

% cargar_catalogo(+Ruta)
%
% Lee output/catalogo_salida.csv. Columnas usadas (0-based):
%   0 codigo, 2 creditos, 11 carrera, 12 area.
% La carrera se normaliza sin acentos para coincidir con politicas.pl.
cargar_catalogo(Ruta) :-
    retractall(catalogo_curso(_, _, _, _)),
    leer_lineas(Ruta, [_Encabezado | Datos]),
    maplist(registrar_curso, Datos).

registrar_curso(Linea) :-
    split_string(Linea, ";", "", Campos),
    (   Campos = [Codigo, _Nombre, CreditosS, _Grupo, _Tipo, _Profesor,
                  _Horarios, _Requisitos, _Correquisitos, _Choca,
                  _PuedeMatricular, Carrera, Area]
    ->  number_string(Creditos, CreditosS),
        atom_string(CodigoA, Codigo),
        (   catalogo_curso(CodigoA, _, _, _)
        ->  true
        ;   normalizar(Carrera, CarreraA),
            atom_string(AreaA, Area),
            assertz(catalogo_curso(CodigoA, Creditos, CarreraA, AreaA))
        )
    ;   throw(error(formato_catalogo(Linea), _))
    ).

% cargar_combinaciones(+Ruta)
%
% Lee output/combinaciones.csv (salida de Racket):
%   cursos;creditos_totales;carreras
% donde cursos = "CODIGO-Gn|CODIGO-Gn|...". La primera línea (encabezado)
% se ignora. Cada línea se convierte en recorrido:combinacion(Id, Cursos),
% con Id desde 1 y Cursos = [curso(Codigo, Grupo, Creditos, Area, Carrera)].
% Requiere haber cargado antes el catálogo con cargar_catalogo/1.
cargar_combinaciones(Ruta) :-
    retractall(recorrido:combinacion(_, _)),
    leer_lineas(Ruta, Lineas),
    exclude(es_encabezado, Lineas, Datos),
    foldl(registrar_combinacion, Datos, 1, _).

es_encabezado(Linea) :-
    sub_string(Linea, 0, _, _, "cursos;").

registrar_combinacion(Linea, Id, Siguiente) :-
    split_string(Linea, ";", "", [CursosS | _]),
    split_string(CursosS, "|", " ", Pares),
    maplist(par_a_curso(Id), Pares, Cursos),
    assertz(recorrido:combinacion(Id, Cursos)),
    Siguiente is Id + 1.

% par_a_curso(+Id, +Par, -Curso)
%
% Par = "CE1103-G1". Busca el curso en el catálogo y arma el término que
% espera politicas.pl. Si el código no existe en el catálogo, falla con
% un error que indica la combinación.
par_a_curso(Id, Par, curso(Codigo, Grupo, Creditos, Area, Carrera)) :-
    split_string(Par, "-", " ", [CodigoS, GrupoS]),
    sub_string(GrupoS, 1, _, 0, NumeroS),
    number_string(Grupo, NumeroS),
    atom_string(Codigo, CodigoS),
    (   catalogo_curso(Codigo, Creditos, Carrera, Area)
    ->  true
    ;   throw(error(curso_desconocido(Codigo, Id), _))
    ).

% leer_lineas(+Ruta, -Lineas)
%
% Devuelve las líneas no vacías como strings, sin espacios ni retornos de
% carro en los extremos. Usa UTF-8 para los acentos del catálogo.
leer_lineas(Ruta, Lineas) :-
    read_file_to_string(Ruta, Texto, [encoding(utf8)]),
    split_string(Texto, "\n", "\r ", Crudas),
    exclude(==(""), Crudas, Lineas).

% normalizar(+Texto, -Atomo)
%
% Quita acentos y ñ/ü del texto para que la carrera coincida con los
% valores de politicas.pl (ej.: "Ingeniería" -> 'Ingenieria').
normalizar(Texto, Atomo) :-
    string_codes(Texto, Codigos),
    maplist(sin_acento, Codigos, Limpios),
    atom_codes(Atomo, Limpios).

sin_acento(C, S) :- acento(C, S), !.
sin_acento(C, C).

acento(0'á, 0'a). acento(0'é, 0'e). acento(0'í, 0'i).
acento(0'ó, 0'o). acento(0'ú, 0'u). acento(0'ü, 0'u).
acento(0'ñ, 0'n). acento(0'Á, 0'A). acento(0'É, 0'E).
acento(0'Í, 0'I). acento(0'Ó, 0'O). acento(0'Ú, 0'U).
acento(0'Ñ, 0'N). acento(0'Ü, 0'U).
