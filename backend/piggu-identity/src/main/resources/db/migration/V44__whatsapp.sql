-- WhatsApp ligado a conta (D-206): o numero vem da Meta, so depois que a pessoa manda do
-- proprio WhatsApp o codigo que o app mostrou. Um numero liga a uma conta so.
ALTER TABLE users ADD COLUMN whatsapp VARCHAR(20);
ALTER TABLE users ADD COLUMN whatsapp_code VARCHAR(12);
ALTER TABLE users ADD COLUMN whatsapp_code_expires_at TIMESTAMPTZ;
CREATE UNIQUE INDEX uk_users_whatsapp ON users (whatsapp) WHERE whatsapp IS NOT NULL;
CREATE UNIQUE INDEX uk_users_whatsapp_code ON users (whatsapp_code) WHERE whatsapp_code IS NOT NULL;
