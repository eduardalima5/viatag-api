-- ViaTag - V1: esquema inicial PostgreSQL.
-- Fonte: pg_dump --schema-only do banco local (PostgreSQL 17.12).
-- Importante: este script roda em bancos NOVOS e vazios.
-- No banco ja existente, use baseline da versao 1 para NAO executar esta V1 novamente.
-- Nao inserir DROP TABLE, TRUNCATE, nem inserts com dados reais nesta migration.

CREATE TABLE public.vehicles (
    id uuid NOT NULL,
    brand character varying(60) NOT NULL,
    model character varying(60) NOT NULL,
    plate character varying(7) NOT NULL
);

CREATE TABLE public.tags (
    id uuid NOT NULL,
    code character varying(30) NOT NULL,
    status character varying(20) NOT NULL,
    vehicle_id uuid NOT NULL,
    CONSTRAINT tags_status_check CHECK (((status)::text = ANY ((ARRAY['INACTIVE'::character varying, 'ACTIVE'::character varying, 'BLOCKED'::character varying])::text[])))
);

CREATE TABLE public.wallets (
    id uuid NOT NULL,
    balance numeric(19,2) NOT NULL,
    tag_id uuid NOT NULL
);

CREATE TABLE public.wallet_movements (
    id uuid NOT NULL,
    amount numeric(19,2) NOT NULL,
    balance_after numeric(19,2) NOT NULL,
    created_at timestamp(6) with time zone NOT NULL,
    external_reference character varying(120) NOT NULL,
    location character varying(120),
    type character varying(20) NOT NULL,
    wallet_id uuid NOT NULL,
    CONSTRAINT wallet_movements_type_check CHECK (((type)::text = ANY ((ARRAY['RECHARGE'::character varying, 'TOLL'::character varying])::text[])))
);

ALTER TABLE ONLY public.tags
    ADD CONSTRAINT tags_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.wallets
    ADD CONSTRAINT uk4k50sifwm8cp1o0qt49s71utn UNIQUE (tag_id);

ALTER TABLE ONLY public.wallet_movements
    ADD CONSTRAINT uk91c3tyhe5p9kf5l4i029ohqt7 UNIQUE (external_reference);

ALTER TABLE ONLY public.tags
    ADD CONSTRAINT ukkqj1fpdc80re3khmehn6go0py UNIQUE (vehicle_id);

ALTER TABLE ONLY public.vehicles
    ADD CONSTRAINT uklle7kf4cbmwh6twthj1tik9us UNIQUE (plate);

ALTER TABLE ONLY public.tags
    ADD CONSTRAINT ukq0q5o4ppg2q1a1gewr2i2cljb UNIQUE (code);

ALTER TABLE ONLY public.vehicles
    ADD CONSTRAINT vehicles_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.wallet_movements
    ADD CONSTRAINT wallet_movements_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.wallets
    ADD CONSTRAINT wallets_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.tags
    ADD CONSTRAINT fk16g9tw60gsfujbj80rwbpgsot FOREIGN KEY (vehicle_id) REFERENCES public.vehicles(id);

ALTER TABLE ONLY public.wallets
    ADD CONSTRAINT fkfokf97t7mk7locj234sw9ebwk FOREIGN KEY (tag_id) REFERENCES public.tags(id);

ALTER TABLE ONLY public.wallet_movements
    ADD CONSTRAINT fkn2n3d9g4kuoh0d03jr8ghwets FOREIGN KEY (wallet_id) REFERENCES public.wallets(id);

x