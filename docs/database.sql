CREATE TABLE users (
  id TEXT PRIMARY KEY,
  name TEXT NOT NULL,
  phone TEXT NOT NULL,
  email TEXT NOT NULL UNIQUE,
  password_hash TEXT NOT NULL,
  created_at TEXT NOT NULL
);

CREATE TABLE pickup_requests (
  id TEXT PRIMARY KEY,
  customer_id TEXT NOT NULL,
  status TEXT NOT NULL,
  created_at TEXT NOT NULL,
  pickup_date TEXT NOT NULL,
  address_label TEXT,
  city TEXT,
  postal_code TEXT,
  country TEXT,
  latitude REAL,
  longitude REAL,
  FOREIGN KEY (customer_id) REFERENCES users(id)
);

CREATE TABLE inventory_items (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  request_id TEXT NOT NULL,
  type TEXT NOT NULL,
  quantity INTEGER NOT NULL,
  treatment TEXT NOT NULL,
  notes TEXT,
  FOREIGN KEY (request_id) REFERENCES pickup_requests(id)
);
