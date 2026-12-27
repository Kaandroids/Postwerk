-- Unlimited plan used by self-hosted installs (SELF_HOSTED=true). Unused on the hosted SaaS.
-- -1 = unlimited for every limit; the instance owner pays Gemini directly, so no AI cost cap.
INSERT INTO plans (name, token_limit, automation_limit, email_account_limit, price,
                   api_webhook_enabled, cost_limit_cents, inbound_webhook_limit,
                   marketplace_publish_enabled, created_at, updated_at)
VALUES ('SELF_HOSTED', -1, -1, -1, 0.00, true, -1, -1, true, now(), now())
ON CONFLICT (name) DO NOTHING;
