--
-- PostgreSQL database dump
--


-- Dumped from database version 18.7
-- Dumped by pg_dump version 18.7

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: public; Type: SCHEMA; Schema: -; Owner: -
--

-- *not* creating schema, since initdb creates it


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: equipos; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.equipos (
    id_equipo integer NOT NULL,
    nombre character varying(100) NOT NULL,
    ciudad character varying(50) NOT NULL,
    anio_fundacion integer
);


--
-- Name: equipos_id_equipo_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.equipos_id_equipo_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: equipos_id_equipo_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.equipos_id_equipo_seq OWNED BY public.equipos.id_equipo;


--
-- Name: estadios; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.estadios (
    id_estadio integer NOT NULL,
    nombre character varying(100) NOT NULL,
    capacidad integer
);


--
-- Name: estadios_id_estadio_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.estadios_id_estadio_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: estadios_id_estadio_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.estadios_id_estadio_seq OWNED BY public.estadios.id_estadio;


--
-- Name: goles; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.goles (
    id_gol integer NOT NULL,
    id_partido integer NOT NULL,
    id_jugador integer NOT NULL,
    minuto integer NOT NULL,
    CONSTRAINT goles_minuto_check CHECK (((minuto >= 1) AND (minuto <= 120)))
);


--
-- Name: goles_id_gol_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.goles_id_gol_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: goles_id_gol_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.goles_id_gol_seq OWNED BY public.goles.id_gol;


--
-- Name: jugadores; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.jugadores (
    id_jugador integer NOT NULL,
    nombre character varying(100) NOT NULL,
    posicion character varying(30),
    dorsal integer,
    id_equipo integer NOT NULL
);


--
-- Name: jugadores_id_jugador_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.jugadores_id_jugador_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: jugadores_id_jugador_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.jugadores_id_jugador_seq OWNED BY public.jugadores.id_jugador;


--
-- Name: partidos; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.partidos (
    id_partido integer NOT NULL,
    fecha date NOT NULL,
    jornada integer,
    id_local integer NOT NULL,
    id_visitante integer NOT NULL,
    id_estadio integer NOT NULL
);


--
-- Name: partidos_id_partido_seq; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.partidos_id_partido_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- Name: partidos_id_partido_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: -
--

ALTER SEQUENCE public.partidos_id_partido_seq OWNED BY public.partidos.id_partido;


--
-- Name: equipos id_equipo; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.equipos ALTER COLUMN id_equipo SET DEFAULT nextval('public.equipos_id_equipo_seq'::regclass);


--
-- Name: estadios id_estadio; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.estadios ALTER COLUMN id_estadio SET DEFAULT nextval('public.estadios_id_estadio_seq'::regclass);


--
-- Name: goles id_gol; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.goles ALTER COLUMN id_gol SET DEFAULT nextval('public.goles_id_gol_seq'::regclass);


--
-- Name: jugadores id_jugador; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.jugadores ALTER COLUMN id_jugador SET DEFAULT nextval('public.jugadores_id_jugador_seq'::regclass);


--
-- Name: partidos id_partido; Type: DEFAULT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.partidos ALTER COLUMN id_partido SET DEFAULT nextval('public.partidos_id_partido_seq'::regclass);


--
-- Name: equipos equipos_nombre_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.equipos
    ADD CONSTRAINT equipos_nombre_key UNIQUE (nombre);


--
-- Name: equipos equipos_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.equipos
    ADD CONSTRAINT equipos_pkey PRIMARY KEY (id_equipo);


--
-- Name: estadios estadios_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.estadios
    ADD CONSTRAINT estadios_pkey PRIMARY KEY (id_estadio);


--
-- Name: goles goles_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.goles
    ADD CONSTRAINT goles_pkey PRIMARY KEY (id_gol);


--
-- Name: jugadores jugadores_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.jugadores
    ADD CONSTRAINT jugadores_pkey PRIMARY KEY (id_jugador);


--
-- Name: partidos partidos_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.partidos
    ADD CONSTRAINT partidos_pkey PRIMARY KEY (id_partido);


--
-- Name: idx_goles_jugador; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_goles_jugador ON public.goles USING btree (id_jugador);


--
-- Name: idx_goles_partido; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_goles_partido ON public.goles USING btree (id_partido);


--
-- Name: idx_jugadores_equipo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_jugadores_equipo ON public.jugadores USING btree (id_equipo);


--
-- Name: idx_partidos_estadio; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_partidos_estadio ON public.partidos USING btree (id_estadio);


--
-- Name: idx_partidos_local; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_partidos_local ON public.partidos USING btree (id_local);


--
-- Name: idx_partidos_visitante; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_partidos_visitante ON public.partidos USING btree (id_visitante);


--
-- Name: goles fk_gol_jugador; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.goles
    ADD CONSTRAINT fk_gol_jugador FOREIGN KEY (id_jugador) REFERENCES public.jugadores(id_jugador) ON DELETE SET NULL;


--
-- Name: goles fk_gol_partido; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.goles
    ADD CONSTRAINT fk_gol_partido FOREIGN KEY (id_partido) REFERENCES public.partidos(id_partido) ON DELETE CASCADE;


--
-- Name: jugadores fk_jugador_equipo; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.jugadores
    ADD CONSTRAINT fk_jugador_equipo FOREIGN KEY (id_equipo) REFERENCES public.equipos(id_equipo) ON DELETE CASCADE;


--
-- Name: partidos fk_partido_estadio; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.partidos
    ADD CONSTRAINT fk_partido_estadio FOREIGN KEY (id_estadio) REFERENCES public.estadios(id_estadio) ON DELETE RESTRICT;


--
-- Name: partidos fk_partido_local; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.partidos
    ADD CONSTRAINT fk_partido_local FOREIGN KEY (id_local) REFERENCES public.equipos(id_equipo) ON DELETE RESTRICT;


--
-- Name: partidos fk_partido_visitante; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.partidos
    ADD CONSTRAINT fk_partido_visitante FOREIGN KEY (id_visitante) REFERENCES public.equipos(id_equipo) ON DELETE RESTRICT;


--
-- PostgreSQL database dump complete
--


