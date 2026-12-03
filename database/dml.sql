INSERT INTO public.equipos (id_equipo, nombre, ciudad, anio_fundacion) VALUES
(1, 'Tiburones de Cartagena', 'Cartagena', 1998),
(2, 'Halcones de Barranquilla', 'Barranquilla', 2003),
(3, 'Leones de Medellin', 'Medellin', 1995),
(4, 'Aguilas de Cali', 'Cali', 2001),
(5, 'Jaguares de Bogota', 'Bogota', 1990),
(6, 'Delfines de Santa Marta', 'Santa Marta', 2010);

INSERT INTO public.estadios (id_estadio, nombre, capacidad) VALUES
(1, 'Estadio Heroes del Caribe', 25000),
(2, 'Estadio Metropolitano Norte', 40000),
(3, 'Estadio Central Andino', 35000);

INSERT INTO public.jugadores (id_jugador, nombre, posicion, dorsal, id_equipo) VALUES
(1, 'Carlos Mendoza', 'Delantero', 9, 1),
(2, 'Luis Perez', 'Mediocampista', 8, 1),
(3, 'Andres Rojas', 'Portero', 1, 1),
(4, 'Jorge Diaz', 'Delantero', 11, 2),
(5, 'Miguel Torres', 'Defensa', 4, 2),
(6, 'David Castro', 'Mediocampista', 10, 2),
(7, 'Felipe Gomez', 'Delantero', 7, 3),
(8, 'Sergio Vargas', 'Defensa', 3, 3),
(9, 'Nicolas Ruiz', 'Portero', 12, 3),
(10, 'Camilo Herrera', 'Delantero', 9, 4),
(11, 'Daniel Ortiz', 'Mediocampista', 6, 4),
(12, 'Julian Cardenas', 'Defensa', 5, 4),
(13, 'Mateo Salazar', 'Delantero', 10, 5),
(14, 'Santiago Mora', 'Mediocampista', 8, 5),
(15, 'Esteban Rios', 'Portero', 1, 5),
(16, 'Tomas Guerrero', 'Delantero', 11, 6),
(17, 'Samuel Pardo', 'Defensa', 2, 6),
(18, 'Ricardo Navarro', 'Mediocampista', 7, 6);

INSERT INTO public.partidos (id_partido, fecha, jornada, id_local, id_visitante, id_estadio) VALUES
(1, '2026-03-01', 1, 1, 2, 1),
(2, '2026-03-01', 1, 3, 4, 2),
(3, '2026-03-02', 1, 5, 6, 3),
(4, '2026-03-08', 2, 2, 3, 2),
(5, '2026-03-08', 2, 4, 5, 3),
(6, '2026-03-09', 2, 6, 1, 1),
(7, '2026-03-15', 3, 1, 3, 1),
(8, '2026-03-15', 3, 2, 5, 2),
(9, '2026-03-16', 3, 4, 6, 3);

INSERT INTO public.goles (id_partido, id_jugador, minuto) VALUES
(1, 1, 15), (1, 4, 40), (1, 1, 78),
(2, 7, 22), (2, 10, 55),
(3, 13, 10), (3, 13, 67), (3, 13, 88),
(4, 4, 30), (4, 7, 51), (4, 7, 85),
(5, 10, 12), (5, 14, 60),
(6, 16, 5), (6, 2, 44), (6, 1, 70),
(7, 1, 33), (7, 7, 90),
(8, 6, 25), (8, 13, 48), (8, 13, 82),
(9, 10, 18), (9, 10, 74), (9, 18, 61);

SELECT setval('public.equipos_id_equipo_seq', (SELECT MAX(id_equipo) FROM public.equipos));
SELECT setval('public.estadios_id_estadio_seq', (SELECT MAX(id_estadio) FROM public.estadios));
SELECT setval('public.jugadores_id_jugador_seq', (SELECT MAX(id_jugador) FROM public.jugadores));
SELECT setval('public.partidos_id_partido_seq', (SELECT MAX(id_partido) FROM public.partidos));