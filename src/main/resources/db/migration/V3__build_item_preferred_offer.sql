alter table build_items add column offer_id bigint references offers(id);

create index ix_build_items_offer on build_items (offer_id);
