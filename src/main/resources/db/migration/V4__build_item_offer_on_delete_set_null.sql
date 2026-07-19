alter table build_items drop constraint if exists build_items_offer_id_fkey;

alter table build_items
    add constraint build_items_offer_id_fkey
        foreign key (offer_id) references offers (id) on delete set null;
