create table shipment_status_history(

    id bigint auto_increment,
    shipment_id bigint not null,
    status varchar(30) not null,
    changed_by int not null,
    changed_at datetime(6) not null,

    primary key(id),
    constraint fk_status_history_shipment
        FOREIGN KEY (shipment_id) REFERENCES shipments (id),
        INDEX idx_status_history_timeline (shipment_id,changed_at,id)

);