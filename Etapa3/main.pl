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
