-- BM25 full-text on the stored generated document column.
CREATE INDEX vehicles_bm25
    ON vehicles
    USING bm25 (search_document)
    WITH (text_config='english', k1=1.2, b=0.75);

-- Semantic similarity.
CREATE INDEX vehicles_embedding_diskann
    ON vehicles
    USING diskann (embedding vector_cosine_ops)
    WITH (storage_layout = 'memory_optimized', num_neighbors = 50, search_list_size = 100);

-- Filter paths.
CREATE INDEX vehicles_make_model_year ON vehicles(make, model, year);
CREATE INDEX vehicles_type_year       ON vehicles(vehicle_type, year);
CREATE INDEX vehicles_mileage         ON vehicles(mileage);
CREATE INDEX vehicles_dealer          ON vehicles(dealer_id);

-- Partial indexes for 70/30 split.
CREATE INDEX vehicles_new_year  ON vehicles(year) WHERE vehicle_type = 'NEW';
CREATE INDEX vehicles_used_year ON vehicles(year) WHERE vehicle_type IN ('USED','CERTIFIED_USED');

-- Cheap append-only scans / JSON attributes.
CREATE INDEX vehicles_created_brin ON vehicles USING brin(created_at);
CREATE INDEX vehicles_attrs_gin    ON vehicles USING gin(attributes jsonb_path_ops);

-- Pricing.
CREATE INDEX pricing_vehicle      ON pricing(vehicle_id);
CREATE INDEX pricing_net_price    ON pricing(net_price);
CREATE INDEX pricing_effective_gist ON pricing USING gist(effective);

-- Options.
CREATE INDEX vehicle_options_category ON vehicle_options(category);
CREATE INDEX voa_option ON vehicle_option_assignments(option_id);

-- Media.
CREATE INDEX vehicle_media_vehicle ON vehicle_media(vehicle_id, sequence_number);

-- Dealers.
CREATE INDEX dealers_state_region ON dealers(state, region);
