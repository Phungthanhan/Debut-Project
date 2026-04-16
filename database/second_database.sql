--
-- PostgreSQL database dump
--

\restrict 1f2YudSB4A6Qe2MJ5JagcyoTc7BJKyvMOsFvquSOCitOLenLao6RqJ0ifxkFIuH

-- Dumped from database version 18.1
-- Dumped by pg_dump version 18.1

-- Started on 2026-01-16 20:54:26

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 228 (class 1259 OID 16456)
-- Name: audit_logs; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.audit_logs (
    id bigint NOT NULL,
    actor_user_id bigint,
    entity_type character varying,
    entity_id bigint,
    action character varying,
    before_data jsonb,
    after_data jsonb,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.audit_logs OWNER TO postgres;

--
-- TOC entry 227 (class 1259 OID 16455)
-- Name: audit_logs_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.audit_logs_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.audit_logs_id_seq OWNER TO postgres;

--
-- TOC entry 5964 (class 0 OID 0)
-- Dependencies: 227
-- Name: audit_logs_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.audit_logs_id_seq OWNED BY public.audit_logs.id;


--
-- TOC entry 254 (class 1259 OID 16642)
-- Name: class_change_logs; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.class_change_logs (
    id bigint NOT NULL,
    class_id bigint,
    actor_user_id bigint,
    change_type character varying,
    reason character varying,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.class_change_logs OWNER TO postgres;

--
-- TOC entry 253 (class 1259 OID 16641)
-- Name: class_change_logs_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.class_change_logs_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.class_change_logs_id_seq OWNER TO postgres;

--
-- TOC entry 5965 (class 0 OID 0)
-- Dependencies: 253
-- Name: class_change_logs_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.class_change_logs_id_seq OWNED BY public.class_change_logs.id;


--
-- TOC entry 292 (class 1259 OID 16877)
-- Name: class_feedback_answers; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.class_feedback_answers (
    id bigint NOT NULL,
    class_feedback_id bigint,
    question_id bigint,
    rating_value integer,
    text_value text
);


ALTER TABLE public.class_feedback_answers OWNER TO postgres;

--
-- TOC entry 291 (class 1259 OID 16876)
-- Name: class_feedback_answers_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.class_feedback_answers_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.class_feedback_answers_id_seq OWNER TO postgres;

--
-- TOC entry 5966 (class 0 OID 0)
-- Dependencies: 291
-- Name: class_feedback_answers_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.class_feedback_answers_id_seq OWNED BY public.class_feedback_answers.id;


--
-- TOC entry 286 (class 1259 OID 16841)
-- Name: class_feedbacks; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.class_feedbacks (
    id bigint NOT NULL,
    class_id bigint,
    schedule_id bigint,
    student_id bigint,
    feedback_form_id bigint,
    feedback_form_version integer,
    rating integer,
    comment character varying,
    submitted_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.class_feedbacks OWNER TO postgres;

--
-- TOC entry 285 (class 1259 OID 16840)
-- Name: class_feedbacks_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.class_feedbacks_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.class_feedbacks_id_seq OWNER TO postgres;

--
-- TOC entry 5967 (class 0 OID 0)
-- Dependencies: 285
-- Name: class_feedbacks_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.class_feedbacks_id_seq OWNED BY public.class_feedbacks.id;


--
-- TOC entry 248 (class 1259 OID 16599)
-- Name: class_participations; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.class_participations (
    id bigint NOT NULL,
    class_id bigint,
    student_id bigint,
    status character varying,
    change_count integer DEFAULT 0,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT class_participations_status_check CHECK (((status)::text = ANY ((ARRAY['registered'::character varying, 'studying'::character varying, 'completed'::character varying, 'cancelled'::character varying])::text[])))
);


ALTER TABLE public.class_participations OWNER TO postgres;

--
-- TOC entry 247 (class 1259 OID 16598)
-- Name: class_participations_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.class_participations_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.class_participations_id_seq OWNER TO postgres;

--
-- TOC entry 5968 (class 0 OID 0)
-- Dependencies: 247
-- Name: class_participations_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.class_participations_id_seq OWNED BY public.class_participations.id;


--
-- TOC entry 246 (class 1259 OID 16586)
-- Name: class_schedules; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.class_schedules (
    id bigint NOT NULL,
    class_id bigint,
    start_time timestamp with time zone,
    end_time timestamp with time zone,
    recap_content text,
    recap_attachments jsonb,
    recap_sent_at timestamp with time zone,
    is_completed boolean DEFAULT false,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.class_schedules OWNER TO postgres;

--
-- TOC entry 245 (class 1259 OID 16585)
-- Name: class_schedules_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.class_schedules_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.class_schedules_id_seq OWNER TO postgres;

--
-- TOC entry 5969 (class 0 OID 0)
-- Dependencies: 245
-- Name: class_schedules_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.class_schedules_id_seq OWNED BY public.class_schedules.id;


--
-- TOC entry 240 (class 1259 OID 16543)
-- Name: class_types; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.class_types (
    id bigint NOT NULL,
    code character varying,
    name character varying,
    description character varying,
    is_paid boolean DEFAULT true,
    is_public boolean DEFAULT true,
    CONSTRAINT class_types_code_check CHECK (((code)::text = ANY ((ARRAY['WORKSHOP'::character varying, 'CLASS'::character varying, 'COACHING_1_1'::character varying, 'INTERNAL'::character varying])::text[])))
);


ALTER TABLE public.class_types OWNER TO postgres;

--
-- TOC entry 239 (class 1259 OID 16542)
-- Name: class_types_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.class_types_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.class_types_id_seq OWNER TO postgres;

--
-- TOC entry 5970 (class 0 OID 0)
-- Dependencies: 239
-- Name: class_types_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.class_types_id_seq OWNED BY public.class_types.id;


--
-- TOC entry 244 (class 1259 OID 16572)
-- Name: classes; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.classes (
    id bigint NOT NULL,
    class_type_id bigint,
    instructor_id bigint,
    service_id bigint,
    feedback_form_id bigint,
    status character varying,
    price numeric,
    title character varying,
    description character varying,
    thumbnail character varying,
    target_student_count integer,
    confirmed_at timestamp with time zone,
    confirmed_by bigint,
    registration_deadline timestamp with time zone,
    requires_payment_before_confirm boolean DEFAULT true,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT classes_status_check CHECK (((status)::text = ANY ((ARRAY['draft'::character varying, 'open'::character varying, 'confirmed'::character varying, 'cancelled'::character varying, 'completed'::character varying])::text[])))
);


ALTER TABLE public.classes OWNER TO postgres;

--
-- TOC entry 243 (class 1259 OID 16571)
-- Name: classes_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.classes_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.classes_id_seq OWNER TO postgres;

--
-- TOC entry 5971 (class 0 OID 0)
-- Dependencies: 243
-- Name: classes_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.classes_id_seq OWNED BY public.classes.id;


--
-- TOC entry 324 (class 1259 OID 17074)
-- Name: coaching_assignments; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.coaching_assignments (
    id bigint NOT NULL,
    student_id bigint,
    instructor_id bigint,
    consultant_user_id bigint,
    reason character varying,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.coaching_assignments OWNER TO postgres;

--
-- TOC entry 323 (class 1259 OID 17073)
-- Name: coaching_assignments_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.coaching_assignments_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.coaching_assignments_id_seq OWNER TO postgres;

--
-- TOC entry 5972 (class 0 OID 0)
-- Dependencies: 323
-- Name: coaching_assignments_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.coaching_assignments_id_seq OWNED BY public.coaching_assignments.id;


--
-- TOC entry 330 (class 1259 OID 17113)
-- Name: complaint_resolutions; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.complaint_resolutions (
    id bigint NOT NULL,
    complaint_id bigint,
    resolution_note text,
    customer_satisfied boolean,
    friendliness_rating integer,
    support_rating integer,
    additional_comment text,
    created_by bigint,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.complaint_resolutions OWNER TO postgres;

--
-- TOC entry 329 (class 1259 OID 17112)
-- Name: complaint_resolutions_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.complaint_resolutions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.complaint_resolutions_id_seq OWNER TO postgres;

--
-- TOC entry 5973 (class 0 OID 0)
-- Dependencies: 329
-- Name: complaint_resolutions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.complaint_resolutions_id_seq OWNED BY public.complaint_resolutions.id;


--
-- TOC entry 328 (class 1259 OID 17099)
-- Name: complaints; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.complaints (
    id bigint NOT NULL,
    student_id bigint,
    class_id bigint,
    category character varying,
    description text,
    status character varying,
    assigned_staff_id bigint,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    resolved_at timestamp with time zone,
    CONSTRAINT complaints_category_check CHECK (((category)::text = ANY ((ARRAY['teaching'::character varying, 'schedule'::character varying, 'service'::character varying, 'system'::character varying, 'other'::character varying])::text[]))),
    CONSTRAINT complaints_status_check CHECK (((status)::text = ANY ((ARRAY['submitted'::character varying, 'investigating'::character varying, 'resolved'::character varying, 'closed'::character varying])::text[])))
);


ALTER TABLE public.complaints OWNER TO postgres;

--
-- TOC entry 327 (class 1259 OID 17098)
-- Name: complaints_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.complaints_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.complaints_id_seq OWNER TO postgres;

--
-- TOC entry 5974 (class 0 OID 0)
-- Dependencies: 327
-- Name: complaints_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.complaints_id_seq OWNED BY public.complaints.id;


--
-- TOC entry 308 (class 1259 OID 16979)
-- Name: disc_answers; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.disc_answers (
    id bigint NOT NULL,
    disc_test_attempt_id bigint,
    question_id bigint,
    option_id bigint
);


ALTER TABLE public.disc_answers OWNER TO postgres;

--
-- TOC entry 307 (class 1259 OID 16978)
-- Name: disc_answers_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.disc_answers_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.disc_answers_id_seq OWNER TO postgres;

--
-- TOC entry 5975 (class 0 OID 0)
-- Dependencies: 307
-- Name: disc_answers_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.disc_answers_id_seq OWNED BY public.disc_answers.id;


--
-- TOC entry 312 (class 1259 OID 16998)
-- Name: disc_groups; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.disc_groups (
    id bigint NOT NULL,
    type character varying,
    name character varying,
    owner_user_id bigint,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT disc_groups_type_check CHECK (((type)::text = ANY ((ARRAY['TEAM'::character varying, 'COMPANY'::character varying])::text[])))
);


ALTER TABLE public.disc_groups OWNER TO postgres;

--
-- TOC entry 311 (class 1259 OID 16997)
-- Name: disc_groups_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.disc_groups_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.disc_groups_id_seq OWNER TO postgres;

--
-- TOC entry 5976 (class 0 OID 0)
-- Dependencies: 311
-- Name: disc_groups_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.disc_groups_id_seq OWNED BY public.disc_groups.id;


--
-- TOC entry 300 (class 1259 OID 16931)
-- Name: disc_options; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.disc_options (
    id bigint NOT NULL,
    question_id bigint,
    content character varying,
    disc_factor character varying(1),
    weight integer,
    is_deleted boolean DEFAULT false
);


ALTER TABLE public.disc_options OWNER TO postgres;

--
-- TOC entry 299 (class 1259 OID 16930)
-- Name: disc_options_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.disc_options_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.disc_options_id_seq OWNER TO postgres;

--
-- TOC entry 5977 (class 0 OID 0)
-- Dependencies: 299
-- Name: disc_options_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.disc_options_id_seq OWNED BY public.disc_options.id;


--
-- TOC entry 302 (class 1259 OID 16941)
-- Name: disc_question_import_logs; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.disc_question_import_logs (
    id bigint NOT NULL,
    disc_test_id bigint,
    file_name character varying,
    imported_by bigint,
    total_questions integer,
    success_count integer,
    failed_count integer,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.disc_question_import_logs OWNER TO postgres;

--
-- TOC entry 301 (class 1259 OID 16940)
-- Name: disc_question_import_logs_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.disc_question_import_logs_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.disc_question_import_logs_id_seq OWNER TO postgres;

--
-- TOC entry 5978 (class 0 OID 0)
-- Dependencies: 301
-- Name: disc_question_import_logs_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.disc_question_import_logs_id_seq OWNED BY public.disc_question_import_logs.id;


--
-- TOC entry 298 (class 1259 OID 16917)
-- Name: disc_questions; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.disc_questions (
    id bigint NOT NULL,
    disc_test_id bigint,
    content character varying,
    order_index integer,
    status character varying,
    required boolean DEFAULT true,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    code character varying(50),
    CONSTRAINT disc_questions_status_check CHECK (((status)::text = ANY ((ARRAY['draft'::character varying, 'active'::character varying, 'disabled'::character varying])::text[])))
);


ALTER TABLE public.disc_questions OWNER TO postgres;

--
-- TOC entry 297 (class 1259 OID 16916)
-- Name: disc_questions_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.disc_questions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.disc_questions_id_seq OWNER TO postgres;

--
-- TOC entry 5979 (class 0 OID 0)
-- Dependencies: 297
-- Name: disc_questions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.disc_questions_id_seq OWNED BY public.disc_questions.id;


--
-- TOC entry 310 (class 1259 OID 16987)
-- Name: disc_result_payments; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.disc_result_payments (
    id bigint NOT NULL,
    disc_test_attempt_id bigint,
    payment_transaction_id bigint,
    paid_amount numeric,
    unlocked_level character varying,
    paid_at timestamp with time zone,
    CONSTRAINT disc_result_payments_unlocked_level_check CHECK (((unlocked_level)::text = 'FULL'::text))
);


ALTER TABLE public.disc_result_payments OWNER TO postgres;

--
-- TOC entry 309 (class 1259 OID 16986)
-- Name: disc_result_payments_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.disc_result_payments_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.disc_result_payments_id_seq OWNER TO postgres;

--
-- TOC entry 5980 (class 0 OID 0)
-- Dependencies: 309
-- Name: disc_result_payments_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.disc_result_payments_id_seq OWNED BY public.disc_result_payments.id;


--
-- TOC entry 304 (class 1259 OID 16952)
-- Name: disc_scoring_rules; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.disc_scoring_rules (
    id bigint NOT NULL,
    disc_test_id bigint,
    version integer,
    rule_config jsonb,
    is_active boolean DEFAULT true,
    created_by bigint,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.disc_scoring_rules OWNER TO postgres;

--
-- TOC entry 303 (class 1259 OID 16951)
-- Name: disc_scoring_rules_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.disc_scoring_rules_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.disc_scoring_rules_id_seq OWNER TO postgres;

--
-- TOC entry 5981 (class 0 OID 0)
-- Dependencies: 303
-- Name: disc_scoring_rules_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.disc_scoring_rules_id_seq OWNED BY public.disc_scoring_rules.id;


--
-- TOC entry 306 (class 1259 OID 16964)
-- Name: disc_test_attempts; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.disc_test_attempts (
    id bigint NOT NULL,
    disc_test_id bigint,
    participant_type character varying,
    participant_id bigint,
    status character varying,
    raw_score jsonb,
    basic_result jsonb,
    detailed_result jsonb,
    result_level character varying,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT disc_test_attempts_participant_type_check CHECK (((participant_type)::text = ANY ((ARRAY['GUEST'::character varying, 'USER'::character varying, 'STUDENT'::character varying, 'INSTRUCTOR'::character varying, 'COMPANY'::character varying])::text[]))),
    CONSTRAINT disc_test_attempts_result_level_check CHECK (((result_level)::text = ANY ((ARRAY['NONE'::character varying, 'BASIC'::character varying, 'FULL'::character varying])::text[]))),
    CONSTRAINT disc_test_attempts_status_check CHECK (((status)::text = ANY ((ARRAY['draft'::character varying, 'submitted'::character varying, 'scored'::character varying])::text[])))
);


ALTER TABLE public.disc_test_attempts OWNER TO postgres;

--
-- TOC entry 305 (class 1259 OID 16963)
-- Name: disc_test_attempts_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.disc_test_attempts_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.disc_test_attempts_id_seq OWNER TO postgres;

--
-- TOC entry 5982 (class 0 OID 0)
-- Dependencies: 305
-- Name: disc_test_attempts_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.disc_test_attempts_id_seq OWNED BY public.disc_test_attempts.id;


--
-- TOC entry 296 (class 1259 OID 16899)
-- Name: disc_tests; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.disc_tests (
    id bigint NOT NULL,
    code character varying,
    title character varying,
    description character varying,
    target_type character varying,
    parent_template_id bigint,
    version integer,
    status character varying,
    access_level character varying,
    price numeric,
    is_active boolean DEFAULT true,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT disc_tests_access_level_check CHECK (((access_level)::text = ANY ((ARRAY['free'::character varying, 'paid'::character varying, 'internal'::character varying])::text[]))),
    CONSTRAINT disc_tests_status_check CHECK (((status)::text = ANY ((ARRAY['draft'::character varying, 'published'::character varying, 'deprecated'::character varying])::text[]))),
    CONSTRAINT disc_tests_target_type_check CHECK (((target_type)::text = ANY ((ARRAY['individual'::character varying, 'student'::character varying, 'team'::character varying, 'company'::character varying])::text[])))
);


ALTER TABLE public.disc_tests OWNER TO postgres;

--
-- TOC entry 295 (class 1259 OID 16898)
-- Name: disc_tests_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.disc_tests_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.disc_tests_id_seq OWNER TO postgres;

--
-- TOC entry 5983 (class 0 OID 0)
-- Dependencies: 295
-- Name: disc_tests_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.disc_tests_id_seq OWNED BY public.disc_tests.id;


--
-- TOC entry 234 (class 1259 OID 16497)
-- Name: feature_flags; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.feature_flags (
    id bigint NOT NULL,
    feature_key character varying,
    is_enabled boolean DEFAULT false,
    environment character varying,
    description character varying,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT feature_flags_environment_check CHECK (((environment)::text = ANY ((ARRAY['dev'::character varying, 'staging'::character varying, 'prod'::character varying])::text[])))
);


ALTER TABLE public.feature_flags OWNER TO postgres;

--
-- TOC entry 233 (class 1259 OID 16496)
-- Name: feature_flags_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.feature_flags_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.feature_flags_id_seq OWNER TO postgres;

--
-- TOC entry 5984 (class 0 OID 0)
-- Dependencies: 233
-- Name: feature_flags_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.feature_flags_id_seq OWNED BY public.feature_flags.id;


--
-- TOC entry 290 (class 1259 OID 16866)
-- Name: feedback_form_questions; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.feedback_form_questions (
    id bigint NOT NULL,
    feedback_form_id bigint,
    content character varying,
    question_type character varying,
    order_index integer,
    CONSTRAINT feedback_form_questions_question_type_check CHECK (((question_type)::text = ANY ((ARRAY['rating'::character varying, 'text'::character varying, 'choice'::character varying])::text[])))
);


ALTER TABLE public.feedback_form_questions OWNER TO postgres;

--
-- TOC entry 289 (class 1259 OID 16865)
-- Name: feedback_form_questions_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.feedback_form_questions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.feedback_form_questions_id_seq OWNER TO postgres;

--
-- TOC entry 5985 (class 0 OID 0)
-- Dependencies: 289
-- Name: feedback_form_questions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.feedback_form_questions_id_seq OWNED BY public.feedback_form_questions.id;


--
-- TOC entry 288 (class 1259 OID 16853)
-- Name: feedback_forms; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.feedback_forms (
    id bigint NOT NULL,
    code character varying,
    name character varying,
    applies_to character varying,
    version integer,
    is_active boolean DEFAULT true,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT feedback_forms_applies_to_check CHECK (((applies_to)::text = ANY ((ARRAY['PUBLIC_CLASS'::character varying, 'COACHING_1_1'::character varying, 'WORKSHOP'::character varying])::text[])))
);


ALTER TABLE public.feedback_forms OWNER TO postgres;

--
-- TOC entry 287 (class 1259 OID 16852)
-- Name: feedback_forms_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.feedback_forms_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.feedback_forms_id_seq OWNER TO postgres;

--
-- TOC entry 5986 (class 0 OID 0)
-- Dependencies: 287
-- Name: feedback_forms_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.feedback_forms_id_seq OWNED BY public.feedback_forms.id;


--
-- TOC entry 264 (class 1259 OID 16702)
-- Name: instructor_applications; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.instructor_applications (
    id bigint NOT NULL,
    user_id bigint,
    status character varying,
    cv_check_result jsonb,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT instructor_applications_status_check CHECK (((status)::text = ANY ((ARRAY['pending'::character varying, 'reviewed'::character varying, 'approved'::character varying, 'rejected'::character varying])::text[])))
);


ALTER TABLE public.instructor_applications OWNER TO postgres;

--
-- TOC entry 263 (class 1259 OID 16701)
-- Name: instructor_applications_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.instructor_applications_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.instructor_applications_id_seq OWNER TO postgres;

--
-- TOC entry 5987 (class 0 OID 0)
-- Dependencies: 263
-- Name: instructor_applications_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.instructor_applications_id_seq OWNED BY public.instructor_applications.id;


--
-- TOC entry 268 (class 1259 OID 16727)
-- Name: instructor_availabilities; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.instructor_availabilities (
    id bigint NOT NULL,
    instructor_id bigint,
    start_time timestamp with time zone,
    end_time timestamp with time zone,
    is_locked boolean DEFAULT false,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.instructor_availabilities OWNER TO postgres;

--
-- TOC entry 267 (class 1259 OID 16726)
-- Name: instructor_availabilities_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.instructor_availabilities_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.instructor_availabilities_id_seq OWNER TO postgres;

--
-- TOC entry 5988 (class 0 OID 0)
-- Dependencies: 267
-- Name: instructor_availabilities_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.instructor_availabilities_id_seq OWNED BY public.instructor_availabilities.id;


--
-- TOC entry 266 (class 1259 OID 16715)
-- Name: instructor_evaluations; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.instructor_evaluations (
    id bigint NOT NULL,
    application_id bigint,
    reviewer_user_id bigint,
    score numeric,
    comment character varying,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.instructor_evaluations OWNER TO postgres;

--
-- TOC entry 265 (class 1259 OID 16714)
-- Name: instructor_evaluations_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.instructor_evaluations_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.instructor_evaluations_id_seq OWNER TO postgres;

--
-- TOC entry 5989 (class 0 OID 0)
-- Dependencies: 265
-- Name: instructor_evaluations_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.instructor_evaluations_id_seq OWNED BY public.instructor_evaluations.id;


--
-- TOC entry 294 (class 1259 OID 16887)
-- Name: instructor_internal_ratings; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.instructor_internal_ratings (
    id bigint NOT NULL,
    instructor_id bigint,
    score_change integer,
    reason character varying,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.instructor_internal_ratings OWNER TO postgres;

--
-- TOC entry 293 (class 1259 OID 16886)
-- Name: instructor_internal_ratings_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.instructor_internal_ratings_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.instructor_internal_ratings_id_seq OWNER TO postgres;

--
-- TOC entry 5990 (class 0 OID 0)
-- Dependencies: 293
-- Name: instructor_internal_ratings_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.instructor_internal_ratings_id_seq OWNED BY public.instructor_internal_ratings.id;


--
-- TOC entry 238 (class 1259 OID 16527)
-- Name: instructor_profiles; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.instructor_profiles (
    id bigint NOT NULL,
    user_id bigint,
    cv_url character varying,
    teaching_status character varying,
    internal_rating_score numeric,
    can_be_assigned_class boolean DEFAULT false,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    full_name character varying,
    phone character varying,
    avatar character varying(255),
    CONSTRAINT instructor_profiles_teaching_status_check CHECK (((teaching_status)::text = ANY ((ARRAY['pending'::character varying, 'active'::character varying, 'suspended'::character varying])::text[])))
);


ALTER TABLE public.instructor_profiles OWNER TO postgres;

--
-- TOC entry 237 (class 1259 OID 16526)
-- Name: instructor_profiles_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.instructor_profiles_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.instructor_profiles_id_seq OWNER TO postgres;

--
-- TOC entry 5991 (class 0 OID 0)
-- Dependencies: 237
-- Name: instructor_profiles_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.instructor_profiles_id_seq OWNED BY public.instructor_profiles.id;


--
-- TOC entry 332 (class 1259 OID 17126)
-- Name: instructor_rating_alerts; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.instructor_rating_alerts (
    id bigint NOT NULL,
    instructor_id bigint,
    avg_rating numeric,
    window_size integer,
    threshold numeric,
    status character varying,
    detected_at timestamp with time zone,
    last_notified_at timestamp with time zone,
    resolved_at timestamp with time zone,
    CONSTRAINT instructor_rating_alerts_status_check CHECK (((status)::text = ANY ((ARRAY['open'::character varying, 'acknowledged'::character varying, 'resolved'::character varying, 'ignored'::character varying])::text[])))
);


ALTER TABLE public.instructor_rating_alerts OWNER TO postgres;

--
-- TOC entry 331 (class 1259 OID 17125)
-- Name: instructor_rating_alerts_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.instructor_rating_alerts_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.instructor_rating_alerts_id_seq OWNER TO postgres;

--
-- TOC entry 5992 (class 0 OID 0)
-- Dependencies: 331
-- Name: instructor_rating_alerts_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.instructor_rating_alerts_id_seq OWNED BY public.instructor_rating_alerts.id;


--
-- TOC entry 344 (class 1259 OID 17194)
-- Name: internal_questions; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.internal_questions (
    id bigint NOT NULL,
    test_bank_id bigint,
    content text,
    options jsonb,
    correct_option character varying
);


ALTER TABLE public.internal_questions OWNER TO postgres;

--
-- TOC entry 343 (class 1259 OID 17193)
-- Name: internal_questions_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.internal_questions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.internal_questions_id_seq OWNER TO postgres;

--
-- TOC entry 5993 (class 0 OID 0)
-- Dependencies: 343
-- Name: internal_questions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.internal_questions_id_seq OWNED BY public.internal_questions.id;


--
-- TOC entry 346 (class 1259 OID 17204)
-- Name: internal_test_attempts; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.internal_test_attempts (
    id bigint NOT NULL,
    instructor_id bigint,
    test_bank_id bigint,
    score numeric,
    is_passed boolean,
    attempt_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.internal_test_attempts OWNER TO postgres;

--
-- TOC entry 345 (class 1259 OID 17203)
-- Name: internal_test_attempts_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.internal_test_attempts_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.internal_test_attempts_id_seq OWNER TO postgres;

--
-- TOC entry 5994 (class 0 OID 0)
-- Dependencies: 345
-- Name: internal_test_attempts_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.internal_test_attempts_id_seq OWNED BY public.internal_test_attempts.id;


--
-- TOC entry 342 (class 1259 OID 17184)
-- Name: internal_test_banks; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.internal_test_banks (
    id bigint NOT NULL,
    topic_id bigint,
    title character varying,
    pass_score integer,
    total_questions integer
);


ALTER TABLE public.internal_test_banks OWNER TO postgres;

--
-- TOC entry 341 (class 1259 OID 17183)
-- Name: internal_test_banks_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.internal_test_banks_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.internal_test_banks_id_seq OWNER TO postgres;

--
-- TOC entry 5995 (class 0 OID 0)
-- Dependencies: 341
-- Name: internal_test_banks_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.internal_test_banks_id_seq OWNED BY public.internal_test_banks.id;


--
-- TOC entry 349 (class 1259 OID 17739)
-- Name: invalidated_tokens; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.invalidated_tokens (
    id character varying(255) NOT NULL,
    expiry_time timestamp with time zone NOT NULL
);


ALTER TABLE public.invalidated_tokens OWNER TO postgres;

--
-- TOC entry 326 (class 1259 OID 17086)
-- Name: notifications; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.notifications (
    id bigint NOT NULL,
    user_id bigint,
    title character varying,
    content character varying,
    is_read boolean DEFAULT false,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.notifications OWNER TO postgres;

--
-- TOC entry 325 (class 1259 OID 17085)
-- Name: notifications_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.notifications_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.notifications_id_seq OWNER TO postgres;

--
-- TOC entry 5996 (class 0 OID 0)
-- Dependencies: 325
-- Name: notifications_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.notifications_id_seq OWNED BY public.notifications.id;


--
-- TOC entry 351 (class 1259 OID 17748)
-- Name: password_reset_tokens; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.password_reset_tokens (
    id bigint NOT NULL,
    token character varying(255) NOT NULL,
    user_id bigint NOT NULL,
    expiry_time timestamp with time zone NOT NULL,
    created_at timestamp with time zone DEFAULT now()
);


ALTER TABLE public.password_reset_tokens OWNER TO postgres;

--
-- TOC entry 350 (class 1259 OID 17747)
-- Name: password_reset_tokens_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.password_reset_tokens_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.password_reset_tokens_id_seq OWNER TO postgres;

--
-- TOC entry 5997 (class 0 OID 0)
-- Dependencies: 350
-- Name: password_reset_tokens_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.password_reset_tokens_id_seq OWNED BY public.password_reset_tokens.id;


--
-- TOC entry 274 (class 1259 OID 16766)
-- Name: payment_transactions; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.payment_transactions (
    id bigint NOT NULL,
    student_id bigint,
    voucher_issuance_id bigint,
    class_id bigint,
    referral_code_id bigint,
    amount numeric,
    transaction_type character varying,
    status character varying,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT payment_transactions_status_check CHECK (((status)::text = ANY ((ARRAY['paid'::character varying, 'refunded'::character varying, 'failed'::character varying])::text[]))),
    CONSTRAINT payment_transactions_transaction_type_check CHECK (((transaction_type)::text = ANY ((ARRAY['CLASS'::character varying, 'DISC'::character varying, 'WORKSHOP'::character varying])::text[])))
);


ALTER TABLE public.payment_transactions OWNER TO postgres;

--
-- TOC entry 273 (class 1259 OID 16765)
-- Name: payment_transactions_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.payment_transactions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.payment_transactions_id_seq OWNER TO postgres;

--
-- TOC entry 5998 (class 0 OID 0)
-- Dependencies: 273
-- Name: payment_transactions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.payment_transactions_id_seq OWNED BY public.payment_transactions.id;


--
-- TOC entry 224 (class 1259 OID 16423)
-- Name: permissions; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.permissions (
    id bigint NOT NULL,
    code character varying,
    description character varying,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    name character varying
);


ALTER TABLE public.permissions OWNER TO postgres;

--
-- TOC entry 223 (class 1259 OID 16422)
-- Name: permissions_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.permissions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.permissions_id_seq OWNER TO postgres;

--
-- TOC entry 5999 (class 0 OID 0)
-- Dependencies: 223
-- Name: permissions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.permissions_id_seq OWNED BY public.permissions.id;


--
-- TOC entry 334 (class 1259 OID 17137)
-- Name: recruitment_criteria; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.recruitment_criteria (
    id bigint NOT NULL,
    content character varying,
    type character varying,
    is_active boolean DEFAULT true,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT recruitment_criteria_type_check CHECK (((type)::text = 'CV_REVIEW'::text))
);


ALTER TABLE public.recruitment_criteria OWNER TO postgres;

--
-- TOC entry 333 (class 1259 OID 17136)
-- Name: recruitment_criteria_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.recruitment_criteria_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.recruitment_criteria_id_seq OWNER TO postgres;

--
-- TOC entry 6000 (class 0 OID 0)
-- Dependencies: 333
-- Name: recruitment_criteria_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.recruitment_criteria_id_seq OWNED BY public.recruitment_criteria.id;


--
-- TOC entry 336 (class 1259 OID 17150)
-- Name: recruitment_sessions; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.recruitment_sessions (
    id bigint NOT NULL,
    interviewer_user_id bigint,
    candidate_application_id bigint,
    type character varying,
    start_time timestamp with time zone,
    end_time timestamp with time zone,
    status character varying,
    meeting_link character varying,
    result character varying,
    note text,
    CONSTRAINT recruitment_sessions_result_check CHECK (((result)::text = ANY ((ARRAY['PASS'::character varying, 'FAIL'::character varying, 'PENDING'::character varying])::text[]))),
    CONSTRAINT recruitment_sessions_status_check CHECK (((status)::text = ANY ((ARRAY['OPEN'::character varying, 'BOOKED'::character varying, 'COMPLETED'::character varying, 'CANCELLED'::character varying])::text[]))),
    CONSTRAINT recruitment_sessions_type_check CHECK (((type)::text = ANY ((ARRAY['INTERVIEW'::character varying, 'DEMO_CLASS'::character varying])::text[])))
);


ALTER TABLE public.recruitment_sessions OWNER TO postgres;

--
-- TOC entry 335 (class 1259 OID 17149)
-- Name: recruitment_sessions_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.recruitment_sessions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.recruitment_sessions_id_seq OWNER TO postgres;

--
-- TOC entry 6001 (class 0 OID 0)
-- Dependencies: 335
-- Name: recruitment_sessions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.recruitment_sessions_id_seq OWNED BY public.recruitment_sessions.id;


--
-- TOC entry 318 (class 1259 OID 17036)
-- Name: referral_campaigns; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.referral_campaigns (
    id bigint NOT NULL,
    name character varying,
    description character varying,
    start_at timestamp with time zone,
    end_at timestamp with time zone,
    is_active boolean DEFAULT true,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.referral_campaigns OWNER TO postgres;

--
-- TOC entry 317 (class 1259 OID 17035)
-- Name: referral_campaigns_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.referral_campaigns_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.referral_campaigns_id_seq OWNER TO postgres;

--
-- TOC entry 6002 (class 0 OID 0)
-- Dependencies: 317
-- Name: referral_campaigns_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.referral_campaigns_id_seq OWNED BY public.referral_campaigns.id;


--
-- TOC entry 314 (class 1259 OID 17010)
-- Name: referral_codes; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.referral_codes (
    id bigint NOT NULL,
    code character varying,
    owner_user_id bigint,
    owner_role character varying,
    is_active boolean DEFAULT true,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.referral_codes OWNER TO postgres;

--
-- TOC entry 313 (class 1259 OID 17009)
-- Name: referral_codes_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.referral_codes_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.referral_codes_id_seq OWNER TO postgres;

--
-- TOC entry 6003 (class 0 OID 0)
-- Dependencies: 313
-- Name: referral_codes_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.referral_codes_id_seq OWNED BY public.referral_codes.id;


--
-- TOC entry 316 (class 1259 OID 17025)
-- Name: referral_events; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.referral_events (
    id bigint NOT NULL,
    referral_code_id bigint,
    referrer_user_id bigint,
    referee_user_id bigint,
    payment_transaction_id bigint,
    event_type character varying,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.referral_events OWNER TO postgres;

--
-- TOC entry 315 (class 1259 OID 17024)
-- Name: referral_events_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.referral_events_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.referral_events_id_seq OWNER TO postgres;

--
-- TOC entry 6004 (class 0 OID 0)
-- Dependencies: 315
-- Name: referral_events_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.referral_events_id_seq OWNED BY public.referral_events.id;


--
-- TOC entry 320 (class 1259 OID 17049)
-- Name: referral_reward_rules; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.referral_reward_rules (
    id bigint NOT NULL,
    campaign_id bigint,
    beneficiary_type character varying,
    reward_type character varying,
    reward_value numeric,
    condition_json jsonb,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT referral_reward_rules_beneficiary_type_check CHECK (((beneficiary_type)::text = ANY ((ARRAY['referrer'::character varying, 'referee'::character varying])::text[]))),
    CONSTRAINT referral_reward_rules_reward_type_check CHECK (((reward_type)::text = ANY ((ARRAY['voucher'::character varying, 'point'::character varying, 'cash'::character varying])::text[])))
);


ALTER TABLE public.referral_reward_rules OWNER TO postgres;

--
-- TOC entry 319 (class 1259 OID 17048)
-- Name: referral_reward_rules_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.referral_reward_rules_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.referral_reward_rules_id_seq OWNER TO postgres;

--
-- TOC entry 6005 (class 0 OID 0)
-- Dependencies: 319
-- Name: referral_reward_rules_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.referral_reward_rules_id_seq OWNED BY public.referral_reward_rules.id;


--
-- TOC entry 322 (class 1259 OID 17063)
-- Name: referral_rewards; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.referral_rewards (
    id bigint NOT NULL,
    referral_event_id bigint,
    reward_type character varying,
    voucher_issuance_id bigint,
    granted_at timestamp with time zone,
    beneficiary_user_id bigint,
    beneficiary_role character varying,
    reward_value numeric,
    is_settled boolean DEFAULT false,
    settled_at timestamp with time zone
);


ALTER TABLE public.referral_rewards OWNER TO postgres;

--
-- TOC entry 321 (class 1259 OID 17062)
-- Name: referral_rewards_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.referral_rewards_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.referral_rewards_id_seq OWNER TO postgres;

--
-- TOC entry 6006 (class 0 OID 0)
-- Dependencies: 321
-- Name: referral_rewards_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.referral_rewards_id_seq OWNED BY public.referral_rewards.id;


--
-- TOC entry 278 (class 1259 OID 16794)
-- Name: refund_decisions; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.refund_decisions (
    id bigint NOT NULL,
    refund_request_id bigint,
    staff_user_id bigint,
    decision_type character varying,
    approved_amount numeric,
    approved_percent numeric,
    decision_note character varying,
    decided_at timestamp with time zone,
    CONSTRAINT refund_decisions_decision_type_check CHECK (((decision_type)::text = ANY ((ARRAY['approved'::character varying, 'partial'::character varying, 'rejected'::character varying])::text[])))
);


ALTER TABLE public.refund_decisions OWNER TO postgres;

--
-- TOC entry 277 (class 1259 OID 16793)
-- Name: refund_decisions_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.refund_decisions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.refund_decisions_id_seq OWNER TO postgres;

--
-- TOC entry 6007 (class 0 OID 0)
-- Dependencies: 277
-- Name: refund_decisions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.refund_decisions_id_seq OWNED BY public.refund_decisions.id;


--
-- TOC entry 284 (class 1259 OID 16829)
-- Name: refund_payout_batches; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.refund_payout_batches (
    id bigint NOT NULL,
    period_month character varying,
    status character varying,
    exported_file_url character varying,
    imported_result_file_url character varying,
    created_by bigint,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    closed_at timestamp with time zone,
    CONSTRAINT refund_payout_batches_status_check CHECK (((status)::text = ANY ((ARRAY['open'::character varying, 'processing'::character varying, 'closed'::character varying])::text[])))
);


ALTER TABLE public.refund_payout_batches OWNER TO postgres;

--
-- TOC entry 283 (class 1259 OID 16828)
-- Name: refund_payout_batches_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.refund_payout_batches_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.refund_payout_batches_id_seq OWNER TO postgres;

--
-- TOC entry 6008 (class 0 OID 0)
-- Dependencies: 283
-- Name: refund_payout_batches_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.refund_payout_batches_id_seq OWNED BY public.refund_payout_batches.id;


--
-- TOC entry 280 (class 1259 OID 16805)
-- Name: refund_payouts; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.refund_payouts (
    id bigint NOT NULL,
    refund_decision_id bigint,
    amount numeric,
    payout_method character varying,
    payout_status character varying,
    payout_batch_id bigint,
    processed_by bigint,
    processed_at timestamp with time zone,
    proof_file_url character varying,
    CONSTRAINT refund_payouts_payout_method_check CHECK (((payout_method)::text = ANY ((ARRAY['bank_transfer'::character varying, 'wallet'::character varying])::text[]))),
    CONSTRAINT refund_payouts_payout_status_check CHECK (((payout_status)::text = ANY ((ARRAY['pending'::character varying, 'processing'::character varying, 'completed'::character varying, 'failed'::character varying])::text[])))
);


ALTER TABLE public.refund_payouts OWNER TO postgres;

--
-- TOC entry 279 (class 1259 OID 16804)
-- Name: refund_payouts_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.refund_payouts_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.refund_payouts_id_seq OWNER TO postgres;

--
-- TOC entry 6009 (class 0 OID 0)
-- Dependencies: 279
-- Name: refund_payouts_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.refund_payouts_id_seq OWNED BY public.refund_payouts.id;


--
-- TOC entry 276 (class 1259 OID 16780)
-- Name: refund_requests; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.refund_requests (
    id bigint NOT NULL,
    payment_transaction_id bigint,
    requester_user_id bigint,
    reason character varying,
    request_type character varying,
    status character varying,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT refund_requests_request_type_check CHECK (((request_type)::text = ANY ((ARRAY['cancel_before_confirm'::character varying, 'complaint_after_class'::character varying])::text[]))),
    CONSTRAINT refund_requests_status_check CHECK (((status)::text = ANY ((ARRAY['submitted'::character varying, 'under_review'::character varying, 'awaiting_decision'::character varying, 'decided'::character varying, 'cancelled'::character varying])::text[])))
);


ALTER TABLE public.refund_requests OWNER TO postgres;

--
-- TOC entry 275 (class 1259 OID 16779)
-- Name: refund_requests_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.refund_requests_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.refund_requests_id_seq OWNER TO postgres;

--
-- TOC entry 6010 (class 0 OID 0)
-- Dependencies: 275
-- Name: refund_requests_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.refund_requests_id_seq OWNED BY public.refund_requests.id;


--
-- TOC entry 282 (class 1259 OID 16817)
-- Name: refund_transactions; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.refund_transactions (
    id bigint NOT NULL,
    payment_transaction_id bigint,
    refund_decision_id bigint,
    amount numeric,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.refund_transactions OWNER TO postgres;

--
-- TOC entry 281 (class 1259 OID 16816)
-- Name: refund_transactions_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.refund_transactions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.refund_transactions_id_seq OWNER TO postgres;

--
-- TOC entry 6011 (class 0 OID 0)
-- Dependencies: 281
-- Name: refund_transactions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.refund_transactions_id_seq OWNED BY public.refund_transactions.id;


--
-- TOC entry 226 (class 1259 OID 16446)
-- Name: role_permissions; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.role_permissions (
    role_id bigint NOT NULL,
    permission_id bigint NOT NULL,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.role_permissions OWNER TO postgres;

--
-- TOC entry 222 (class 1259 OID 16408)
-- Name: roles; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.roles (
    id bigint NOT NULL,
    name character varying,
    description character varying,
    is_system_role boolean DEFAULT false,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.roles OWNER TO postgres;

--
-- TOC entry 221 (class 1259 OID 16407)
-- Name: roles_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.roles_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.roles_id_seq OWNER TO postgres;

--
-- TOC entry 6012 (class 0 OID 0)
-- Dependencies: 221
-- Name: roles_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.roles_id_seq OWNED BY public.roles.id;


--
-- TOC entry 242 (class 1259 OID 16556)
-- Name: services; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.services (
    id bigint NOT NULL,
    code character varying,
    name character varying,
    description text,
    class_type_id bigint,
    default_price numeric,
    target_student_count integer,
    min_student_count integer,
    is_public boolean DEFAULT true,
    is_active boolean DEFAULT true,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.services OWNER TO postgres;

--
-- TOC entry 241 (class 1259 OID 16555)
-- Name: services_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.services_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.services_id_seq OWNER TO postgres;

--
-- TOC entry 6013 (class 0 OID 0)
-- Dependencies: 241
-- Name: services_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.services_id_seq OWNED BY public.services.id;


--
-- TOC entry 256 (class 1259 OID 16654)
-- Name: slot_locks; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.slot_locks (
    id bigint NOT NULL,
    class_id bigint,
    student_id bigint,
    lock_type character varying,
    expired_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT slot_locks_lock_type_check CHECK (((lock_type)::text = ANY ((ARRAY['register'::character varying, 'change_class'::character varying])::text[])))
);


ALTER TABLE public.slot_locks OWNER TO postgres;

--
-- TOC entry 255 (class 1259 OID 16653)
-- Name: slot_locks_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.slot_locks_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.slot_locks_id_seq OWNER TO postgres;

--
-- TOC entry 6014 (class 0 OID 0)
-- Dependencies: 255
-- Name: slot_locks_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.slot_locks_id_seq OWNED BY public.slot_locks.id;


--
-- TOC entry 348 (class 1259 OID 17706)
-- Name: social_accounts; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.social_accounts (
    id bigint NOT NULL,
    provider character varying NOT NULL,
    provider_id character varying NOT NULL,
    email character varying NOT NULL,
    user_id bigint
);


ALTER TABLE public.social_accounts OWNER TO postgres;

--
-- TOC entry 347 (class 1259 OID 17705)
-- Name: social_accounts_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.social_accounts_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.social_accounts_id_seq OWNER TO postgres;

--
-- TOC entry 6015 (class 0 OID 0)
-- Dependencies: 347
-- Name: social_accounts_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.social_accounts_id_seq OWNED BY public.social_accounts.id;


--
-- TOC entry 236 (class 1259 OID 16513)
-- Name: student_profiles; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.student_profiles (
    id bigint NOT NULL,
    user_id bigint,
    full_name character varying,
    phone character varying,
    status character varying,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    avatar character varying(255)
);


ALTER TABLE public.student_profiles OWNER TO postgres;

--
-- TOC entry 235 (class 1259 OID 16512)
-- Name: student_profiles_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.student_profiles_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.student_profiles_id_seq OWNER TO postgres;

--
-- TOC entry 6016 (class 0 OID 0)
-- Dependencies: 235
-- Name: student_profiles_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.student_profiles_id_seq OWNED BY public.student_profiles.id;


--
-- TOC entry 250 (class 1259 OID 16613)
-- Name: student_schedule_attendances; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.student_schedule_attendances (
    id bigint NOT NULL,
    schedule_id bigint,
    student_id bigint,
    is_checked_in boolean DEFAULT false,
    check_in_time timestamp with time zone,
    check_in_method character varying,
    note character varying,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT student_schedule_attendances_check_in_method_check CHECK (((check_in_method)::text = ANY ((ARRAY['manual'::character varying, 'link_click'::character varying, 'qr'::character varying])::text[])))
);


ALTER TABLE public.student_schedule_attendances OWNER TO postgres;

--
-- TOC entry 249 (class 1259 OID 16612)
-- Name: student_schedule_attendances_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.student_schedule_attendances_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.student_schedule_attendances_id_seq OWNER TO postgres;

--
-- TOC entry 6017 (class 0 OID 0)
-- Dependencies: 249
-- Name: student_schedule_attendances_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.student_schedule_attendances_id_seq OWNED BY public.student_schedule_attendances.id;


--
-- TOC entry 232 (class 1259 OID 16482)
-- Name: system_rules; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.system_rules (
    id bigint NOT NULL,
    rule_key character varying,
    rule_value jsonb,
    description character varying,
    is_active boolean DEFAULT true,
    updated_by bigint,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.system_rules OWNER TO postgres;

--
-- TOC entry 231 (class 1259 OID 16481)
-- Name: system_rules_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.system_rules_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.system_rules_id_seq OWNER TO postgres;

--
-- TOC entry 6018 (class 0 OID 0)
-- Dependencies: 231
-- Name: system_rules_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.system_rules_id_seq OWNED BY public.system_rules.id;


--
-- TOC entry 260 (class 1259 OID 16679)
-- Name: training_attendances; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.training_attendances (
    id bigint NOT NULL,
    training_session_id bigint,
    instructor_id bigint,
    attended boolean DEFAULT false,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.training_attendances OWNER TO postgres;

--
-- TOC entry 259 (class 1259 OID 16678)
-- Name: training_attendances_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.training_attendances_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.training_attendances_id_seq OWNER TO postgres;

--
-- TOC entry 6019 (class 0 OID 0)
-- Dependencies: 259
-- Name: training_attendances_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.training_attendances_id_seq OWNED BY public.training_attendances.id;


--
-- TOC entry 338 (class 1259 OID 17163)
-- Name: training_programs; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.training_programs (
    id bigint NOT NULL,
    title character varying,
    description text,
    is_active boolean DEFAULT true
);


ALTER TABLE public.training_programs OWNER TO postgres;

--
-- TOC entry 337 (class 1259 OID 17162)
-- Name: training_programs_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.training_programs_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.training_programs_id_seq OWNER TO postgres;

--
-- TOC entry 6020 (class 0 OID 0)
-- Dependencies: 337
-- Name: training_programs_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.training_programs_id_seq OWNED BY public.training_programs.id;


--
-- TOC entry 258 (class 1259 OID 16667)
-- Name: training_sessions; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.training_sessions (
    id bigint NOT NULL,
    title character varying,
    start_time timestamp with time zone,
    end_time timestamp with time zone,
    meeting_link character varying,
    topic_id bigint,
    capacity integer,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.training_sessions OWNER TO postgres;

--
-- TOC entry 257 (class 1259 OID 16666)
-- Name: training_sessions_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.training_sessions_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.training_sessions_id_seq OWNER TO postgres;

--
-- TOC entry 6021 (class 0 OID 0)
-- Dependencies: 257
-- Name: training_sessions_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.training_sessions_id_seq OWNED BY public.training_sessions.id;


--
-- TOC entry 262 (class 1259 OID 16690)
-- Name: training_test_attempts; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.training_test_attempts (
    id bigint NOT NULL,
    instructor_id bigint,
    attempt_no integer,
    score numeric,
    is_passed boolean,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.training_test_attempts OWNER TO postgres;

--
-- TOC entry 261 (class 1259 OID 16689)
-- Name: training_test_attempts_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.training_test_attempts_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.training_test_attempts_id_seq OWNER TO postgres;

--
-- TOC entry 6022 (class 0 OID 0)
-- Dependencies: 261
-- Name: training_test_attempts_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.training_test_attempts_id_seq OWNED BY public.training_test_attempts.id;


--
-- TOC entry 340 (class 1259 OID 17174)
-- Name: training_topics; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.training_topics (
    id bigint NOT NULL,
    program_id bigint,
    title character varying,
    order_index integer,
    duration_minutes integer,
    description text
);


ALTER TABLE public.training_topics OWNER TO postgres;

--
-- TOC entry 339 (class 1259 OID 17173)
-- Name: training_topics_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.training_topics_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.training_topics_id_seq OWNER TO postgres;

--
-- TOC entry 6023 (class 0 OID 0)
-- Dependencies: 339
-- Name: training_topics_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.training_topics_id_seq OWNED BY public.training_topics.id;


--
-- TOC entry 230 (class 1259 OID 16468)
-- Name: user_invitations; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.user_invitations (
    id bigint NOT NULL,
    email character varying,
    invited_role_id bigint,
    invited_by bigint,
    invite_token character varying,
    expires_at timestamp with time zone,
    accepted_at timestamp with time zone,
    status character varying,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT user_invitations_status_check CHECK (((status)::text = ANY ((ARRAY['pending'::character varying, 'accepted'::character varying, 'expired'::character varying, 'revoked'::character varying])::text[])))
);


ALTER TABLE public.user_invitations OWNER TO postgres;

--
-- TOC entry 229 (class 1259 OID 16467)
-- Name: user_invitations_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.user_invitations_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.user_invitations_id_seq OWNER TO postgres;

--
-- TOC entry 6024 (class 0 OID 0)
-- Dependencies: 229
-- Name: user_invitations_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.user_invitations_id_seq OWNED BY public.user_invitations.id;


--
-- TOC entry 225 (class 1259 OID 16436)
-- Name: user_roles; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.user_roles (
    user_id bigint NOT NULL,
    role_id bigint NOT NULL,
    assigned_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.user_roles OWNER TO postgres;

--
-- TOC entry 220 (class 1259 OID 16390)
-- Name: users; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.users (
    id bigint NOT NULL,
    email character varying NOT NULL,
    password_hash character varying NOT NULL,
    status character varying,
    must_change_password boolean DEFAULT true,
    password_set_at timestamp with time zone,
    last_login_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT users_status_check CHECK (((status)::text = ANY ((ARRAY['active'::character varying, 'suspended'::character varying, 'deleted'::character varying])::text[])))
);


ALTER TABLE public.users OWNER TO postgres;

--
-- TOC entry 219 (class 1259 OID 16389)
-- Name: users_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.users_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.users_id_seq OWNER TO postgres;

--
-- TOC entry 6025 (class 0 OID 0)
-- Dependencies: 219
-- Name: users_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.users_id_seq OWNED BY public.users.id;


--
-- TOC entry 272 (class 1259 OID 16754)
-- Name: voucher_issuances; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.voucher_issuances (
    id bigint NOT NULL,
    voucher_id bigint,
    student_id bigint,
    issued_reason character varying,
    used_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP
);


ALTER TABLE public.voucher_issuances OWNER TO postgres;

--
-- TOC entry 271 (class 1259 OID 16753)
-- Name: voucher_issuances_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.voucher_issuances_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.voucher_issuances_id_seq OWNER TO postgres;

--
-- TOC entry 6026 (class 0 OID 0)
-- Dependencies: 271
-- Name: voucher_issuances_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.voucher_issuances_id_seq OWNED BY public.voucher_issuances.id;


--
-- TOC entry 270 (class 1259 OID 16737)
-- Name: vouchers; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.vouchers (
    id bigint NOT NULL,
    code character varying,
    discount_type character varying,
    discount_value numeric,
    valid_from timestamp with time zone,
    valid_to timestamp with time zone,
    status character varying,
    usage_limit integer,
    used_count integer DEFAULT 0,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT vouchers_discount_type_check CHECK (((discount_type)::text = ANY ((ARRAY['percent'::character varying, 'fixed'::character varying])::text[]))),
    CONSTRAINT vouchers_status_check CHECK (((status)::text = ANY ((ARRAY['draft'::character varying, 'active'::character varying, 'paused'::character varying, 'disabled'::character varying, 'expired'::character varying])::text[])))
);


ALTER TABLE public.vouchers OWNER TO postgres;

--
-- TOC entry 269 (class 1259 OID 16736)
-- Name: vouchers_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.vouchers_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.vouchers_id_seq OWNER TO postgres;

--
-- TOC entry 6027 (class 0 OID 0)
-- Dependencies: 269
-- Name: vouchers_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.vouchers_id_seq OWNED BY public.vouchers.id;


--
-- TOC entry 252 (class 1259 OID 16629)
-- Name: workshop_proposals; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.workshop_proposals (
    id bigint NOT NULL,
    instructor_id bigint,
    topic character varying,
    description text,
    proposed_date timestamp with time zone,
    duration_minutes integer,
    outline text,
    status character varying,
    rejection_reason character varying,
    approved_class_id bigint,
    created_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT workshop_proposals_status_check CHECK (((status)::text = ANY ((ARRAY['pending'::character varying, 'approved'::character varying, 'rejected'::character varying])::text[])))
);


ALTER TABLE public.workshop_proposals OWNER TO postgres;

--
-- TOC entry 251 (class 1259 OID 16628)
-- Name: workshop_proposals_id_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.workshop_proposals_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.workshop_proposals_id_seq OWNER TO postgres;

--
-- TOC entry 6028 (class 0 OID 0)
-- Dependencies: 251
-- Name: workshop_proposals_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.workshop_proposals_id_seq OWNED BY public.workshop_proposals.id;


--
-- TOC entry 5204 (class 2604 OID 16459)
-- Name: audit_logs id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.audit_logs ALTER COLUMN id SET DEFAULT nextval('public.audit_logs_id_seq'::regclass);


--
-- TOC entry 5251 (class 2604 OID 16645)
-- Name: class_change_logs id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_change_logs ALTER COLUMN id SET DEFAULT nextval('public.class_change_logs_id_seq'::regclass);


--
-- TOC entry 5303 (class 2604 OID 16880)
-- Name: class_feedback_answers id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_feedback_answers ALTER COLUMN id SET DEFAULT nextval('public.class_feedback_answers_id_seq'::regclass);


--
-- TOC entry 5296 (class 2604 OID 16844)
-- Name: class_feedbacks id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_feedbacks ALTER COLUMN id SET DEFAULT nextval('public.class_feedbacks_id_seq'::regclass);


--
-- TOC entry 5240 (class 2604 OID 16602)
-- Name: class_participations id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_participations ALTER COLUMN id SET DEFAULT nextval('public.class_participations_id_seq'::regclass);


--
-- TOC entry 5236 (class 2604 OID 16589)
-- Name: class_schedules id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_schedules ALTER COLUMN id SET DEFAULT nextval('public.class_schedules_id_seq'::regclass);


--
-- TOC entry 5224 (class 2604 OID 16546)
-- Name: class_types id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_types ALTER COLUMN id SET DEFAULT nextval('public.class_types_id_seq'::regclass);


--
-- TOC entry 5232 (class 2604 OID 16575)
-- Name: classes id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.classes ALTER COLUMN id SET DEFAULT nextval('public.classes_id_seq'::regclass);


--
-- TOC entry 5344 (class 2604 OID 17077)
-- Name: coaching_assignments id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.coaching_assignments ALTER COLUMN id SET DEFAULT nextval('public.coaching_assignments_id_seq'::regclass);


--
-- TOC entry 5354 (class 2604 OID 17116)
-- Name: complaint_resolutions id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.complaint_resolutions ALTER COLUMN id SET DEFAULT nextval('public.complaint_resolutions_id_seq'::regclass);


--
-- TOC entry 5351 (class 2604 OID 17102)
-- Name: complaints id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.complaints ALTER COLUMN id SET DEFAULT nextval('public.complaints_id_seq'::regclass);


--
-- TOC entry 5325 (class 2604 OID 16982)
-- Name: disc_answers id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_answers ALTER COLUMN id SET DEFAULT nextval('public.disc_answers_id_seq'::regclass);


--
-- TOC entry 5327 (class 2604 OID 17001)
-- Name: disc_groups id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_groups ALTER COLUMN id SET DEFAULT nextval('public.disc_groups_id_seq'::regclass);


--
-- TOC entry 5315 (class 2604 OID 16934)
-- Name: disc_options id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_options ALTER COLUMN id SET DEFAULT nextval('public.disc_options_id_seq'::regclass);


--
-- TOC entry 5317 (class 2604 OID 16944)
-- Name: disc_question_import_logs id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_question_import_logs ALTER COLUMN id SET DEFAULT nextval('public.disc_question_import_logs_id_seq'::regclass);


--
-- TOC entry 5311 (class 2604 OID 16920)
-- Name: disc_questions id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_questions ALTER COLUMN id SET DEFAULT nextval('public.disc_questions_id_seq'::regclass);


--
-- TOC entry 5326 (class 2604 OID 16990)
-- Name: disc_result_payments id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_result_payments ALTER COLUMN id SET DEFAULT nextval('public.disc_result_payments_id_seq'::regclass);


--
-- TOC entry 5319 (class 2604 OID 16955)
-- Name: disc_scoring_rules id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_scoring_rules ALTER COLUMN id SET DEFAULT nextval('public.disc_scoring_rules_id_seq'::regclass);


--
-- TOC entry 5322 (class 2604 OID 16967)
-- Name: disc_test_attempts id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_test_attempts ALTER COLUMN id SET DEFAULT nextval('public.disc_test_attempts_id_seq'::regclass);


--
-- TOC entry 5307 (class 2604 OID 16902)
-- Name: disc_tests id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_tests ALTER COLUMN id SET DEFAULT nextval('public.disc_tests_id_seq'::regclass);


--
-- TOC entry 5213 (class 2604 OID 16500)
-- Name: feature_flags id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.feature_flags ALTER COLUMN id SET DEFAULT nextval('public.feature_flags_id_seq'::regclass);


--
-- TOC entry 5302 (class 2604 OID 16869)
-- Name: feedback_form_questions id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.feedback_form_questions ALTER COLUMN id SET DEFAULT nextval('public.feedback_form_questions_id_seq'::regclass);


--
-- TOC entry 5299 (class 2604 OID 16856)
-- Name: feedback_forms id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.feedback_forms ALTER COLUMN id SET DEFAULT nextval('public.feedback_forms_id_seq'::regclass);


--
-- TOC entry 5267 (class 2604 OID 16705)
-- Name: instructor_applications id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_applications ALTER COLUMN id SET DEFAULT nextval('public.instructor_applications_id_seq'::regclass);


--
-- TOC entry 5273 (class 2604 OID 16730)
-- Name: instructor_availabilities id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_availabilities ALTER COLUMN id SET DEFAULT nextval('public.instructor_availabilities_id_seq'::regclass);


--
-- TOC entry 5270 (class 2604 OID 16718)
-- Name: instructor_evaluations id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_evaluations ALTER COLUMN id SET DEFAULT nextval('public.instructor_evaluations_id_seq'::regclass);


--
-- TOC entry 5304 (class 2604 OID 16890)
-- Name: instructor_internal_ratings id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_internal_ratings ALTER COLUMN id SET DEFAULT nextval('public.instructor_internal_ratings_id_seq'::regclass);


--
-- TOC entry 5220 (class 2604 OID 16530)
-- Name: instructor_profiles id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_profiles ALTER COLUMN id SET DEFAULT nextval('public.instructor_profiles_id_seq'::regclass);


--
-- TOC entry 5356 (class 2604 OID 17129)
-- Name: instructor_rating_alerts id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_rating_alerts ALTER COLUMN id SET DEFAULT nextval('public.instructor_rating_alerts_id_seq'::regclass);


--
-- TOC entry 5365 (class 2604 OID 17197)
-- Name: internal_questions id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.internal_questions ALTER COLUMN id SET DEFAULT nextval('public.internal_questions_id_seq'::regclass);


--
-- TOC entry 5366 (class 2604 OID 17207)
-- Name: internal_test_attempts id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.internal_test_attempts ALTER COLUMN id SET DEFAULT nextval('public.internal_test_attempts_id_seq'::regclass);


--
-- TOC entry 5364 (class 2604 OID 17187)
-- Name: internal_test_banks id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.internal_test_banks ALTER COLUMN id SET DEFAULT nextval('public.internal_test_banks_id_seq'::regclass);


--
-- TOC entry 5347 (class 2604 OID 17089)
-- Name: notifications id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.notifications ALTER COLUMN id SET DEFAULT nextval('public.notifications_id_seq'::regclass);


--
-- TOC entry 5369 (class 2604 OID 17751)
-- Name: password_reset_tokens id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.password_reset_tokens ALTER COLUMN id SET DEFAULT nextval('public.password_reset_tokens_id_seq'::regclass);


--
-- TOC entry 5283 (class 2604 OID 16769)
-- Name: payment_transactions id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.payment_transactions ALTER COLUMN id SET DEFAULT nextval('public.payment_transactions_id_seq'::regclass);


--
-- TOC entry 5196 (class 2604 OID 16426)
-- Name: permissions id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.permissions ALTER COLUMN id SET DEFAULT nextval('public.permissions_id_seq'::regclass);


--
-- TOC entry 5357 (class 2604 OID 17140)
-- Name: recruitment_criteria id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.recruitment_criteria ALTER COLUMN id SET DEFAULT nextval('public.recruitment_criteria_id_seq'::regclass);


--
-- TOC entry 5360 (class 2604 OID 17153)
-- Name: recruitment_sessions id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.recruitment_sessions ALTER COLUMN id SET DEFAULT nextval('public.recruitment_sessions_id_seq'::regclass);


--
-- TOC entry 5335 (class 2604 OID 17039)
-- Name: referral_campaigns id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_campaigns ALTER COLUMN id SET DEFAULT nextval('public.referral_campaigns_id_seq'::regclass);


--
-- TOC entry 5329 (class 2604 OID 17013)
-- Name: referral_codes id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_codes ALTER COLUMN id SET DEFAULT nextval('public.referral_codes_id_seq'::regclass);


--
-- TOC entry 5333 (class 2604 OID 17028)
-- Name: referral_events id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_events ALTER COLUMN id SET DEFAULT nextval('public.referral_events_id_seq'::regclass);


--
-- TOC entry 5339 (class 2604 OID 17052)
-- Name: referral_reward_rules id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_reward_rules ALTER COLUMN id SET DEFAULT nextval('public.referral_reward_rules_id_seq'::regclass);


--
-- TOC entry 5342 (class 2604 OID 17066)
-- Name: referral_rewards id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_rewards ALTER COLUMN id SET DEFAULT nextval('public.referral_rewards_id_seq'::regclass);


--
-- TOC entry 5289 (class 2604 OID 16797)
-- Name: refund_decisions id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_decisions ALTER COLUMN id SET DEFAULT nextval('public.refund_decisions_id_seq'::regclass);


--
-- TOC entry 5294 (class 2604 OID 16832)
-- Name: refund_payout_batches id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_payout_batches ALTER COLUMN id SET DEFAULT nextval('public.refund_payout_batches_id_seq'::regclass);


--
-- TOC entry 5290 (class 2604 OID 16808)
-- Name: refund_payouts id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_payouts ALTER COLUMN id SET DEFAULT nextval('public.refund_payouts_id_seq'::regclass);


--
-- TOC entry 5286 (class 2604 OID 16783)
-- Name: refund_requests id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_requests ALTER COLUMN id SET DEFAULT nextval('public.refund_requests_id_seq'::regclass);


--
-- TOC entry 5291 (class 2604 OID 16820)
-- Name: refund_transactions id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_transactions ALTER COLUMN id SET DEFAULT nextval('public.refund_transactions_id_seq'::regclass);


--
-- TOC entry 5192 (class 2604 OID 16411)
-- Name: roles id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.roles ALTER COLUMN id SET DEFAULT nextval('public.roles_id_seq'::regclass);


--
-- TOC entry 5227 (class 2604 OID 16559)
-- Name: services id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.services ALTER COLUMN id SET DEFAULT nextval('public.services_id_seq'::regclass);


--
-- TOC entry 5254 (class 2604 OID 16657)
-- Name: slot_locks id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.slot_locks ALTER COLUMN id SET DEFAULT nextval('public.slot_locks_id_seq'::regclass);


--
-- TOC entry 5368 (class 2604 OID 17709)
-- Name: social_accounts id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.social_accounts ALTER COLUMN id SET DEFAULT nextval('public.social_accounts_id_seq'::regclass);


--
-- TOC entry 5217 (class 2604 OID 16516)
-- Name: student_profiles id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.student_profiles ALTER COLUMN id SET DEFAULT nextval('public.student_profiles_id_seq'::regclass);


--
-- TOC entry 5244 (class 2604 OID 16616)
-- Name: student_schedule_attendances id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.student_schedule_attendances ALTER COLUMN id SET DEFAULT nextval('public.student_schedule_attendances_id_seq'::regclass);


--
-- TOC entry 5209 (class 2604 OID 16485)
-- Name: system_rules id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.system_rules ALTER COLUMN id SET DEFAULT nextval('public.system_rules_id_seq'::regclass);


--
-- TOC entry 5260 (class 2604 OID 16682)
-- Name: training_attendances id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.training_attendances ALTER COLUMN id SET DEFAULT nextval('public.training_attendances_id_seq'::regclass);


--
-- TOC entry 5361 (class 2604 OID 17166)
-- Name: training_programs id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.training_programs ALTER COLUMN id SET DEFAULT nextval('public.training_programs_id_seq'::regclass);


--
-- TOC entry 5257 (class 2604 OID 16670)
-- Name: training_sessions id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.training_sessions ALTER COLUMN id SET DEFAULT nextval('public.training_sessions_id_seq'::regclass);


--
-- TOC entry 5264 (class 2604 OID 16693)
-- Name: training_test_attempts id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.training_test_attempts ALTER COLUMN id SET DEFAULT nextval('public.training_test_attempts_id_seq'::regclass);


--
-- TOC entry 5363 (class 2604 OID 17177)
-- Name: training_topics id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.training_topics ALTER COLUMN id SET DEFAULT nextval('public.training_topics_id_seq'::regclass);


--
-- TOC entry 5207 (class 2604 OID 16471)
-- Name: user_invitations id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_invitations ALTER COLUMN id SET DEFAULT nextval('public.user_invitations_id_seq'::regclass);


--
-- TOC entry 5188 (class 2604 OID 16393)
-- Name: users id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users ALTER COLUMN id SET DEFAULT nextval('public.users_id_seq'::regclass);


--
-- TOC entry 5280 (class 2604 OID 16757)
-- Name: voucher_issuances id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.voucher_issuances ALTER COLUMN id SET DEFAULT nextval('public.voucher_issuances_id_seq'::regclass);


--
-- TOC entry 5276 (class 2604 OID 16740)
-- Name: vouchers id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.vouchers ALTER COLUMN id SET DEFAULT nextval('public.vouchers_id_seq'::regclass);


--
-- TOC entry 5248 (class 2604 OID 16632)
-- Name: workshop_proposals id; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_proposals ALTER COLUMN id SET DEFAULT nextval('public.workshop_proposals_id_seq'::regclass);


--
-- TOC entry 5835 (class 0 OID 16456)
-- Dependencies: 228
-- Data for Name: audit_logs; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.audit_logs (id, actor_user_id, entity_type, entity_id, action, before_data, after_data, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5861 (class 0 OID 16642)
-- Dependencies: 254
-- Data for Name: class_change_logs; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.class_change_logs (id, class_id, actor_user_id, change_type, reason, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5899 (class 0 OID 16877)
-- Dependencies: 292
-- Data for Name: class_feedback_answers; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.class_feedback_answers (id, class_feedback_id, question_id, rating_value, text_value) FROM stdin;
\.


--
-- TOC entry 5893 (class 0 OID 16841)
-- Dependencies: 286
-- Data for Name: class_feedbacks; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.class_feedbacks (id, class_id, schedule_id, student_id, feedback_form_id, feedback_form_version, rating, comment, submitted_at, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5855 (class 0 OID 16599)
-- Dependencies: 248
-- Data for Name: class_participations; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.class_participations (id, class_id, student_id, status, change_count, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5853 (class 0 OID 16586)
-- Dependencies: 246
-- Data for Name: class_schedules; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.class_schedules (id, class_id, start_time, end_time, recap_content, recap_attachments, recap_sent_at, is_completed, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5847 (class 0 OID 16543)
-- Dependencies: 240
-- Data for Name: class_types; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.class_types (id, code, name, description, is_paid, is_public) FROM stdin;
\.


--
-- TOC entry 5851 (class 0 OID 16572)
-- Dependencies: 244
-- Data for Name: classes; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.classes (id, class_type_id, instructor_id, service_id, feedback_form_id, status, price, title, description, thumbnail, target_student_count, confirmed_at, confirmed_by, registration_deadline, requires_payment_before_confirm, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5931 (class 0 OID 17074)
-- Dependencies: 324
-- Data for Name: coaching_assignments; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.coaching_assignments (id, student_id, instructor_id, consultant_user_id, reason, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5937 (class 0 OID 17113)
-- Dependencies: 330
-- Data for Name: complaint_resolutions; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.complaint_resolutions (id, complaint_id, resolution_note, customer_satisfied, friendliness_rating, support_rating, additional_comment, created_by, created_at) FROM stdin;
\.


--
-- TOC entry 5935 (class 0 OID 17099)
-- Dependencies: 328
-- Data for Name: complaints; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.complaints (id, student_id, class_id, category, description, status, assigned_staff_id, created_at, updated_at, resolved_at) FROM stdin;
\.


--
-- TOC entry 5915 (class 0 OID 16979)
-- Dependencies: 308
-- Data for Name: disc_answers; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.disc_answers (id, disc_test_attempt_id, question_id, option_id) FROM stdin;
\.


--
-- TOC entry 5919 (class 0 OID 16998)
-- Dependencies: 312
-- Data for Name: disc_groups; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.disc_groups (id, type, name, owner_user_id, created_at) FROM stdin;
\.


--
-- TOC entry 5907 (class 0 OID 16931)
-- Dependencies: 300
-- Data for Name: disc_options; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.disc_options (id, question_id, content, disc_factor, weight, is_deleted) FROM stdin;
1	1	Quyết đoán hành động để giải quyết ngay lập tức	D	1	f
2	1	Lạc quan và tìm kiếm sự ủng hộ từ người khác	I	1	f
3	1	Kiên nhẫn quan sát và chờ đợi thời cơ	S	1	f
4	1	Phân tích kỹ lưỡng nguyên nhân và rủi ro	C	1	f
5	2	Nói thẳng thắn, đi vào trọng tâm vấn đề	D	1	f
6	2	Nói nhiều, thích kể chuyện và tạo không khí	I	1	f
7	2	Lắng nghe nhiều hơn nói, tránh xung đột	S	1	f
8	2	Nói dựa trên số liệu và logic chặt chẽ	C	1	f
9	3	Quyết đoán hành động để giải quyết ngay lập tức	D	1	f
10	3	Lạc quan và tìm kiếm sự ủng hộ từ người khác	I	1	f
11	3	Kiên nhẫn quan sát và chờ đợi thời cơ	S	1	f
12	3	Phân tích kỹ lưỡng nguyên nhân và rủi ro	C	1	f
13	4	Nói thẳng thắn, đi vào trọng tâm vấn đề	D	1	f
14	4	Nói nhiều, thích kể chuyện và tạo không khí	I	1	f
15	4	Lắng nghe nhiều hơn nói, tránh xung đột	S	1	f
16	4	Nói dựa trên số liệu và logic chặt chẽ	C	1	f
\.


--
-- TOC entry 5909 (class 0 OID 16941)
-- Dependencies: 302
-- Data for Name: disc_question_import_logs; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.disc_question_import_logs (id, disc_test_id, file_name, imported_by, total_questions, success_count, failed_count, created_at) FROM stdin;
\.


--
-- TOC entry 5905 (class 0 OID 16917)
-- Dependencies: 298
-- Data for Name: disc_questions; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.disc_questions (id, disc_test_id, content, order_index, status, required, created_at, updated_at, code) FROM stdin;
1	2	Khi đối mặt với khó khăn, phản ứng đầu tiên của bạn là gì?	1	active	t	2026-01-16 20:09:06.522924+07	2026-01-16 20:09:06.522924+07	Q01
2	2	Trong giao tiếp nhóm, phong cách của bạn thường là?	2	active	t	2026-01-16 20:09:06.522924+07	2026-01-16 20:09:06.522924+07	Q02
3	3	Khi đối mặt với khó khăn, phản ứng đầu tiên của bạn là gì?	1	active	t	2026-01-16 20:49:56.315939+07	2026-01-16 20:49:56.315939+07	Q01
4	3	Trong giao tiếp nhóm, phong cách của bạn thường là?	2	active	t	2026-01-16 20:49:56.315939+07	2026-01-16 20:49:56.315939+07	Q02
\.


--
-- TOC entry 5917 (class 0 OID 16987)
-- Dependencies: 310
-- Data for Name: disc_result_payments; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.disc_result_payments (id, disc_test_attempt_id, payment_transaction_id, paid_amount, unlocked_level, paid_at) FROM stdin;
\.


--
-- TOC entry 5911 (class 0 OID 16952)
-- Dependencies: 304
-- Data for Name: disc_scoring_rules; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.disc_scoring_rules (id, disc_test_id, version, rule_config, is_active, created_by, created_at) FROM stdin;
\.


--
-- TOC entry 5913 (class 0 OID 16964)
-- Dependencies: 306
-- Data for Name: disc_test_attempts; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.disc_test_attempts (id, disc_test_id, participant_type, participant_id, status, raw_score, basic_result, detailed_result, result_level, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5903 (class 0 OID 16899)
-- Dependencies: 296
-- Data for Name: disc_tests; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.disc_tests (id, code, title, description, target_type, parent_template_id, version, status, access_level, price, is_active, created_at, updated_at) FROM stdin;
2	DISC-TEST-001	Trắc nghiệm DISC (Phiên bản mới)	Mô tả đã chỉnh sửa	student	\N	1	draft	free	0	t	2026-01-16 17:11:01.047898+07	2026-01-16 17:11:01.047898+07
3	DISC-TEST-001-v2	Trắc nghiệm DISC (Phiên bản mới) (Copy v2)	Mô tả đã chỉnh sửa	student	2	2	draft	free	0	t	2026-01-16 20:49:56.315939+07	2026-01-16 20:49:56.315939+07
\.


--
-- TOC entry 5841 (class 0 OID 16497)
-- Dependencies: 234
-- Data for Name: feature_flags; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.feature_flags (id, feature_key, is_enabled, environment, description, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5897 (class 0 OID 16866)
-- Dependencies: 290
-- Data for Name: feedback_form_questions; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.feedback_form_questions (id, feedback_form_id, content, question_type, order_index) FROM stdin;
\.


--
-- TOC entry 5895 (class 0 OID 16853)
-- Dependencies: 288
-- Data for Name: feedback_forms; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.feedback_forms (id, code, name, applies_to, version, is_active, created_at) FROM stdin;
\.


--
-- TOC entry 5871 (class 0 OID 16702)
-- Dependencies: 264
-- Data for Name: instructor_applications; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.instructor_applications (id, user_id, status, cv_check_result, created_at, updated_at) FROM stdin;
1	6	pending	\N	2026-01-14 11:37:09.637154+07	2026-01-14 11:37:09.637154+07
\.


--
-- TOC entry 5875 (class 0 OID 16727)
-- Dependencies: 268
-- Data for Name: instructor_availabilities; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.instructor_availabilities (id, instructor_id, start_time, end_time, is_locked, created_at) FROM stdin;
\.


--
-- TOC entry 5873 (class 0 OID 16715)
-- Dependencies: 266
-- Data for Name: instructor_evaluations; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.instructor_evaluations (id, application_id, reviewer_user_id, score, comment, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5901 (class 0 OID 16887)
-- Dependencies: 294
-- Data for Name: instructor_internal_ratings; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.instructor_internal_ratings (id, instructor_id, score_change, reason, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5845 (class 0 OID 16527)
-- Dependencies: 238
-- Data for Name: instructor_profiles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.instructor_profiles (id, user_id, cv_url, teaching_status, internal_rating_score, can_be_assigned_class, created_at, updated_at, full_name, phone, avatar) FROM stdin;
1	6	https://drive.google.com/file/d/example-cv-id/view	pending	0.0	f	2026-01-14 11:37:09.637154+07	2026-01-14 11:37:09.637154+07	Nguyễn Văn Thầy	0909123456	\N
\.


--
-- TOC entry 5939 (class 0 OID 17126)
-- Dependencies: 332
-- Data for Name: instructor_rating_alerts; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.instructor_rating_alerts (id, instructor_id, avg_rating, window_size, threshold, status, detected_at, last_notified_at, resolved_at) FROM stdin;
\.


--
-- TOC entry 5951 (class 0 OID 17194)
-- Dependencies: 344
-- Data for Name: internal_questions; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.internal_questions (id, test_bank_id, content, options, correct_option) FROM stdin;
\.


--
-- TOC entry 5953 (class 0 OID 17204)
-- Dependencies: 346
-- Data for Name: internal_test_attempts; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.internal_test_attempts (id, instructor_id, test_bank_id, score, is_passed, attempt_at) FROM stdin;
\.


--
-- TOC entry 5949 (class 0 OID 17184)
-- Dependencies: 342
-- Data for Name: internal_test_banks; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.internal_test_banks (id, topic_id, title, pass_score, total_questions) FROM stdin;
\.


--
-- TOC entry 5956 (class 0 OID 17739)
-- Dependencies: 349
-- Data for Name: invalidated_tokens; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.invalidated_tokens (id, expiry_time) FROM stdin;
\.


--
-- TOC entry 5933 (class 0 OID 17086)
-- Dependencies: 326
-- Data for Name: notifications; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.notifications (id, user_id, title, content, is_read, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5958 (class 0 OID 17748)
-- Dependencies: 351
-- Data for Name: password_reset_tokens; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.password_reset_tokens (id, token, user_id, expiry_time, created_at) FROM stdin;
\.


--
-- TOC entry 5881 (class 0 OID 16766)
-- Dependencies: 274
-- Data for Name: payment_transactions; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.payment_transactions (id, student_id, voucher_issuance_id, class_id, referral_code_id, amount, transaction_type, status, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5831 (class 0 OID 16423)
-- Dependencies: 224
-- Data for Name: permissions; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.permissions (id, code, description, created_at, updated_at, name) FROM stdin;
1	DISC_TEMPLATE_CREATE	Quyền tạo mới bài test DISC	2026-01-16 16:47:10.061108+07	2026-01-16 16:47:10.061108+07	Tạo Template DISC
2	DISC_TEMPLATE_UPDATE	Quyền cập nhật bài test DISC	2026-01-16 16:47:10.061108+07	2026-01-16 16:47:10.061108+07	Sửa Template DISC
3	DISC_TEMPLATE_VIEW	Quyền xem danh sách bài test	2026-01-16 16:47:10.061108+07	2026-01-16 16:47:10.061108+07	Xem Template DISC
\.


--
-- TOC entry 5941 (class 0 OID 17137)
-- Dependencies: 334
-- Data for Name: recruitment_criteria; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.recruitment_criteria (id, content, type, is_active, created_at) FROM stdin;
\.


--
-- TOC entry 5943 (class 0 OID 17150)
-- Dependencies: 336
-- Data for Name: recruitment_sessions; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.recruitment_sessions (id, interviewer_user_id, candidate_application_id, type, start_time, end_time, status, meeting_link, result, note) FROM stdin;
\.


--
-- TOC entry 5925 (class 0 OID 17036)
-- Dependencies: 318
-- Data for Name: referral_campaigns; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.referral_campaigns (id, name, description, start_at, end_at, is_active, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5921 (class 0 OID 17010)
-- Dependencies: 314
-- Data for Name: referral_codes; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.referral_codes (id, code, owner_user_id, owner_role, is_active, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5923 (class 0 OID 17025)
-- Dependencies: 316
-- Data for Name: referral_events; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.referral_events (id, referral_code_id, referrer_user_id, referee_user_id, payment_transaction_id, event_type, created_at) FROM stdin;
\.


--
-- TOC entry 5927 (class 0 OID 17049)
-- Dependencies: 320
-- Data for Name: referral_reward_rules; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.referral_reward_rules (id, campaign_id, beneficiary_type, reward_type, reward_value, condition_json, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5929 (class 0 OID 17063)
-- Dependencies: 322
-- Data for Name: referral_rewards; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.referral_rewards (id, referral_event_id, reward_type, voucher_issuance_id, granted_at, beneficiary_user_id, beneficiary_role, reward_value, is_settled, settled_at) FROM stdin;
\.


--
-- TOC entry 5885 (class 0 OID 16794)
-- Dependencies: 278
-- Data for Name: refund_decisions; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.refund_decisions (id, refund_request_id, staff_user_id, decision_type, approved_amount, approved_percent, decision_note, decided_at) FROM stdin;
\.


--
-- TOC entry 5891 (class 0 OID 16829)
-- Dependencies: 284
-- Data for Name: refund_payout_batches; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.refund_payout_batches (id, period_month, status, exported_file_url, imported_result_file_url, created_by, created_at, closed_at) FROM stdin;
\.


--
-- TOC entry 5887 (class 0 OID 16805)
-- Dependencies: 280
-- Data for Name: refund_payouts; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.refund_payouts (id, refund_decision_id, amount, payout_method, payout_status, payout_batch_id, processed_by, processed_at, proof_file_url) FROM stdin;
\.


--
-- TOC entry 5883 (class 0 OID 16780)
-- Dependencies: 276
-- Data for Name: refund_requests; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.refund_requests (id, payment_transaction_id, requester_user_id, reason, request_type, status, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5889 (class 0 OID 16817)
-- Dependencies: 282
-- Data for Name: refund_transactions; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.refund_transactions (id, payment_transaction_id, refund_decision_id, amount, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5833 (class 0 OID 16446)
-- Dependencies: 226
-- Data for Name: role_permissions; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.role_permissions (role_id, permission_id, created_at, updated_at) FROM stdin;
1	1	2026-01-16 16:48:06.752466+07	2026-01-16 16:48:06.752466+07
1	2	2026-01-16 19:42:59.330106+07	2026-01-16 19:42:59.330106+07
\.


--
-- TOC entry 5829 (class 0 OID 16408)
-- Dependencies: 222
-- Data for Name: roles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.roles (id, name, description, is_system_role, created_at, updated_at) FROM stdin;
1	ADMIN	System Administrator	t	2026-01-11 21:41:39.499674+07	2026-01-11 21:41:39.499674+07
2	STUDENT	Học viên cá nhân	t	2026-01-14 10:24:28.322646+07	2026-01-14 10:24:28.322646+07
3	INSTRUCTOR	Giảng viên/Chuyên gia	t	2026-01-14 10:24:28.322646+07	2026-01-14 10:24:28.322646+07
\.


--
-- TOC entry 5849 (class 0 OID 16556)
-- Dependencies: 242
-- Data for Name: services; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.services (id, code, name, description, class_type_id, default_price, target_student_count, min_student_count, is_public, is_active, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5863 (class 0 OID 16654)
-- Dependencies: 256
-- Data for Name: slot_locks; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.slot_locks (id, class_id, student_id, lock_type, expired_at, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5955 (class 0 OID 17706)
-- Dependencies: 348
-- Data for Name: social_accounts; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.social_accounts (id, provider, provider_id, email, user_id) FROM stdin;
2	google	116357994032886602135	beanmtd@gmail.com	4
\.


--
-- TOC entry 5843 (class 0 OID 16513)
-- Dependencies: 236
-- Data for Name: student_profiles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.student_profiles (id, user_id, full_name, phone, status, created_at, updated_at, avatar) FROM stdin;
1	3	Nguyen Van A	0988123456	active	2026-01-14 10:24:38.22765+07	2026-01-14 10:24:38.22765+07	\N
2	4	Tường Minh Đỗ	\N	active	2026-01-14 10:38:24.203528+07	2026-01-14 10:38:24.203528+07	\N
3	5	Nguyen Van b	0988123455	active	2026-01-14 11:35:13.962409+07	2026-01-14 11:35:13.962409+07	\N
4	7	Đỗ Tường Minh	0987654321	active	2026-01-15 21:53:01.626558+07	2026-01-15 21:53:01.626558+07	\N
\.


--
-- TOC entry 5857 (class 0 OID 16613)
-- Dependencies: 250
-- Data for Name: student_schedule_attendances; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.student_schedule_attendances (id, schedule_id, student_id, is_checked_in, check_in_time, check_in_method, note, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5839 (class 0 OID 16482)
-- Dependencies: 232
-- Data for Name: system_rules; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.system_rules (id, rule_key, rule_value, description, is_active, updated_by, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5867 (class 0 OID 16679)
-- Dependencies: 260
-- Data for Name: training_attendances; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.training_attendances (id, training_session_id, instructor_id, attended, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5945 (class 0 OID 17163)
-- Dependencies: 338
-- Data for Name: training_programs; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.training_programs (id, title, description, is_active) FROM stdin;
\.


--
-- TOC entry 5865 (class 0 OID 16667)
-- Dependencies: 258
-- Data for Name: training_sessions; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.training_sessions (id, title, start_time, end_time, meeting_link, topic_id, capacity, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5869 (class 0 OID 16690)
-- Dependencies: 262
-- Data for Name: training_test_attempts; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.training_test_attempts (id, instructor_id, attempt_no, score, is_passed, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5947 (class 0 OID 17174)
-- Dependencies: 340
-- Data for Name: training_topics; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.training_topics (id, program_id, title, order_index, duration_minutes, description) FROM stdin;
\.


--
-- TOC entry 5837 (class 0 OID 16468)
-- Dependencies: 230
-- Data for Name: user_invitations; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.user_invitations (id, email, invited_role_id, invited_by, invite_token, expires_at, accepted_at, status, created_at) FROM stdin;
\.


--
-- TOC entry 5832 (class 0 OID 16436)
-- Dependencies: 225
-- Data for Name: user_roles; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.user_roles (user_id, role_id, assigned_at, created_at, updated_at) FROM stdin;
1	1	2026-01-11 21:41:39.499674+07	2026-01-11 21:41:39.499674+07	2026-01-11 21:41:39.499674+07
3	2	2026-01-14 10:24:38.22765+07	2026-01-14 10:24:38.22765+07	2026-01-14 10:24:38.22765+07
4	2	2026-01-14 10:38:24.203528+07	2026-01-14 10:38:24.203528+07	2026-01-14 10:38:24.203528+07
5	2	2026-01-14 11:35:13.962409+07	2026-01-14 11:35:13.962409+07	2026-01-14 11:35:13.962409+07
6	3	2026-01-14 11:37:09.637154+07	2026-01-14 11:37:09.637154+07	2026-01-14 11:37:09.637154+07
7	2	2026-01-15 21:53:01.626558+07	2026-01-15 21:53:01.626558+07	2026-01-15 21:53:01.626558+07
\.


--
-- TOC entry 5827 (class 0 OID 16390)
-- Dependencies: 220
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.users (id, email, password_hash, status, must_change_password, password_set_at, last_login_at, created_at, updated_at) FROM stdin;
3	nguyenvana@gmail.com	$2a$10$96GS6QxAa5IoUP1Wzs9EgOnl.y3KeHe067.zYoYSliGBJHy2C2fce	active	f	\N	\N	2026-01-14 10:24:38.22765+07	2026-01-14 10:24:38.22765+07
4	beanmtd@gmail.com		active	f	\N	\N	2026-01-14 10:38:24.203528+07	2026-01-14 10:38:24.203528+07
6	giangvien.test01@gmail.com	$2a$10$ootFWX485hJrw7SpLd5MpOJMJtf6OPoU95BZKc.areT.pZrDsS2D.	active	f	\N	2026-01-14 15:51:57.819541+07	2026-01-14 11:37:09.637154+07	2026-01-14 11:37:09.637154+07
7	minhdtth02627@gmail.com	$2a$10$5i4ZyRwGXJ.xFMFuxvhdVu6e00sA.uPvYUEotut49RTNyXKfsipYe	active	f	\N	2026-01-15 21:53:41.831538+07	2026-01-15 21:53:01.626558+07	2026-01-15 21:53:01.626558+07
5	nguyenvanb@gmail.com	$2a$10$1UCT99h51lJCqbyezD2W4OWeiXcsuKAZDdruR3IA9Xekdl2uHfABa	active	f	2026-01-16 00:59:29.646572+07	2026-01-16 17:11:22.691073+07	2026-01-14 11:35:13.962409+07	2026-01-14 11:35:13.962409+07
1	admin@goalin.com	$2a$10$YOgyn0ClML/OQ.tHoa6hiO.T/7KhSkfOhnlB1NIe6gucpNWHALxGe	active	f	\N	2026-01-16 20:49:41.584741+07	2026-01-11 21:41:39.499674+07	2026-01-11 21:41:39.499674+07
\.


--
-- TOC entry 5879 (class 0 OID 16754)
-- Dependencies: 272
-- Data for Name: voucher_issuances; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.voucher_issuances (id, voucher_id, student_id, issued_reason, used_at, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5877 (class 0 OID 16737)
-- Dependencies: 270
-- Data for Name: vouchers; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.vouchers (id, code, discount_type, discount_value, valid_from, valid_to, status, usage_limit, used_count, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 5859 (class 0 OID 16629)
-- Dependencies: 252
-- Data for Name: workshop_proposals; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.workshop_proposals (id, instructor_id, topic, description, proposed_date, duration_minutes, outline, status, rejection_reason, approved_class_id, created_at, updated_at) FROM stdin;
\.


--
-- TOC entry 6029 (class 0 OID 0)
-- Dependencies: 227
-- Name: audit_logs_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.audit_logs_id_seq', 1, false);


--
-- TOC entry 6030 (class 0 OID 0)
-- Dependencies: 253
-- Name: class_change_logs_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.class_change_logs_id_seq', 1, false);


--
-- TOC entry 6031 (class 0 OID 0)
-- Dependencies: 291
-- Name: class_feedback_answers_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.class_feedback_answers_id_seq', 1, false);


--
-- TOC entry 6032 (class 0 OID 0)
-- Dependencies: 285
-- Name: class_feedbacks_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.class_feedbacks_id_seq', 1, false);


--
-- TOC entry 6033 (class 0 OID 0)
-- Dependencies: 247
-- Name: class_participations_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.class_participations_id_seq', 1, false);


--
-- TOC entry 6034 (class 0 OID 0)
-- Dependencies: 245
-- Name: class_schedules_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.class_schedules_id_seq', 1, false);


--
-- TOC entry 6035 (class 0 OID 0)
-- Dependencies: 239
-- Name: class_types_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.class_types_id_seq', 1, false);


--
-- TOC entry 6036 (class 0 OID 0)
-- Dependencies: 243
-- Name: classes_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.classes_id_seq', 1, false);


--
-- TOC entry 6037 (class 0 OID 0)
-- Dependencies: 323
-- Name: coaching_assignments_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.coaching_assignments_id_seq', 1, false);


--
-- TOC entry 6038 (class 0 OID 0)
-- Dependencies: 329
-- Name: complaint_resolutions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.complaint_resolutions_id_seq', 1, false);


--
-- TOC entry 6039 (class 0 OID 0)
-- Dependencies: 327
-- Name: complaints_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.complaints_id_seq', 1, false);


--
-- TOC entry 6040 (class 0 OID 0)
-- Dependencies: 307
-- Name: disc_answers_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.disc_answers_id_seq', 1, false);


--
-- TOC entry 6041 (class 0 OID 0)
-- Dependencies: 311
-- Name: disc_groups_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.disc_groups_id_seq', 1, false);


--
-- TOC entry 6042 (class 0 OID 0)
-- Dependencies: 299
-- Name: disc_options_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.disc_options_id_seq', 16, true);


--
-- TOC entry 6043 (class 0 OID 0)
-- Dependencies: 301
-- Name: disc_question_import_logs_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.disc_question_import_logs_id_seq', 1, false);


--
-- TOC entry 6044 (class 0 OID 0)
-- Dependencies: 297
-- Name: disc_questions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.disc_questions_id_seq', 4, true);


--
-- TOC entry 6045 (class 0 OID 0)
-- Dependencies: 309
-- Name: disc_result_payments_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.disc_result_payments_id_seq', 1, false);


--
-- TOC entry 6046 (class 0 OID 0)
-- Dependencies: 303
-- Name: disc_scoring_rules_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.disc_scoring_rules_id_seq', 1, false);


--
-- TOC entry 6047 (class 0 OID 0)
-- Dependencies: 305
-- Name: disc_test_attempts_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.disc_test_attempts_id_seq', 1, false);


--
-- TOC entry 6048 (class 0 OID 0)
-- Dependencies: 295
-- Name: disc_tests_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.disc_tests_id_seq', 3, true);


--
-- TOC entry 6049 (class 0 OID 0)
-- Dependencies: 233
-- Name: feature_flags_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.feature_flags_id_seq', 1, false);


--
-- TOC entry 6050 (class 0 OID 0)
-- Dependencies: 289
-- Name: feedback_form_questions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.feedback_form_questions_id_seq', 1, false);


--
-- TOC entry 6051 (class 0 OID 0)
-- Dependencies: 287
-- Name: feedback_forms_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.feedback_forms_id_seq', 1, false);


--
-- TOC entry 6052 (class 0 OID 0)
-- Dependencies: 263
-- Name: instructor_applications_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.instructor_applications_id_seq', 1, true);


--
-- TOC entry 6053 (class 0 OID 0)
-- Dependencies: 267
-- Name: instructor_availabilities_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.instructor_availabilities_id_seq', 1, false);


--
-- TOC entry 6054 (class 0 OID 0)
-- Dependencies: 265
-- Name: instructor_evaluations_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.instructor_evaluations_id_seq', 1, false);


--
-- TOC entry 6055 (class 0 OID 0)
-- Dependencies: 293
-- Name: instructor_internal_ratings_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.instructor_internal_ratings_id_seq', 1, false);


--
-- TOC entry 6056 (class 0 OID 0)
-- Dependencies: 237
-- Name: instructor_profiles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.instructor_profiles_id_seq', 1, true);


--
-- TOC entry 6057 (class 0 OID 0)
-- Dependencies: 331
-- Name: instructor_rating_alerts_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.instructor_rating_alerts_id_seq', 1, false);


--
-- TOC entry 6058 (class 0 OID 0)
-- Dependencies: 343
-- Name: internal_questions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.internal_questions_id_seq', 1, false);


--
-- TOC entry 6059 (class 0 OID 0)
-- Dependencies: 345
-- Name: internal_test_attempts_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.internal_test_attempts_id_seq', 1, false);


--
-- TOC entry 6060 (class 0 OID 0)
-- Dependencies: 341
-- Name: internal_test_banks_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.internal_test_banks_id_seq', 1, false);


--
-- TOC entry 6061 (class 0 OID 0)
-- Dependencies: 325
-- Name: notifications_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.notifications_id_seq', 1, false);


--
-- TOC entry 6062 (class 0 OID 0)
-- Dependencies: 350
-- Name: password_reset_tokens_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.password_reset_tokens_id_seq', 4, true);


--
-- TOC entry 6063 (class 0 OID 0)
-- Dependencies: 273
-- Name: payment_transactions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.payment_transactions_id_seq', 1, false);


--
-- TOC entry 6064 (class 0 OID 0)
-- Dependencies: 223
-- Name: permissions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.permissions_id_seq', 3, true);


--
-- TOC entry 6065 (class 0 OID 0)
-- Dependencies: 333
-- Name: recruitment_criteria_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.recruitment_criteria_id_seq', 1, false);


--
-- TOC entry 6066 (class 0 OID 0)
-- Dependencies: 335
-- Name: recruitment_sessions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.recruitment_sessions_id_seq', 1, false);


--
-- TOC entry 6067 (class 0 OID 0)
-- Dependencies: 317
-- Name: referral_campaigns_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.referral_campaigns_id_seq', 1, false);


--
-- TOC entry 6068 (class 0 OID 0)
-- Dependencies: 313
-- Name: referral_codes_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.referral_codes_id_seq', 1, false);


--
-- TOC entry 6069 (class 0 OID 0)
-- Dependencies: 315
-- Name: referral_events_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.referral_events_id_seq', 1, false);


--
-- TOC entry 6070 (class 0 OID 0)
-- Dependencies: 319
-- Name: referral_reward_rules_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.referral_reward_rules_id_seq', 1, false);


--
-- TOC entry 6071 (class 0 OID 0)
-- Dependencies: 321
-- Name: referral_rewards_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.referral_rewards_id_seq', 1, false);


--
-- TOC entry 6072 (class 0 OID 0)
-- Dependencies: 277
-- Name: refund_decisions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.refund_decisions_id_seq', 1, false);


--
-- TOC entry 6073 (class 0 OID 0)
-- Dependencies: 283
-- Name: refund_payout_batches_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.refund_payout_batches_id_seq', 1, false);


--
-- TOC entry 6074 (class 0 OID 0)
-- Dependencies: 279
-- Name: refund_payouts_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.refund_payouts_id_seq', 1, false);


--
-- TOC entry 6075 (class 0 OID 0)
-- Dependencies: 275
-- Name: refund_requests_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.refund_requests_id_seq', 1, false);


--
-- TOC entry 6076 (class 0 OID 0)
-- Dependencies: 281
-- Name: refund_transactions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.refund_transactions_id_seq', 1, false);


--
-- TOC entry 6077 (class 0 OID 0)
-- Dependencies: 221
-- Name: roles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.roles_id_seq', 3, true);


--
-- TOC entry 6078 (class 0 OID 0)
-- Dependencies: 241
-- Name: services_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.services_id_seq', 1, false);


--
-- TOC entry 6079 (class 0 OID 0)
-- Dependencies: 255
-- Name: slot_locks_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.slot_locks_id_seq', 1, false);


--
-- TOC entry 6080 (class 0 OID 0)
-- Dependencies: 347
-- Name: social_accounts_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.social_accounts_id_seq', 2, true);


--
-- TOC entry 6081 (class 0 OID 0)
-- Dependencies: 235
-- Name: student_profiles_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.student_profiles_id_seq', 4, true);


--
-- TOC entry 6082 (class 0 OID 0)
-- Dependencies: 249
-- Name: student_schedule_attendances_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.student_schedule_attendances_id_seq', 1, false);


--
-- TOC entry 6083 (class 0 OID 0)
-- Dependencies: 231
-- Name: system_rules_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.system_rules_id_seq', 1, false);


--
-- TOC entry 6084 (class 0 OID 0)
-- Dependencies: 259
-- Name: training_attendances_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.training_attendances_id_seq', 1, false);


--
-- TOC entry 6085 (class 0 OID 0)
-- Dependencies: 337
-- Name: training_programs_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.training_programs_id_seq', 1, false);


--
-- TOC entry 6086 (class 0 OID 0)
-- Dependencies: 257
-- Name: training_sessions_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.training_sessions_id_seq', 1, false);


--
-- TOC entry 6087 (class 0 OID 0)
-- Dependencies: 261
-- Name: training_test_attempts_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.training_test_attempts_id_seq', 1, false);


--
-- TOC entry 6088 (class 0 OID 0)
-- Dependencies: 339
-- Name: training_topics_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.training_topics_id_seq', 1, false);


--
-- TOC entry 6089 (class 0 OID 0)
-- Dependencies: 229
-- Name: user_invitations_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.user_invitations_id_seq', 1, false);


--
-- TOC entry 6090 (class 0 OID 0)
-- Dependencies: 219
-- Name: users_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.users_id_seq', 7, true);


--
-- TOC entry 6091 (class 0 OID 0)
-- Dependencies: 271
-- Name: voucher_issuances_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.voucher_issuances_id_seq', 1, false);


--
-- TOC entry 6092 (class 0 OID 0)
-- Dependencies: 269
-- Name: vouchers_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.vouchers_id_seq', 1, false);


--
-- TOC entry 6093 (class 0 OID 0)
-- Dependencies: 251
-- Name: workshop_proposals_id_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.workshop_proposals_id_seq', 1, false);


--
-- TOC entry 5429 (class 2606 OID 16466)
-- Name: audit_logs audit_logs_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.audit_logs
    ADD CONSTRAINT audit_logs_pkey PRIMARY KEY (id);


--
-- TOC entry 5469 (class 2606 OID 16652)
-- Name: class_change_logs class_change_logs_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_change_logs
    ADD CONSTRAINT class_change_logs_pkey PRIMARY KEY (id);


--
-- TOC entry 5509 (class 2606 OID 16885)
-- Name: class_feedback_answers class_feedback_answers_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_feedback_answers
    ADD CONSTRAINT class_feedback_answers_pkey PRIMARY KEY (id);


--
-- TOC entry 5503 (class 2606 OID 16851)
-- Name: class_feedbacks class_feedbacks_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_feedbacks
    ADD CONSTRAINT class_feedbacks_pkey PRIMARY KEY (id);


--
-- TOC entry 5461 (class 2606 OID 16611)
-- Name: class_participations class_participations_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_participations
    ADD CONSTRAINT class_participations_pkey PRIMARY KEY (id);


--
-- TOC entry 5459 (class 2606 OID 16597)
-- Name: class_schedules class_schedules_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_schedules
    ADD CONSTRAINT class_schedules_pkey PRIMARY KEY (id);


--
-- TOC entry 5451 (class 2606 OID 16554)
-- Name: class_types class_types_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_types
    ADD CONSTRAINT class_types_pkey PRIMARY KEY (id);


--
-- TOC entry 5457 (class 2606 OID 16584)
-- Name: classes classes_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.classes
    ADD CONSTRAINT classes_pkey PRIMARY KEY (id);


--
-- TOC entry 5545 (class 2606 OID 17084)
-- Name: coaching_assignments coaching_assignments_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.coaching_assignments
    ADD CONSTRAINT coaching_assignments_pkey PRIMARY KEY (id);


--
-- TOC entry 5551 (class 2606 OID 17124)
-- Name: complaint_resolutions complaint_resolutions_complaint_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.complaint_resolutions
    ADD CONSTRAINT complaint_resolutions_complaint_id_key UNIQUE (complaint_id);


--
-- TOC entry 5553 (class 2606 OID 17122)
-- Name: complaint_resolutions complaint_resolutions_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.complaint_resolutions
    ADD CONSTRAINT complaint_resolutions_pkey PRIMARY KEY (id);


--
-- TOC entry 5549 (class 2606 OID 17111)
-- Name: complaints complaints_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.complaints
    ADD CONSTRAINT complaints_pkey PRIMARY KEY (id);


--
-- TOC entry 5527 (class 2606 OID 16985)
-- Name: disc_answers disc_answers_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_answers
    ADD CONSTRAINT disc_answers_pkey PRIMARY KEY (id);


--
-- TOC entry 5531 (class 2606 OID 17008)
-- Name: disc_groups disc_groups_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_groups
    ADD CONSTRAINT disc_groups_pkey PRIMARY KEY (id);


--
-- TOC entry 5519 (class 2606 OID 16939)
-- Name: disc_options disc_options_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_options
    ADD CONSTRAINT disc_options_pkey PRIMARY KEY (id);


--
-- TOC entry 5521 (class 2606 OID 16950)
-- Name: disc_question_import_logs disc_question_import_logs_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_question_import_logs
    ADD CONSTRAINT disc_question_import_logs_pkey PRIMARY KEY (id);


--
-- TOC entry 5517 (class 2606 OID 16929)
-- Name: disc_questions disc_questions_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_questions
    ADD CONSTRAINT disc_questions_pkey PRIMARY KEY (id);


--
-- TOC entry 5529 (class 2606 OID 16996)
-- Name: disc_result_payments disc_result_payments_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_result_payments
    ADD CONSTRAINT disc_result_payments_pkey PRIMARY KEY (id);


--
-- TOC entry 5523 (class 2606 OID 16962)
-- Name: disc_scoring_rules disc_scoring_rules_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_scoring_rules
    ADD CONSTRAINT disc_scoring_rules_pkey PRIMARY KEY (id);


--
-- TOC entry 5525 (class 2606 OID 16977)
-- Name: disc_test_attempts disc_test_attempts_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_test_attempts
    ADD CONSTRAINT disc_test_attempts_pkey PRIMARY KEY (id);


--
-- TOC entry 5513 (class 2606 OID 16915)
-- Name: disc_tests disc_tests_code_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_tests
    ADD CONSTRAINT disc_tests_code_key UNIQUE (code);


--
-- TOC entry 5515 (class 2606 OID 16913)
-- Name: disc_tests disc_tests_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_tests
    ADD CONSTRAINT disc_tests_pkey PRIMARY KEY (id);


--
-- TOC entry 5439 (class 2606 OID 16511)
-- Name: feature_flags feature_flags_feature_key_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.feature_flags
    ADD CONSTRAINT feature_flags_feature_key_key UNIQUE (feature_key);


--
-- TOC entry 5441 (class 2606 OID 16509)
-- Name: feature_flags feature_flags_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.feature_flags
    ADD CONSTRAINT feature_flags_pkey PRIMARY KEY (id);


--
-- TOC entry 5507 (class 2606 OID 16875)
-- Name: feedback_form_questions feedback_form_questions_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.feedback_form_questions
    ADD CONSTRAINT feedback_form_questions_pkey PRIMARY KEY (id);


--
-- TOC entry 5505 (class 2606 OID 16864)
-- Name: feedback_forms feedback_forms_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.feedback_forms
    ADD CONSTRAINT feedback_forms_pkey PRIMARY KEY (id);


--
-- TOC entry 5479 (class 2606 OID 16713)
-- Name: instructor_applications instructor_applications_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_applications
    ADD CONSTRAINT instructor_applications_pkey PRIMARY KEY (id);


--
-- TOC entry 5483 (class 2606 OID 16735)
-- Name: instructor_availabilities instructor_availabilities_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_availabilities
    ADD CONSTRAINT instructor_availabilities_pkey PRIMARY KEY (id);


--
-- TOC entry 5481 (class 2606 OID 16725)
-- Name: instructor_evaluations instructor_evaluations_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_evaluations
    ADD CONSTRAINT instructor_evaluations_pkey PRIMARY KEY (id);


--
-- TOC entry 5511 (class 2606 OID 16897)
-- Name: instructor_internal_ratings instructor_internal_ratings_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_internal_ratings
    ADD CONSTRAINT instructor_internal_ratings_pkey PRIMARY KEY (id);


--
-- TOC entry 5447 (class 2606 OID 16539)
-- Name: instructor_profiles instructor_profiles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_profiles
    ADD CONSTRAINT instructor_profiles_pkey PRIMARY KEY (id);


--
-- TOC entry 5449 (class 2606 OID 16541)
-- Name: instructor_profiles instructor_profiles_user_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_profiles
    ADD CONSTRAINT instructor_profiles_user_id_key UNIQUE (user_id);


--
-- TOC entry 5555 (class 2606 OID 17135)
-- Name: instructor_rating_alerts instructor_rating_alerts_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_rating_alerts
    ADD CONSTRAINT instructor_rating_alerts_pkey PRIMARY KEY (id);


--
-- TOC entry 5567 (class 2606 OID 17202)
-- Name: internal_questions internal_questions_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.internal_questions
    ADD CONSTRAINT internal_questions_pkey PRIMARY KEY (id);


--
-- TOC entry 5569 (class 2606 OID 17213)
-- Name: internal_test_attempts internal_test_attempts_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.internal_test_attempts
    ADD CONSTRAINT internal_test_attempts_pkey PRIMARY KEY (id);


--
-- TOC entry 5565 (class 2606 OID 17192)
-- Name: internal_test_banks internal_test_banks_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.internal_test_banks
    ADD CONSTRAINT internal_test_banks_pkey PRIMARY KEY (id);


--
-- TOC entry 5574 (class 2606 OID 17745)
-- Name: invalidated_tokens invalidated_tokens_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.invalidated_tokens
    ADD CONSTRAINT invalidated_tokens_pkey PRIMARY KEY (id);


--
-- TOC entry 5547 (class 2606 OID 17097)
-- Name: notifications notifications_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.notifications
    ADD CONSTRAINT notifications_pkey PRIMARY KEY (id);


--
-- TOC entry 5576 (class 2606 OID 17758)
-- Name: password_reset_tokens password_reset_tokens_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.password_reset_tokens
    ADD CONSTRAINT password_reset_tokens_pkey PRIMARY KEY (id);


--
-- TOC entry 5578 (class 2606 OID 17760)
-- Name: password_reset_tokens password_reset_tokens_token_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.password_reset_tokens
    ADD CONSTRAINT password_reset_tokens_token_key UNIQUE (token);


--
-- TOC entry 5491 (class 2606 OID 16778)
-- Name: payment_transactions payment_transactions_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.payment_transactions
    ADD CONSTRAINT payment_transactions_pkey PRIMARY KEY (id);


--
-- TOC entry 5421 (class 2606 OID 16435)
-- Name: permissions permissions_code_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.permissions
    ADD CONSTRAINT permissions_code_key UNIQUE (code);


--
-- TOC entry 5423 (class 2606 OID 16433)
-- Name: permissions permissions_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.permissions
    ADD CONSTRAINT permissions_pkey PRIMARY KEY (id);


--
-- TOC entry 5557 (class 2606 OID 17148)
-- Name: recruitment_criteria recruitment_criteria_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.recruitment_criteria
    ADD CONSTRAINT recruitment_criteria_pkey PRIMARY KEY (id);


--
-- TOC entry 5559 (class 2606 OID 17161)
-- Name: recruitment_sessions recruitment_sessions_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.recruitment_sessions
    ADD CONSTRAINT recruitment_sessions_pkey PRIMARY KEY (id);


--
-- TOC entry 5539 (class 2606 OID 17047)
-- Name: referral_campaigns referral_campaigns_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_campaigns
    ADD CONSTRAINT referral_campaigns_pkey PRIMARY KEY (id);


--
-- TOC entry 5533 (class 2606 OID 17023)
-- Name: referral_codes referral_codes_code_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_codes
    ADD CONSTRAINT referral_codes_code_key UNIQUE (code);


--
-- TOC entry 5535 (class 2606 OID 17021)
-- Name: referral_codes referral_codes_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_codes
    ADD CONSTRAINT referral_codes_pkey PRIMARY KEY (id);


--
-- TOC entry 5537 (class 2606 OID 17034)
-- Name: referral_events referral_events_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_events
    ADD CONSTRAINT referral_events_pkey PRIMARY KEY (id);


--
-- TOC entry 5541 (class 2606 OID 17061)
-- Name: referral_reward_rules referral_reward_rules_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_reward_rules
    ADD CONSTRAINT referral_reward_rules_pkey PRIMARY KEY (id);


--
-- TOC entry 5543 (class 2606 OID 17072)
-- Name: referral_rewards referral_rewards_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_rewards
    ADD CONSTRAINT referral_rewards_pkey PRIMARY KEY (id);


--
-- TOC entry 5495 (class 2606 OID 16803)
-- Name: refund_decisions refund_decisions_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_decisions
    ADD CONSTRAINT refund_decisions_pkey PRIMARY KEY (id);


--
-- TOC entry 5501 (class 2606 OID 16839)
-- Name: refund_payout_batches refund_payout_batches_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_payout_batches
    ADD CONSTRAINT refund_payout_batches_pkey PRIMARY KEY (id);


--
-- TOC entry 5497 (class 2606 OID 16815)
-- Name: refund_payouts refund_payouts_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_payouts
    ADD CONSTRAINT refund_payouts_pkey PRIMARY KEY (id);


--
-- TOC entry 5493 (class 2606 OID 16792)
-- Name: refund_requests refund_requests_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_requests
    ADD CONSTRAINT refund_requests_pkey PRIMARY KEY (id);


--
-- TOC entry 5499 (class 2606 OID 16827)
-- Name: refund_transactions refund_transactions_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_transactions
    ADD CONSTRAINT refund_transactions_pkey PRIMARY KEY (id);


--
-- TOC entry 5427 (class 2606 OID 16454)
-- Name: role_permissions role_permissions_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.role_permissions
    ADD CONSTRAINT role_permissions_pkey PRIMARY KEY (role_id, permission_id);


--
-- TOC entry 5417 (class 2606 OID 16421)
-- Name: roles roles_name_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT roles_name_key UNIQUE (name);


--
-- TOC entry 5419 (class 2606 OID 16419)
-- Name: roles roles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT roles_pkey PRIMARY KEY (id);


--
-- TOC entry 5453 (class 2606 OID 16570)
-- Name: services services_code_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.services
    ADD CONSTRAINT services_code_key UNIQUE (code);


--
-- TOC entry 5455 (class 2606 OID 16568)
-- Name: services services_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.services
    ADD CONSTRAINT services_pkey PRIMARY KEY (id);


--
-- TOC entry 5471 (class 2606 OID 16665)
-- Name: slot_locks slot_locks_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.slot_locks
    ADD CONSTRAINT slot_locks_pkey PRIMARY KEY (id);


--
-- TOC entry 5571 (class 2606 OID 17717)
-- Name: social_accounts social_accounts_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.social_accounts
    ADD CONSTRAINT social_accounts_pkey PRIMARY KEY (id);


--
-- TOC entry 5443 (class 2606 OID 16523)
-- Name: student_profiles student_profiles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.student_profiles
    ADD CONSTRAINT student_profiles_pkey PRIMARY KEY (id);


--
-- TOC entry 5445 (class 2606 OID 16525)
-- Name: student_profiles student_profiles_user_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.student_profiles
    ADD CONSTRAINT student_profiles_user_id_key UNIQUE (user_id);


--
-- TOC entry 5463 (class 2606 OID 16625)
-- Name: student_schedule_attendances student_schedule_attendances_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.student_schedule_attendances
    ADD CONSTRAINT student_schedule_attendances_pkey PRIMARY KEY (id);


--
-- TOC entry 5465 (class 2606 OID 16627)
-- Name: student_schedule_attendances student_schedule_attendances_schedule_id_student_id_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.student_schedule_attendances
    ADD CONSTRAINT student_schedule_attendances_schedule_id_student_id_key UNIQUE (schedule_id, student_id);


--
-- TOC entry 5435 (class 2606 OID 16493)
-- Name: system_rules system_rules_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.system_rules
    ADD CONSTRAINT system_rules_pkey PRIMARY KEY (id);


--
-- TOC entry 5437 (class 2606 OID 16495)
-- Name: system_rules system_rules_rule_key_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.system_rules
    ADD CONSTRAINT system_rules_rule_key_key UNIQUE (rule_key);


--
-- TOC entry 5475 (class 2606 OID 16688)
-- Name: training_attendances training_attendances_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.training_attendances
    ADD CONSTRAINT training_attendances_pkey PRIMARY KEY (id);


--
-- TOC entry 5561 (class 2606 OID 17172)
-- Name: training_programs training_programs_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.training_programs
    ADD CONSTRAINT training_programs_pkey PRIMARY KEY (id);


--
-- TOC entry 5473 (class 2606 OID 16677)
-- Name: training_sessions training_sessions_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.training_sessions
    ADD CONSTRAINT training_sessions_pkey PRIMARY KEY (id);


--
-- TOC entry 5477 (class 2606 OID 16700)
-- Name: training_test_attempts training_test_attempts_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.training_test_attempts
    ADD CONSTRAINT training_test_attempts_pkey PRIMARY KEY (id);


--
-- TOC entry 5563 (class 2606 OID 17182)
-- Name: training_topics training_topics_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.training_topics
    ADD CONSTRAINT training_topics_pkey PRIMARY KEY (id);


--
-- TOC entry 5431 (class 2606 OID 16480)
-- Name: user_invitations user_invitations_invite_token_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_invitations
    ADD CONSTRAINT user_invitations_invite_token_key UNIQUE (invite_token);


--
-- TOC entry 5433 (class 2606 OID 16478)
-- Name: user_invitations user_invitations_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_invitations
    ADD CONSTRAINT user_invitations_pkey PRIMARY KEY (id);


--
-- TOC entry 5425 (class 2606 OID 16445)
-- Name: user_roles user_roles_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_roles
    ADD CONSTRAINT user_roles_pkey PRIMARY KEY (user_id, role_id);


--
-- TOC entry 5413 (class 2606 OID 16406)
-- Name: users users_email_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_email_key UNIQUE (email);


--
-- TOC entry 5415 (class 2606 OID 16404)
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- TOC entry 5489 (class 2606 OID 16764)
-- Name: voucher_issuances voucher_issuances_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.voucher_issuances
    ADD CONSTRAINT voucher_issuances_pkey PRIMARY KEY (id);


--
-- TOC entry 5485 (class 2606 OID 16752)
-- Name: vouchers vouchers_code_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.vouchers
    ADD CONSTRAINT vouchers_code_key UNIQUE (code);


--
-- TOC entry 5487 (class 2606 OID 16750)
-- Name: vouchers vouchers_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.vouchers
    ADD CONSTRAINT vouchers_pkey PRIMARY KEY (id);


--
-- TOC entry 5467 (class 2606 OID 16640)
-- Name: workshop_proposals workshop_proposals_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_proposals
    ADD CONSTRAINT workshop_proposals_pkey PRIMARY KEY (id);


--
-- TOC entry 5572 (class 1259 OID 17746)
-- Name: idx_invalidated_tokens_expiry; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_invalidated_tokens_expiry ON public.invalidated_tokens USING btree (expiry_time);


--
-- TOC entry 5583 (class 2606 OID 17234)
-- Name: audit_logs fk_audit_actor; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.audit_logs
    ADD CONSTRAINT fk_audit_actor FOREIGN KEY (actor_user_id) REFERENCES public.users(id);


--
-- TOC entry 5660 (class 2606 OID 17629)
-- Name: coaching_assignments fk_ca_cons; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.coaching_assignments
    ADD CONSTRAINT fk_ca_cons FOREIGN KEY (consultant_user_id) REFERENCES public.users(id);


--
-- TOC entry 5661 (class 2606 OID 17624)
-- Name: coaching_assignments fk_ca_instr; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.coaching_assignments
    ADD CONSTRAINT fk_ca_instr FOREIGN KEY (instructor_id) REFERENCES public.instructor_profiles(id);


--
-- TOC entry 5662 (class 2606 OID 17619)
-- Name: coaching_assignments fk_ca_stud; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.coaching_assignments
    ADD CONSTRAINT fk_ca_stud FOREIGN KEY (student_id) REFERENCES public.student_profiles(id);


--
-- TOC entry 5602 (class 2606 OID 17329)
-- Name: class_change_logs fk_ccl_class; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_change_logs
    ADD CONSTRAINT fk_ccl_class FOREIGN KEY (class_id) REFERENCES public.classes(id);


--
-- TOC entry 5603 (class 2606 OID 17334)
-- Name: class_change_logs fk_ccl_user; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_change_logs
    ADD CONSTRAINT fk_ccl_user FOREIGN KEY (actor_user_id) REFERENCES public.users(id);


--
-- TOC entry 5629 (class 2606 OID 17464)
-- Name: class_feedbacks fk_cf_class; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_feedbacks
    ADD CONSTRAINT fk_cf_class FOREIGN KEY (class_id) REFERENCES public.classes(id);


--
-- TOC entry 5630 (class 2606 OID 17479)
-- Name: class_feedbacks fk_cf_form; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_feedbacks
    ADD CONSTRAINT fk_cf_form FOREIGN KEY (feedback_form_id) REFERENCES public.feedback_forms(id);


--
-- TOC entry 5631 (class 2606 OID 17469)
-- Name: class_feedbacks fk_cf_sch; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_feedbacks
    ADD CONSTRAINT fk_cf_sch FOREIGN KEY (schedule_id) REFERENCES public.class_schedules(id);


--
-- TOC entry 5632 (class 2606 OID 17474)
-- Name: class_feedbacks fk_cf_stud; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_feedbacks
    ADD CONSTRAINT fk_cf_stud FOREIGN KEY (student_id) REFERENCES public.student_profiles(id);


--
-- TOC entry 5634 (class 2606 OID 17489)
-- Name: class_feedback_answers fk_cfa_feed; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_feedback_answers
    ADD CONSTRAINT fk_cfa_feed FOREIGN KEY (class_feedback_id) REFERENCES public.class_feedbacks(id);


--
-- TOC entry 5635 (class 2606 OID 17494)
-- Name: class_feedback_answers fk_cfa_ques; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_feedback_answers
    ADD CONSTRAINT fk_cfa_ques FOREIGN KEY (question_id) REFERENCES public.feedback_form_questions(id);


--
-- TOC entry 5590 (class 2606 OID 17289)
-- Name: classes fk_cls_conf; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.classes
    ADD CONSTRAINT fk_cls_conf FOREIGN KEY (confirmed_by) REFERENCES public.users(id);


--
-- TOC entry 5591 (class 2606 OID 17284)
-- Name: classes fk_cls_fb; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.classes
    ADD CONSTRAINT fk_cls_fb FOREIGN KEY (feedback_form_id) REFERENCES public.feedback_forms(id);


--
-- TOC entry 5592 (class 2606 OID 17274)
-- Name: classes fk_cls_instr; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.classes
    ADD CONSTRAINT fk_cls_instr FOREIGN KEY (instructor_id) REFERENCES public.instructor_profiles(id);


--
-- TOC entry 5593 (class 2606 OID 17279)
-- Name: classes fk_cls_svc; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.classes
    ADD CONSTRAINT fk_cls_svc FOREIGN KEY (service_id) REFERENCES public.services(id);


--
-- TOC entry 5594 (class 2606 OID 17269)
-- Name: classes fk_cls_type; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.classes
    ADD CONSTRAINT fk_cls_type FOREIGN KEY (class_type_id) REFERENCES public.class_types(id);


--
-- TOC entry 5664 (class 2606 OID 17644)
-- Name: complaints fk_comp_class; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.complaints
    ADD CONSTRAINT fk_comp_class FOREIGN KEY (class_id) REFERENCES public.classes(id);


--
-- TOC entry 5665 (class 2606 OID 17649)
-- Name: complaints fk_comp_stf; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.complaints
    ADD CONSTRAINT fk_comp_stf FOREIGN KEY (assigned_staff_id) REFERENCES public.users(id);


--
-- TOC entry 5666 (class 2606 OID 17639)
-- Name: complaints fk_comp_stud; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.complaints
    ADD CONSTRAINT fk_comp_stud FOREIGN KEY (student_id) REFERENCES public.student_profiles(id);


--
-- TOC entry 5596 (class 2606 OID 17299)
-- Name: class_participations fk_cp_class; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_participations
    ADD CONSTRAINT fk_cp_class FOREIGN KEY (class_id) REFERENCES public.classes(id);


--
-- TOC entry 5597 (class 2606 OID 17304)
-- Name: class_participations fk_cp_stud; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_participations
    ADD CONSTRAINT fk_cp_stud FOREIGN KEY (student_id) REFERENCES public.student_profiles(id);


--
-- TOC entry 5667 (class 2606 OID 17654)
-- Name: complaint_resolutions fk_cr_comp; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.complaint_resolutions
    ADD CONSTRAINT fk_cr_comp FOREIGN KEY (complaint_id) REFERENCES public.complaints(id);


--
-- TOC entry 5668 (class 2606 OID 17659)
-- Name: complaint_resolutions fk_cr_user; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.complaint_resolutions
    ADD CONSTRAINT fk_cr_user FOREIGN KEY (created_by) REFERENCES public.users(id);


--
-- TOC entry 5595 (class 2606 OID 17294)
-- Name: class_schedules fk_cs_class; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.class_schedules
    ADD CONSTRAINT fk_cs_class FOREIGN KEY (class_id) REFERENCES public.classes(id);


--
-- TOC entry 5645 (class 2606 OID 17544)
-- Name: disc_answers fk_da_atmpt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_answers
    ADD CONSTRAINT fk_da_atmpt FOREIGN KEY (disc_test_attempt_id) REFERENCES public.disc_test_attempts(id);


--
-- TOC entry 5646 (class 2606 OID 17554)
-- Name: disc_answers fk_da_opt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_answers
    ADD CONSTRAINT fk_da_opt FOREIGN KEY (option_id) REFERENCES public.disc_options(id);


--
-- TOC entry 5647 (class 2606 OID 17549)
-- Name: disc_answers fk_da_ques; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_answers
    ADD CONSTRAINT fk_da_ques FOREIGN KEY (question_id) REFERENCES public.disc_questions(id);


--
-- TOC entry 5650 (class 2606 OID 17569)
-- Name: disc_groups fk_dg_owner; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_groups
    ADD CONSTRAINT fk_dg_owner FOREIGN KEY (owner_user_id) REFERENCES public.users(id);


--
-- TOC entry 5639 (class 2606 OID 17514)
-- Name: disc_options fk_do_ques; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_options
    ADD CONSTRAINT fk_do_ques FOREIGN KEY (question_id) REFERENCES public.disc_questions(id);


--
-- TOC entry 5638 (class 2606 OID 17509)
-- Name: disc_questions fk_dq_dt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_questions
    ADD CONSTRAINT fk_dq_dt FOREIGN KEY (disc_test_id) REFERENCES public.disc_tests(id);


--
-- TOC entry 5640 (class 2606 OID 17519)
-- Name: disc_question_import_logs fk_dqil_dt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_question_import_logs
    ADD CONSTRAINT fk_dqil_dt FOREIGN KEY (disc_test_id) REFERENCES public.disc_tests(id);


--
-- TOC entry 5641 (class 2606 OID 17524)
-- Name: disc_question_import_logs fk_dqil_user; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_question_import_logs
    ADD CONSTRAINT fk_dqil_user FOREIGN KEY (imported_by) REFERENCES public.users(id);


--
-- TOC entry 5648 (class 2606 OID 17559)
-- Name: disc_result_payments fk_drp_atmpt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_result_payments
    ADD CONSTRAINT fk_drp_atmpt FOREIGN KEY (disc_test_attempt_id) REFERENCES public.disc_test_attempts(id);


--
-- TOC entry 5649 (class 2606 OID 17564)
-- Name: disc_result_payments fk_drp_pt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_result_payments
    ADD CONSTRAINT fk_drp_pt FOREIGN KEY (payment_transaction_id) REFERENCES public.payment_transactions(id);


--
-- TOC entry 5642 (class 2606 OID 17529)
-- Name: disc_scoring_rules fk_dsr_dt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_scoring_rules
    ADD CONSTRAINT fk_dsr_dt FOREIGN KEY (disc_test_id) REFERENCES public.disc_tests(id);


--
-- TOC entry 5643 (class 2606 OID 17534)
-- Name: disc_scoring_rules fk_dsr_user; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_scoring_rules
    ADD CONSTRAINT fk_dsr_user FOREIGN KEY (created_by) REFERENCES public.users(id);


--
-- TOC entry 5637 (class 2606 OID 17504)
-- Name: disc_tests fk_dt_parent; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_tests
    ADD CONSTRAINT fk_dt_parent FOREIGN KEY (parent_template_id) REFERENCES public.disc_tests(id);


--
-- TOC entry 5644 (class 2606 OID 17539)
-- Name: disc_test_attempts fk_dta_dt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.disc_test_attempts
    ADD CONSTRAINT fk_dta_dt FOREIGN KEY (disc_test_id) REFERENCES public.disc_tests(id);


--
-- TOC entry 5633 (class 2606 OID 17484)
-- Name: feedback_form_questions fk_ffq_form; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.feedback_form_questions
    ADD CONSTRAINT fk_ffq_form FOREIGN KEY (feedback_form_id) REFERENCES public.feedback_forms(id);


--
-- TOC entry 5610 (class 2606 OID 17369)
-- Name: instructor_applications fk_ia_user; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_applications
    ADD CONSTRAINT fk_ia_user FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- TOC entry 5613 (class 2606 OID 17384)
-- Name: instructor_availabilities fk_iav_instr; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_availabilities
    ADD CONSTRAINT fk_iav_instr FOREIGN KEY (instructor_id) REFERENCES public.instructor_profiles(id);


--
-- TOC entry 5611 (class 2606 OID 17374)
-- Name: instructor_evaluations fk_ie_app; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_evaluations
    ADD CONSTRAINT fk_ie_app FOREIGN KEY (application_id) REFERENCES public.instructor_applications(id);


--
-- TOC entry 5612 (class 2606 OID 17379)
-- Name: instructor_evaluations fk_ie_rev; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_evaluations
    ADD CONSTRAINT fk_ie_rev FOREIGN KEY (reviewer_user_id) REFERENCES public.users(id);


--
-- TOC entry 5636 (class 2606 OID 17499)
-- Name: instructor_internal_ratings fk_iir_instr; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_internal_ratings
    ADD CONSTRAINT fk_iir_instr FOREIGN KEY (instructor_id) REFERENCES public.instructor_profiles(id);


--
-- TOC entry 5584 (class 2606 OID 17239)
-- Name: user_invitations fk_inv_role; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_invitations
    ADD CONSTRAINT fk_inv_role FOREIGN KEY (invited_role_id) REFERENCES public.roles(id);


--
-- TOC entry 5585 (class 2606 OID 17244)
-- Name: user_invitations fk_inv_user; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_invitations
    ADD CONSTRAINT fk_inv_user FOREIGN KEY (invited_by) REFERENCES public.users(id);


--
-- TOC entry 5588 (class 2606 OID 17259)
-- Name: instructor_profiles fk_ip_user; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_profiles
    ADD CONSTRAINT fk_ip_user FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- TOC entry 5674 (class 2606 OID 17689)
-- Name: internal_questions fk_iq_bank; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.internal_questions
    ADD CONSTRAINT fk_iq_bank FOREIGN KEY (test_bank_id) REFERENCES public.internal_test_banks(id);


--
-- TOC entry 5669 (class 2606 OID 17664)
-- Name: instructor_rating_alerts fk_ira_instr; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.instructor_rating_alerts
    ADD CONSTRAINT fk_ira_instr FOREIGN KEY (instructor_id) REFERENCES public.instructor_profiles(id);


--
-- TOC entry 5675 (class 2606 OID 17699)
-- Name: internal_test_attempts fk_ita_bank; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.internal_test_attempts
    ADD CONSTRAINT fk_ita_bank FOREIGN KEY (test_bank_id) REFERENCES public.internal_test_banks(id);


--
-- TOC entry 5676 (class 2606 OID 17694)
-- Name: internal_test_attempts fk_ita_instr; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.internal_test_attempts
    ADD CONSTRAINT fk_ita_instr FOREIGN KEY (instructor_id) REFERENCES public.instructor_profiles(id);


--
-- TOC entry 5673 (class 2606 OID 17684)
-- Name: internal_test_banks fk_itb_topic; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.internal_test_banks
    ADD CONSTRAINT fk_itb_topic FOREIGN KEY (topic_id) REFERENCES public.training_topics(id);


--
-- TOC entry 5663 (class 2606 OID 17634)
-- Name: notifications fk_not_user; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.notifications
    ADD CONSTRAINT fk_not_user FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- TOC entry 5616 (class 2606 OID 17409)
-- Name: payment_transactions fk_pt_class; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.payment_transactions
    ADD CONSTRAINT fk_pt_class FOREIGN KEY (class_id) REFERENCES public.classes(id);


--
-- TOC entry 5617 (class 2606 OID 17414)
-- Name: payment_transactions fk_pt_ref; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.payment_transactions
    ADD CONSTRAINT fk_pt_ref FOREIGN KEY (referral_code_id) REFERENCES public.referral_codes(id);


--
-- TOC entry 5618 (class 2606 OID 17399)
-- Name: payment_transactions fk_pt_stud; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.payment_transactions
    ADD CONSTRAINT fk_pt_stud FOREIGN KEY (student_id) REFERENCES public.student_profiles(id);


--
-- TOC entry 5619 (class 2606 OID 17404)
-- Name: payment_transactions fk_pt_vi; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.payment_transactions
    ADD CONSTRAINT fk_pt_vi FOREIGN KEY (voucher_issuance_id) REFERENCES public.voucher_issuances(id);


--
-- TOC entry 5651 (class 2606 OID 17574)
-- Name: referral_codes fk_rc_own; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_codes
    ADD CONSTRAINT fk_rc_own FOREIGN KEY (owner_user_id) REFERENCES public.users(id);


--
-- TOC entry 5622 (class 2606 OID 17429)
-- Name: refund_decisions fk_rd_req; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_decisions
    ADD CONSTRAINT fk_rd_req FOREIGN KEY (refund_request_id) REFERENCES public.refund_requests(id);


--
-- TOC entry 5623 (class 2606 OID 17434)
-- Name: refund_decisions fk_rd_stf; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_decisions
    ADD CONSTRAINT fk_rd_stf FOREIGN KEY (staff_user_id) REFERENCES public.users(id);


--
-- TOC entry 5652 (class 2606 OID 17579)
-- Name: referral_events fk_re_code; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_events
    ADD CONSTRAINT fk_re_code FOREIGN KEY (referral_code_id) REFERENCES public.referral_codes(id);


--
-- TOC entry 5653 (class 2606 OID 17594)
-- Name: referral_events fk_re_pt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_events
    ADD CONSTRAINT fk_re_pt FOREIGN KEY (payment_transaction_id) REFERENCES public.payment_transactions(id);


--
-- TOC entry 5654 (class 2606 OID 17589)
-- Name: referral_events fk_re_ree; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_events
    ADD CONSTRAINT fk_re_ree FOREIGN KEY (referee_user_id) REFERENCES public.users(id);


--
-- TOC entry 5655 (class 2606 OID 17584)
-- Name: referral_events fk_re_rfr; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_events
    ADD CONSTRAINT fk_re_rfr FOREIGN KEY (referrer_user_id) REFERENCES public.users(id);


--
-- TOC entry 5624 (class 2606 OID 17439)
-- Name: refund_payouts fk_rp_dec; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_payouts
    ADD CONSTRAINT fk_rp_dec FOREIGN KEY (refund_decision_id) REFERENCES public.refund_decisions(id);


--
-- TOC entry 5581 (class 2606 OID 17229)
-- Name: role_permissions fk_rp_perm; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.role_permissions
    ADD CONSTRAINT fk_rp_perm FOREIGN KEY (permission_id) REFERENCES public.permissions(id);


--
-- TOC entry 5625 (class 2606 OID 17444)
-- Name: refund_payouts fk_rp_proc; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_payouts
    ADD CONSTRAINT fk_rp_proc FOREIGN KEY (processed_by) REFERENCES public.users(id);


--
-- TOC entry 5582 (class 2606 OID 17224)
-- Name: role_permissions fk_rp_role; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.role_permissions
    ADD CONSTRAINT fk_rp_role FOREIGN KEY (role_id) REFERENCES public.roles(id);


--
-- TOC entry 5628 (class 2606 OID 17459)
-- Name: refund_payout_batches fk_rpb_user; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_payout_batches
    ADD CONSTRAINT fk_rpb_user FOREIGN KEY (created_by) REFERENCES public.users(id);


--
-- TOC entry 5620 (class 2606 OID 17419)
-- Name: refund_requests fk_rr_pt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_requests
    ADD CONSTRAINT fk_rr_pt FOREIGN KEY (payment_transaction_id) REFERENCES public.payment_transactions(id);


--
-- TOC entry 5621 (class 2606 OID 17424)
-- Name: refund_requests fk_rr_user; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_requests
    ADD CONSTRAINT fk_rr_user FOREIGN KEY (requester_user_id) REFERENCES public.users(id);


--
-- TOC entry 5656 (class 2606 OID 17599)
-- Name: referral_reward_rules fk_rrr_camp; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_reward_rules
    ADD CONSTRAINT fk_rrr_camp FOREIGN KEY (campaign_id) REFERENCES public.referral_campaigns(id);


--
-- TOC entry 5670 (class 2606 OID 17674)
-- Name: recruitment_sessions fk_rs_cand; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.recruitment_sessions
    ADD CONSTRAINT fk_rs_cand FOREIGN KEY (candidate_application_id) REFERENCES public.instructor_applications(id);


--
-- TOC entry 5671 (class 2606 OID 17669)
-- Name: recruitment_sessions fk_rs_intv; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.recruitment_sessions
    ADD CONSTRAINT fk_rs_intv FOREIGN KEY (interviewer_user_id) REFERENCES public.users(id);


--
-- TOC entry 5626 (class 2606 OID 17454)
-- Name: refund_transactions fk_rt_dec; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_transactions
    ADD CONSTRAINT fk_rt_dec FOREIGN KEY (refund_decision_id) REFERENCES public.refund_decisions(id);


--
-- TOC entry 5627 (class 2606 OID 17449)
-- Name: refund_transactions fk_rt_pt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.refund_transactions
    ADD CONSTRAINT fk_rt_pt FOREIGN KEY (payment_transaction_id) REFERENCES public.payment_transactions(id);


--
-- TOC entry 5586 (class 2606 OID 17249)
-- Name: system_rules fk_rule_user; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.system_rules
    ADD CONSTRAINT fk_rule_user FOREIGN KEY (updated_by) REFERENCES public.users(id);


--
-- TOC entry 5657 (class 2606 OID 17614)
-- Name: referral_rewards fk_rw_ben; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_rewards
    ADD CONSTRAINT fk_rw_ben FOREIGN KEY (beneficiary_user_id) REFERENCES public.users(id);


--
-- TOC entry 5658 (class 2606 OID 17604)
-- Name: referral_rewards fk_rw_evt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_rewards
    ADD CONSTRAINT fk_rw_evt FOREIGN KEY (referral_event_id) REFERENCES public.referral_events(id);


--
-- TOC entry 5659 (class 2606 OID 17609)
-- Name: referral_rewards fk_rw_vi; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.referral_rewards
    ADD CONSTRAINT fk_rw_vi FOREIGN KEY (voucher_issuance_id) REFERENCES public.voucher_issuances(id);


--
-- TOC entry 5604 (class 2606 OID 17339)
-- Name: slot_locks fk_sl_class; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.slot_locks
    ADD CONSTRAINT fk_sl_class FOREIGN KEY (class_id) REFERENCES public.classes(id);


--
-- TOC entry 5605 (class 2606 OID 17344)
-- Name: slot_locks fk_sl_stud; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.slot_locks
    ADD CONSTRAINT fk_sl_stud FOREIGN KEY (student_id) REFERENCES public.student_profiles(id);


--
-- TOC entry 5587 (class 2606 OID 17254)
-- Name: student_profiles fk_sp_user; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.student_profiles
    ADD CONSTRAINT fk_sp_user FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- TOC entry 5598 (class 2606 OID 17309)
-- Name: student_schedule_attendances fk_ssa_sch; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.student_schedule_attendances
    ADD CONSTRAINT fk_ssa_sch FOREIGN KEY (schedule_id) REFERENCES public.class_schedules(id);


--
-- TOC entry 5599 (class 2606 OID 17314)
-- Name: student_schedule_attendances fk_ssa_stud; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.student_schedule_attendances
    ADD CONSTRAINT fk_ssa_stud FOREIGN KEY (student_id) REFERENCES public.student_profiles(id);


--
-- TOC entry 5589 (class 2606 OID 17264)
-- Name: services fk_svc_type; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.services
    ADD CONSTRAINT fk_svc_type FOREIGN KEY (class_type_id) REFERENCES public.class_types(id);


--
-- TOC entry 5607 (class 2606 OID 17359)
-- Name: training_attendances fk_ta_instr; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.training_attendances
    ADD CONSTRAINT fk_ta_instr FOREIGN KEY (instructor_id) REFERENCES public.instructor_profiles(id);


--
-- TOC entry 5608 (class 2606 OID 17354)
-- Name: training_attendances fk_ta_sess; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.training_attendances
    ADD CONSTRAINT fk_ta_sess FOREIGN KEY (training_session_id) REFERENCES public.training_sessions(id);


--
-- TOC entry 5606 (class 2606 OID 17349)
-- Name: training_sessions fk_ts_topic; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.training_sessions
    ADD CONSTRAINT fk_ts_topic FOREIGN KEY (topic_id) REFERENCES public.training_topics(id);


--
-- TOC entry 5672 (class 2606 OID 17679)
-- Name: training_topics fk_tt_prog; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.training_topics
    ADD CONSTRAINT fk_tt_prog FOREIGN KEY (program_id) REFERENCES public.training_programs(id);


--
-- TOC entry 5609 (class 2606 OID 17364)
-- Name: training_test_attempts fk_tta_instr; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.training_test_attempts
    ADD CONSTRAINT fk_tta_instr FOREIGN KEY (instructor_id) REFERENCES public.instructor_profiles(id);


--
-- TOC entry 5677 (class 2606 OID 17718)
-- Name: social_accounts fk_ua_social; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.social_accounts
    ADD CONSTRAINT fk_ua_social FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- TOC entry 5579 (class 2606 OID 17219)
-- Name: user_roles fk_ur_role; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_roles
    ADD CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES public.roles(id);


--
-- TOC entry 5580 (class 2606 OID 17214)
-- Name: user_roles fk_ur_user; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.user_roles
    ADD CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- TOC entry 5614 (class 2606 OID 17394)
-- Name: voucher_issuances fk_vi_stud; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.voucher_issuances
    ADD CONSTRAINT fk_vi_stud FOREIGN KEY (student_id) REFERENCES public.student_profiles(id);


--
-- TOC entry 5615 (class 2606 OID 17389)
-- Name: voucher_issuances fk_vi_vouch; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.voucher_issuances
    ADD CONSTRAINT fk_vi_vouch FOREIGN KEY (voucher_id) REFERENCES public.vouchers(id);


--
-- TOC entry 5600 (class 2606 OID 17324)
-- Name: workshop_proposals fk_wp_class; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_proposals
    ADD CONSTRAINT fk_wp_class FOREIGN KEY (approved_class_id) REFERENCES public.classes(id);


--
-- TOC entry 5601 (class 2606 OID 17319)
-- Name: workshop_proposals fk_wp_instr; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.workshop_proposals
    ADD CONSTRAINT fk_wp_instr FOREIGN KEY (instructor_id) REFERENCES public.instructor_profiles(id);


--
-- TOC entry 5678 (class 2606 OID 17761)
-- Name: password_reset_tokens password_reset_tokens_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.password_reset_tokens
    ADD CONSTRAINT password_reset_tokens_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


-- Completed on 2026-01-16 20:54:26

--
-- PostgreSQL database dump complete
--

\unrestrict 1f2YudSB4A6Qe2MJ5JagcyoTc7BJKyvMOsFvquSOCitOLenLao6RqJ0ifxkFIuH

