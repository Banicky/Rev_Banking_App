CREATE TABLE IF NOT EXISTS customers (
  customer_id UUID NOT NULL PRIMARY KEY DEFAULT gen_random_uuid(),
  first_name VARCHAR(255) NOT NULL,
  last_name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  phone VARCHAR(25),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  password_hash VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS employees (
  employee_id UUID NOT NULL PRIMARY KEY DEFAULT gen_random_uuid(),
  first_name VARCHAR(255) NOT NULL,
  last_name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  password_hash VARCHAR(255) NOT NULL
);

CREATE TYPE account_status AS ENUM ('ACTIVE', 'FROZEN', 'CLOSED');
CREATE TYPE account_type AS ENUM ('CHECKING', 'SAVINGS');

CREATE TABLE IF NOT EXISTS accounts (
  account_id UUID NOT NULL PRIMARY KEY DEFAULT gen_random_uuid(),
  customer_id UUID NOT NULL,
  account_number BIGINT GENERATED ALWAYS AS IDENTITY (START WITH 1000) UNIQUE,
  acc_type account_type NOT NULL,
  balance NUMERIC(19,2) NOT NULL DEFAULT 0.00,
  account_status account_status NOT NULL DEFAULT 'ACTIVE',
  status_changed_by_employee_id UUID,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  closed_at TIMESTAMP,
  CONSTRAINT fk_account_customer
    FOREIGN KEY (customer_id)
    REFERENCES customers(customer_id),

  CONSTRAINT fk_account_employee
    FOREIGN KEY (status_changed_by_employee_id)
    REFERENCES employees(employee_id),

  CONSTRAINT chk_account_type
    CHECK (acc_type IN ('CHECKING', 'SAVINGS')),

  CONSTRAINT chk_account_status
    CHECK (account_status IN ('ACTIVE', 'FROZEN', 'CLOSED')),

  CONSTRAINT chk_account_balance
    CHECK (balance >= 0),

  CONSTRAINT chk_closed_at
    CHECK (
      (account_status = 'CLOSED' AND closed_at IS NOT NULL)
      OR
      (account_status <> 'CLOSED' AND closed_at IS NULL)
    )
);

CREATE TABLE IF NOT EXISTS transactions (
  transaction_id UUID NOT NULL PRIMARY KEY DEFAULT gen_random_uuid(),
  transaction_type VARCHAR(25) NOT NULL,
  amount NUMERIC(19,2) NOT NULL,
  src_account_id UUID,
  dest_account_id UUID,
  src_balance_after NUMERIC(19,2),   
  dest_balance_after NUMERIC(19,2),  
  initiated_by_customer_id UUID,
  initiated_by_employee_id UUID,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_transaction_source
    FOREIGN KEY (src_account_id)
    REFERENCES accounts(account_id),

  CONSTRAINT fk_transaction_destination
    FOREIGN KEY (dest_account_id)
    REFERENCES accounts(account_id),

  CONSTRAINT fk_transaction_customer
    FOREIGN KEY (initiated_by_customer_id)
    REFERENCES customers(customer_id),

  CONSTRAINT fk_transaction_employee
    FOREIGN KEY (initiated_by_employee_id)
    REFERENCES employees(employee_id),

  CONSTRAINT chk_transaction_type
    CHECK (
      transaction_type IN (
        'DEPOSIT',
        'WITHDRAWAL',
        'TRANSFER',
        'WIRE_TRANSFER'
      )
    ),

  CONSTRAINT chk_transaction_amount
    CHECK (amount > 0),

  CONSTRAINT chk_transaction_actor
    CHECK (
      (initiated_by_customer_id IS NOT NULL)::INTEGER +
      (initiated_by_employee_id IS NOT NULL)::INTEGER = 1
    ),

  CONSTRAINT chk_transaction_accounts
    CHECK (
      (transaction_type = 'DEPOSIT'
        AND src_account_id IS NULL
        AND dest_account_id IS NOT NULL)
      OR
      (transaction_type = 'WITHDRAWAL'
        AND src_account_id IS NOT NULL
        AND dest_account_id IS NULL)
      OR
      (transaction_type IN ('TRANSFER', 'WIRE_TRANSFER')
        AND src_account_id IS NOT NULL
        AND dest_account_id IS NOT NULL
        AND src_account_id <> dest_account_id)
    )
);

-- updated_at trigger
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = CURRENT_TIMESTAMP;
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_customers_updated_at ON customers;
CREATE TRIGGER trg_customers_updated_at
  BEFORE UPDATE ON customers
  FOR EACH ROW
  EXECUTE FUNCTION set_updated_at();

DROP TRIGGER IF EXISTS trg_accounts_updated_at ON accounts;
CREATE TRIGGER trg_accounts_updated_at
  BEFORE UPDATE ON accounts
  FOR EACH ROW
  EXECUTE FUNCTION set_updated_at();