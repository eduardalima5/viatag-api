
-- V2: Otimiza a consulta do histórico financeiro
-- de uma carteira, ordenado pela data mais recente.

CREATE INDEX idx_wallet_movements_wallet_created_at
ON public.wallet_movements (
    wallet_id,
    created_at DESC
);
