-- Demo data for local runs. Loaded by Flyway from classpath:db/seed (not used by the tests).
-- ON CONFLICT keeps the script safe to re-run and never overwrites balances changed by the API.

INSERT INTO "timeDeposits" (id, "planType", "openedDate", "lastInterestAppliedDate", balance)
VALUES (1, 'basic', DATE '2024-01-01', NULL, 1234567.00),
       (2, 'student', DATE '2026-09-01', NULL, 10000.00),
       (3, 'premium', DATE '2026-10-01', NULL, 25000.00),
       (4, 'premium', DATE '2026-11-20', NULL, 5000.00),
       (5, 'student', DATE '2024-03-15', NULL, 2500.00),
       (6, 'business', DATE '2024-01-01', NULL, 7500.00)
ON CONFLICT (id) DO NOTHING;

INSERT INTO withdrawals (id, "timeDepositId", amount, "date")
VALUES (1, 1, 500.00, DATE '2024-06-01'),
       (2, 1, 250.00, DATE '2025-01-15'),
       (3, 3, 1000.00, DATE '2026-11-01')
ON CONFLICT (id) DO NOTHING;
