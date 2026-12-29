CREATE TABLE public.ai_models (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    provider character varying(20) NOT NULL,
    model_name character varying(200) NOT NULL,
    created_at timestamp(6) with time zone,
    CONSTRAINT ai_models_provider_check CHECK (provider::text = ANY (ARRAY['openai','ollama']::text[])),
    CONSTRAINT uk_ai_models_provider_model_name UNIQUE (provider, model_name)
);

-- Which model each AI feature uses: at most one row per feature.
CREATE TABLE public.ai_model_assignments (
    feature character varying(30) PRIMARY KEY,
    model_id uuid NOT NULL,
    updated_at timestamp(6) with time zone,
    CONSTRAINT ai_model_assignments_feature_check CHECK (feature::text = ANY (ARRAY['SUMMARIZE','CHAT']::text[])),
    CONSTRAINT fk_ai_model_assignments_model FOREIGN KEY (model_id)
        REFERENCES public.ai_models(id) ON DELETE RESTRICT ON UPDATE CASCADE
);
