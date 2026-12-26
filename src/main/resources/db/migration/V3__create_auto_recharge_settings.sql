
-- V3: Configuracoes de recarga automatica.
-- Ainda nao realiza pagamentos.

CREATE TABLE public.auto_recharge_settings (
    id UUID NOT NULL,
    tag_id UUID NOT NULL,
    enabled BOOLEAN NOT NULL,
    threshold NUMERIC(19,2) NOT NULL,
    recharge_amount NUMERIC(19,2) NOT NULL,

    CONSTRAINT auto_recharge_settings_pkey
        PRIMARY KEY (id),

    CONSTRAINT auto_recharge_settings_tag_key
        UNIQUE (tag_id),

    CONSTRAINT auto_recharge_settings_tag_fkey
        FOREIGN KEY (tag_id)
        REFERENCES public.tags (id),

    CONSTRAINT auto_recharge_threshold_nonnegative
        CHECK (threshold >= 0),

    CONSTRAINT auto_recharge_amount_positive
        CHECK (recharge_amount > 0)
);
