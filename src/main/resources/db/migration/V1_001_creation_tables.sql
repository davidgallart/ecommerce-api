CREATE TABLE users (
                       id uuid primary key,
                       email varchar(255) not null unique,
                       password_hash varchar(255) not null,
                       role varchar(50) not null check (role in ('CUSTOMER', 'ADMIN')),
                       first_name varchar(100) not null,
                       last_name varchar(100) not null,
                       created_at timestamp not null default now()
);
CREATE TABLE categories (
                            id serial primary key,
                            name varchar(255) not null unique,
                            slug varchar(255) not null unique,
                            description varchar(500),
                            active boolean not null default true
);
CREATE TABLE products (
                          id uuid primary key,
                          name varchar(255) not null,
                          slug varchar(255) not null unique,
                          description varchar(1000),
                          price numeric(10,2) not null,
                          currency varchar(10) not null,
                          stock integer not null default 0,
                          sku varchar(100) not null unique,
                          active boolean not null default true,
                          category_id integer not null,
                          created_at timestamp not null default now(),
                          updated_at timestamp not null default now(),

                          constraint fk_product_category
                              foreign key (category_id)
                                  references categories(id)
);
CREATE TABLE carts (
                       id uuid primary key,
                       user_id uuid not null,
                       created_at timestamp not null default now(),
                       updated_at timestamp  default now(),

                       constraint fk_cart_user
                           foreign key (user_id)
                               references users(id)
);

CREATE TABLE cart_items (
                            cart_id uuid not null,
                            product_id uuid not null,
                            quantity integer not null,

                            constraint pk_cart_item
                                primary key (cart_id, product_id),

                            constraint fk_cart_item_cart
                                foreign key (cart_id)
                                    references carts(id)
                                    on delete cascade,

                            constraint fk_cart_item_product
                                foreign key (product_id)
                                    references products(id)
);


CREATE TABLE addresses (
                           id uuid primary key,
                           user_id uuid not null,
                           full_name varchar(255) not null,
                           street varchar(255) not null,
                           city varchar(100) not null,
                           postal_code varchar(20) not null,
                           country varchar(100) not null,
                           phone varchar(20),
                           is_default boolean not null default false,

                           constraint fk_address_user
                               foreign key (user_id)
                                   references users(id)
);

CREATE TABLE orders (
                        id uuid primary key,
                        user_id uuid not null,
                        status varchar(50) not null,
                        total_amount numeric(10,2) not null,
                        currency varchar(10) not null,
                        shipping_address_snapshot jsonb not null,
                        created_at timestamp not null default now(),
                        updated_at timestamp not null default now(),

                        constraint fk_order_user
                            foreign key (user_id)
                                references users(id)
);

CREATE TABLE order_items (
                             id uuid primary key,
                             order_id uuid not null,
                             product_id uuid not null,
                             product_name_snapshot varchar(255) not null,
                             unit_price numeric(10,2) not null,
                             quantity integer not null,
                             line_total numeric(10,2) not null,

                             constraint fk_order_item_order
                                 foreign key (order_id)
                                     references orders(id)
                                     on delete cascade
);

CREATE TABLE payments (
                          id uuid primary key,
                          order_id uuid not null,
                          method varchar(50) not null,
                          status varchar(50) not null,
                          amount numeric(10,2) not null,
                          created_at timestamp not null default now(),

                          constraint fk_payment_order
                              foreign key (order_id)
                                  references orders(id)
);