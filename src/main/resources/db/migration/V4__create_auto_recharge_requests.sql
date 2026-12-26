
-- V4: Solicitações de recarga automatica
-- Nenhum credito sera realizado nesta etapa.

CREATE TABLE public.auto_recharge_requests (
    id UUID NOT NULL PRIMARY KEY,

    tag_id UUID NOT NULL
        REFERENCES public.tags(id),

    trigger_movement_id UUID NOT NULL
        REFERENCES public.wallet_movements(id),

    amount NUMERIC(19,2) NOT NULL,

    status VARCHAR(20) NOT NULL,

    created_at TIMESTAMP(6) WITH TIME ZONE
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_auto_recharge_trigger
        UNIQUE (trigger_movement_id),

    CONSTRAINT chk_auto_recharge_amount
        CHECK (amount > 0),

    CONSTRAINT chk_auto_recharge_status
        CHECK (status IN (
            'PENDING',
            'COMPLETED',
            'FAILED'
        ))
);

-- Impede duas solicitacoes pendentes
-- para a mesma TAG ao mesmo tempo.

CREATE UNIQUE INDEX uq_auto_recharge_one_pending_per_tag
ON public.auto_recharge_requests(tag_id)
WHERE status = 'PENDING';
    