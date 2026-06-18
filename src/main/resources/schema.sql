--------------------------------------------------
-- テーブル削除
--------------------------------------------------
DROP TABLE IF EXISTS ng_keywords;
DROP TABLE IF EXISTS login_history;
DROP TABLE IF EXISTS item_images;
DROP TABLE IF EXISTS messages;
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS applications;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

--------------------------------------------------
-- users（社員）
--------------------------------------------------
CREATE TABLE users
(
  user_id SERIAL PRIMARY KEY,
  name VARCHAR NOT NULL,
  email VARCHAR NOT NULL,
  password VARCHAR(255) NOT NULL,
  role VARCHAR NOT NULL,
  department VARCHAR,
  status VARCHAR NOT NULL,
  created_at TIMESTAMP NOT NULL,
  icon_url VARCHAR,
  temporary_password boolean DEFAULT false,
  password_updated_at timestamp DEFAULT CURRENT_TIMESTAMP
);

--------------------------------------------------
-- categories（カテゴリ）
--------------------------------------------------
CREATE TABLE categories
(
  category_id SERIAL PRIMARY KEY,
  name VARCHAR NOT NULL
);

--------------------------------------------------
-- items（物品）
--------------------------------------------------
CREATE TABLE items
(
  item_id SERIAL PRIMARY KEY,
  user_id INTEGER NOT NULL,
  name VARCHAR NOT NULL,
  description VARCHAR,
  condition VARCHAR NOT NULL,
  price NUMERIC(8,2),
  type VARCHAR NOT NULL,
  status VARCHAR NOT NULL,
  category_id INTEGER NOT NULL,
  deadline DATE NOT NULL,
  created_at TIMESTAMP NOT NULL
);

--------------------------------------------------
-- item_images（画像）
--------------------------------------------------
CREATE TABLE item_images
(
  image_id SERIAL PRIMARY KEY,
  item_id INTEGER NOT NULL,
  image_url VARCHAR NOT NULL
);

--------------------------------------------------
-- applications（応募）
--------------------------------------------------
CREATE TABLE applications
(
  application_id SERIAL PRIMARY KEY,
  item_id INTEGER NOT NULL,
  user_id INTEGER NOT NULL,
  bid_price NUMERIC(8,2),
  status VARCHAR NOT NULL,
  created_at TIMESTAMP NOT NULL
);

--------------------------------------------------
-- transactions（取引）
--------------------------------------------------
CREATE TABLE transactions
(
  transaction_id SERIAL PRIMARY KEY,
  item_id INTEGER NOT NULL,
  seller_id INTEGER NOT NULL,
  buyer_id INTEGER NOT NULL,
  status VARCHAR NOT NULL,
  completed_at TIMESTAMP
);

--------------------------------------------------
-- messages（メッセージ）
--------------------------------------------------
CREATE TABLE messages
(
  message_id SERIAL PRIMARY KEY,
  sender_id INTEGER NOT NULL,
  receiver_id INTEGER NOT NULL,
  item_id INTEGER,
  content VARCHAR NOT NULL,
  created_at TIMESTAMP NOT NULL
);

--------------------------------------------------
-- login_history（ログイン履歴）
--------------------------------------------------
CREATE TABLE login_history
(
  id SERIAL PRIMARY KEY,
  user_id INTEGER NOT NULL,
  login_at TIMESTAMP NOT NULL
);

--------------------------------------------------
-- ng_keywords（NGワード）
--------------------------------------------------
CREATE TABLE ng_keywords
(
  keyword_id SERIAL PRIMARY KEY,
  keyword VARCHAR NOT NULL,
  type VARCHAR NOT NULL,
  status VARCHAR NOT NULL,
  created_at TIMESTAMP NOT NULL
);

--------------------------------------------------
-- 外部キー制約
--------------------------------------------------
ALTER TABLE items
  ADD FOREIGN KEY (user_id) REFERENCES users(user_id);

ALTER TABLE items
  ADD FOREIGN KEY (category_id) REFERENCES categories(category_id);

ALTER TABLE item_images
  ADD FOREIGN KEY (item_id) REFERENCES items(item_id);

ALTER TABLE applications
  ADD FOREIGN KEY (item_id) REFERENCES items(item_id);

ALTER TABLE applications
  ADD FOREIGN KEY (user_id) REFERENCES users(user_id);

ALTER TABLE transactions
  ADD FOREIGN KEY (item_id) REFERENCES items(item_id);

ALTER TABLE transactions
  ADD FOREIGN KEY (seller_id) REFERENCES users(user_id);

ALTER TABLE transactions
  ADD FOREIGN KEY (buyer_id) REFERENCES users(user_id);

ALTER TABLE messages
  ADD FOREIGN KEY (sender_id) REFERENCES users(user_id);

ALTER TABLE messages
  ADD FOREIGN KEY (receiver_id) REFERENCES users(user_id);

ALTER TABLE messages
  ADD FOREIGN KEY (item_id) REFERENCES items(item_id);

ALTER TABLE login_history
  ADD FOREIGN KEY (user_id) REFERENCES users(user_id);
