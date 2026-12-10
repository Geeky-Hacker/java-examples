create table if not exists orders (
    id uuid primary key,
    sku varchar(100) not null,
    status varchar(20) not null default 'PLACED'
);

create table if not exists shipments (
    order_id uuid primary key,
    status varchar(20) not null
);
