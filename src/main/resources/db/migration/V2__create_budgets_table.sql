-- Criação da tabela de orçamentos por categoria
CREATE TABLE IF NOT EXISTS budgets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category VARCHAR(100) NOT NULL UNIQUE,
    monthly_limit DECIMAL(15, 2) NOT NULL,
    current_spent DECIMAL(15, 2) DEFAULT 0.00,
    alert_threshold DECIMAL(5, 2) DEFAULT 0.80,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Índice para busca por categoria
CREATE INDEX idx_budgets_category ON budgets(category);

-- Inserir alguns orçamentos padrão para testes
INSERT INTO budgets (category, monthly_limit, alert_threshold) VALUES
    ('ALIMENTACAO', 1500.00, 0.80),
    ('TRANSPORTE', 800.00, 0.80),
    ('LAZER', 500.00, 0.80),
    ('MORADIA', 2000.00, 0.90),
    ('SAUDE', 600.00, 0.80),
    ('EDUCACAO', 700.00, 0.80),
    ('OUTROS', 1000.00, 0.80)
ON CONFLICT (category) DO NOTHING;
