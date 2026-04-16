classDiagram
direction BT
class admin_wallet_logs {
   bigint admin_id
   varchar(255) admin_name
   varchar(50) action
   bigint withdrawal_request_id
   numeric(19,2) amount
   text note
   varchar(45) ip_address
   timestamp created_at
   varchar(255) target_user_name
   varchar(255) target_bank_info
   bigint id
}
class affiliate_badges {
   varchar(255) name
   text description
   varchar(500) icon_url
   timestamp created_at
   timestamp updated_at
   integer id
}
class affiliate_course_progress {
   bigint user_id
   bigint lesson_id
   varchar(50) status
   timestamp with time zone completed_at
   timestamp with time zone created_at
   integer accumulated_seconds
   bigint course_id
   bigint id
}
class affiliate_courses {
   varchar(255) title
   text description
   boolean is_mandatory
   timestamp with time zone created_at
   timestamp with time zone updated_at
   integer order_index
   varchar(500) thumbnail_url
   varchar(50) status
   bigint category_id
   integer completion_condition
   varchar(500) certificate_template_url
   text certificate_config
   bigint id
}
class affiliate_exp_logs {
   bigint user_id
   integer exp_amount
   varchar(500) reason
   timestamp created_at
   bigint id
}
class affiliate_kpi_records {
   bigint user_id
   bigint kpi_id
   numeric(15,2) current_value
   timestamp with time zone achieved_at
   timestamp with time zone created_at
   bigint id
}
class affiliate_learning_paths {
   varchar(255) title
   text description
   varchar(50) status
   timestamp created_at
   timestamp updated_at
   boolean is_default_for_affiliate
   integer duration_days
   bigint id
}
class affiliate_lessons {
   bigint course_id
   varchar(255) title
   varchar(500) video_url
   varchar(50) content_type
   integer order_index
   timestamp with time zone created_at
   text content
   bigint id
}
class affiliate_path_courses {
   bigint path_id
   bigint course_id
   integer order_index
   boolean is_mandatory
   timestamp created_at
   timestamp updated_at
   bigint id
}
class affiliate_profiles {
   bigint parent_id
   varchar(1000) lineage_path
   bigint rank_id
   varchar(50) id_card_number
   varchar(50) tax_code
   varchar(50) kyc_status
   timestamp with time zone tos_accepted_at
   timestamp with time zone joined_at
   timestamp with time zone updated_at
   varchar(255) full_name
   varchar(255) phone
   varchar(500) id_card_front_url
   varchar(500) id_card_back_url
   varchar(100) bank_name
   varchar(50) bank_account_number
   varchar(100) bank_account_name
   varchar(255) bank_branch
   bigint learning_path_id
   boolean is_completed_intro
   integer total_exp
   timestamp path_assigned_at
   timestamp path_deadline_at
   bigint user_id
}
class affiliate_quiz_attempts {
   bigint user_id
   bigint quiz_id
   numeric(5,2) score
   boolean is_passed
   timestamp with time zone attempted_at
   varchar(50) status
   numeric(5,2) objective_score
   numeric(5,2) essay_score
   text feedback
   bigint id
}
class affiliate_quiz_categories {
   varchar(255) name
   text description
   timestamp created_at
   bigint id
}
class affiliate_quiz_essay_answers {
   bigint attempt_id
   bigint question_id
   text answer_text
   timestamp created_at
   bigint id
}
class affiliate_quiz_options {
   bigint question_id
   text content
   boolean is_correct
   timestamp with time zone created_at
   bigint id
}
class affiliate_quiz_question_mapping {
   bigint quiz_id
   bigint question_id
   timestamp created_at
   integer id
}
class affiliate_quiz_questions {
   text content
   varchar(50) question_type
   timestamp with time zone created_at
   varchar(50) level
   bigint quiz_id
   bigint category_id
   text explanation
   varchar(50) grading_mode
   boolean is_from_bank
   bigint id
}
class affiliate_quizzes {
   bigint course_id
   varchar(255) title
   integer pass_score
   integer time_limit_minutes
   timestamp with time zone created_at
   integer total_questions
   varchar(255) target_category_ids
   varchar(255) target_levels
   varchar(255) target_question_types
   integer target_essay_count
   bigint id
}
class affiliate_ranks {
   varchar(255) name
   jsonb kpi_conditions
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class affiliate_user_badges {
   bigint user_id
   integer badge_id
   timestamp earned_at
   bigint id
}
class ai_prompt_templates {
   varchar(50) code
   text template_content
   varchar(255) description
   boolean is_active
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class assessment_matrix_mappings {
   varchar(5) disc_type
   varchar(10) holland_code_pattern
   jsonb recommended_careers
   text expert_advice
   bigint id
}
class audit_logs {
   bigint actor_user_id
   varchar(255) entity_type
   bigint entity_id
   varchar(255) action
   jsonb before_data
   jsonb after_data
   timestamp with time zone created_at
   timestamp with time zone updated_at
   varchar(255) ip_address
   bigint id
}
class blueprint_matching_tags {
   bigint blueprint_id
   bigint tag_id
}
class booking_time_slots {
   bigint booking_id
   varchar(10) day_of_week
   varchar(50) time_slot
   bigint id
}
class class_bookings {
   bigint student_id
   bigint blueprint_id
   bigint matched_class_id
   varchar(20) status
   numeric(15,2) deposit_amount
   timestamp with time zone created_at
   timestamp with time zone updated_at
   integer target_session_index
   bigint pathway_id
   bigint id
}
class class_change_logs {
   bigint class_id
   bigint editor_id
   varchar(255) editor_name
   varchar(50) action_type
   varchar(255) field_changed
   text old_value
   text new_value
   timestamp timestamp
   bigint id
}
class class_feedback_answers {
   bigint class_feedback_id
   bigint question_id
   integer rating_value
   text text_value
   bigint id
}
class class_feedbacks {
   bigint class_id
   bigint schedule_id
   bigint student_id
   bigint feedback_form_id
   integer feedback_form_version
   integer rating
   varchar comment
   timestamp with time zone submitted_at
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class class_participations {
   bigint class_id
   bigint student_id
   varchar(20) status
   integer change_count
   timestamp with time zone created_at
   timestamp with time zone updated_at
   jsonb registration_data
   varchar(255) lead_status
   varchar(50) payment_stage
   integer reschedule_count
   bigint id
}
class class_preparation_logs {
   bigint class_id
   bigint coaching_session_id
   text ai_suggestion_content
   varchar(255) data_checksum
   timestamp with time zone generated_at
   bigint id
}
class class_schedule_incident {
   bigint schedule_id
   bigint reporter_id
   varchar(255) type
   varchar(255) severity
   text description
   timestamp with time zone resolved_at
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class class_schedules {
   bigint class_id
   timestamp with time zone start_time
   timestamp with time zone end_time
   text recap_content
   jsonb recap_attachments
   timestamp with time zone recap_sent_at
   boolean is_completed
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint operator_id
   varchar(20) operator_status
   varchar(250) meeting_url
   varchar(500) recording_url
   varchar(255) recap_title
   varchar(20) recap_status
   boolean is_custom_meeting_link
   bigint instructor_id
   boolean is_cancelled
   varchar(500) title
   varchar(255) zalo_group_link
   bigint id
}
class class_types {
   varchar(255) code
   varchar(255) name
   varchar(255) description
   boolean is_paid
   boolean is_public
   bigint id
}
class class_waitlists {
   bigint class_id
   bigint student_id
   bigint invited_class_id
   varchar(20) status
   timestamp with time zone invited_at
   timestamp with time zone invite_expires_at
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class classes {
   bigint class_type_id
   bigint instructor_id
   bigint service_id
   bigint feedback_form_id
   varchar(255) status
   numeric(38,2) price
   varchar(255) title
   varchar description
   varchar(255) thumbnail
   integer target_student_count
   timestamp with time zone confirmed_at
   bigint confirmed_by
   timestamp with time zone registration_deadline
   boolean requires_payment_before_confirm
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint version
   bigint workshop_proposal_id
   text workshop_rules
   bigint operator_id
   varchar(20) operator_status
   bigint owner_id
   varchar(255) schedule_pattern
   varchar(100) ai_matching_group_id
   varchar(255) google_event_id
   bigint create_by
   bigint blueprint_id
   varchar(20) class_scale_type
   bigint id
}
class coaching_assignments {
   bigint student_id
   bigint instructor_id
   bigint consultant_user_id
   varchar reason
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class coaching_group_activity_logs {
   bigint class_id
   bigint user_id
   varchar(255) user_name
   varchar(100) action
   text details
   timestamp with time zone created_at
   bigint id
}
class coaching_pathways {
   varchar(255) name
   varchar(50) target_age_group
   numeric(15,2) price
   integer total_sessions
   integer min_students
   integer max_students
   boolean is_active
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class coaching_refund_rules {
   varchar(50) rule_code
   numeric(5,2) fee_percentage
   boolean is_active
   varchar(255) description
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class coaching_schedule_incident {
   bigint slot_id
   bigint reporter_id
   varchar(255) type
   varchar(255) severity
   text description
   timestamp with time zone resolved_at
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class coaching_sessions {
   varchar(255) title
   text description
   bigint student_id
   bigint instructor_id
   timestamp start_time
   timestamp end_time
   varchar(255) meeting_link
   varchar(255) status
   timestamp created_at
   double precision cost
   boolean is_paid
   text cancel_reason
   bigint created_by
   bigint operator_id
   varchar(255) operator_status
   text initial_concerns
   text desired_outcome
   bigint reference_disc_attempt_id
   bigint reference_holland_attempt_id
   varchar(255) google_event_id
   integer column_name
   bigint id
}
class coaching_slots {
   bigint session_id
   timestamp start_time
   timestamp end_time
   varchar(500) topic
   varchar(255) meeting_link
   varchar(50) method
   bigint operator_id
   varchar(50) operator_status
   varchar(20) status
   varchar(500) recording_url
   varchar(255) recap_title
   text recap_content
   jsonb recap_attachments
   timestamp with time zone recap_sent_at
   varchar(20) recap_status
   timestamp created_at
   timestamp updated_at
   boolean is_custom_meeting_link
   integer student_mood_rating
   varchar(500) progress_note
   bigint id
}
class coaching_survey_questions {
   bigint survey_id
   text question_text
   varchar(50) question_type
   jsonb options_json
   integer order_index
   bigint id
}
class coaching_survey_responses {
   bigint survey_id
   bigint student_id
   jsonb answers_json
   timestamp with time zone submitted_at
   bigint id
}
class coaching_survey_tag_mappings {
   bigint survey_id
   bigint question_id
   varchar(50) option_id
   varchar(50) tag_key
   bigint id
}
class coaching_surveys {
   varchar(255) title
   boolean is_active
   boolean is_deleted
   timestamp with time zone created_at
   timestamp with time zone updated_at
   integer deadline_hours
   bigint id
}
class commission_policies {
   varchar(255) name
   timestamp with time zone start_date
   timestamp with time zone end_date
   boolean is_active
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class commission_policy_tiers {
   bigint policy_id
   integer level_depth
   numeric(5,2) commission_percent
   timestamp with time zone created_at
   bigint id
}
class commission_transactions {
   bigint order_id
   bigint beneficiary_user_id
   integer level_from_buyer
   numeric(15,2) gross_amount
   numeric(15,2) tax_deducted_amount
   numeric(15,2) net_amount
   varchar(50) status
   timestamp with time zone created_at
   timestamp with time zone updated_at
   varchar(500) note
   bigint id
}
class complaint_resolutions {
   bigint complaint_id
   text resolution_note
   boolean customer_satisfied
   integer friendliness_rating
   integer support_rating
   text additional_comment
   bigint created_by
   timestamp with time zone created_at
   bigint id
}
class complaints {
   bigint student_id
   bigint class_id
   varchar category
   text description
   varchar status
   bigint assigned_staff_id
   timestamp with time zone created_at
   timestamp with time zone updated_at
   timestamp with time zone resolved_at
   varchar(255) title
   bigint id
}
class consultation_requests {
   varchar(255) admin_note
   text content
   timestamp(6) created_at
   varchar(255) email
   varchar(255) full_name
   varchar(255) phone_number
   varchar(255) preferred_time
   varchar(255) status
   bigint service_id
   bigint student_id
   bigint id
}
class crm_activities {
   bigint lead_id
   varchar(50) activity_type
   varchar(50) outcome
   text content
   bigint created_by
   timestamp with time zone created_at
   bigint id
}
class crm_audit_logs {
   varchar(50) action_type
   text description
   bigint target_user_id
   bigint target_lead_id
   bigint created_by
   timestamp created_at
   bigint id
}
class crm_lead_histories {
   bigint lead_id
   bigint old_stage_id
   bigint new_stage_id
   bigint changed_by
   text note
   timestamp with time zone created_at
   bigint id
}
class crm_lead_sources {
   varchar(255) name
   varchar(100) code
   boolean is_active
   timestamp created_at
   timestamp updated_at
   bigint id
}
class crm_lead_tags {
   bigint lead_id
   bigint tag_id
}
class crm_leads {
   bigint student_id
   bigint class_id
   integer total_score
   varchar(20) lead_type
   bigint assigned_to
   timestamp with time zone sla_deadline
   integer version
   bigint updated_by
   bigint created_by
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint pipeline_id
   bigint stage_id
   jsonb custom_data
   varchar(255) utm_source
   varchar(255) utm_campaign
   bigint lost_reason_id
   bigint service_id
   numeric(15,2) expected_revenue
   bigint referrer_affiliate_id
   timestamp with time zone last_interaction_at
   timestamp with time zone expected_closing_date
   bigint id
}
class crm_lost_reasons {
   varchar(255) reason_text
   boolean is_active
   timestamp with time zone created_at
   bigint id
}
class crm_pipelines {
   varchar(255) name
   text description
   boolean is_active
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class crm_sale_allowed_pipelines {
   bigint user_id
   bigint pipeline_id
}
class crm_sale_profiles {
   boolean is_auto_receive
   timestamp updated_at
   integer max_leads_capacity
   integer current_leads_count
   timestamp with time zone last_assigned_at
   bigint user_id
}
class crm_sales_kpis {
   bigint sales_id
   integer target_leads
   numeric(15,2) target_revenue
   bigint created_by
   timestamp with time zone created_at
   timestamp with time zone updated_at
   date deadline
   varchar(20) period_type
   varchar(20) target_period
   bigint id
}
class crm_scoring_rules {
   jsonb rating_weights
   jsonb disc_weights
   jsonb attendance_weights
   jsonb thresholds
   bigint updated_by
   timestamp with time zone updated_at
   bigint id
}
class crm_stages {
   bigint pipeline_id
   varchar(255) name
   integer order_index
   varchar(20) color
   boolean is_system_stage
   timestamp with time zone created_at
   timestamp with time zone updated_at
   integer probability
   boolean is_won_stage
   boolean is_lost_stage
   bigint id
}
class crm_tags {
   varchar(50) code
   varchar(100) name
   varchar(20) color
   boolean is_active
   timestamp with time zone created_at
   bigint id
}
class crm_tasks {
   bigint lead_id
   bigint assignee_id
   varchar(50) task_type
   varchar(255) subject
   text description
   timestamp with time zone due_date
   varchar(50) status
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class crm_templates {
   varchar(255) name
   varchar(50) type
   timestamp with time zone created_at
   bigint brevo_template_id
   varchar(255) subject
   boolean is_active
   timestamp with time zone last_synced_at
   bigint id
}
class crm_workflows {
   varchar(255) rule_name
   varchar(50) trigger_type
   varchar(255) trigger_condition
   varchar(50) action_type
   bigint action_template_id
   integer delay_minutes
   boolean is_active
   timestamp with time zone created_at
   bigint id
}
class disc_answers {
   bigint disc_test_attempt_id
   bigint question_id
   bigint most_option_id
   bigint least_option_id
   bigint id
}
class disc_detailed_reports {
   bigint disc_test_attempt_id
   jsonb ai_generated_content
   jsonb human_edited_content
   varchar(20) status
   bigint reviewed_by
   timestamp with time zone reviewed_at
   text error_log
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint locked_by
   timestamp locked_at
   bigint holland_result_id
   bigint survey_response_id
   bigint id
}
class disc_groups {
   varchar type
   varchar name
   bigint owner_user_id
   timestamp with time zone created_at
   bigint id
}
class disc_options {
   bigint question_id
   varchar(255) content
   varchar(1) disc_factor
   integer weight
   boolean is_deleted
   bigint id
}
class disc_profile_definitions {
   varchar(255) profile_code
   varchar(255) profile_name
   text overview
   text strengths
   text weaknesses
   text communication_style
   text value_to_team
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class disc_question_import_logs {
   bigint disc_test_id
   varchar(255) file_name
   bigint imported_by
   integer total_questions
   integer success_count
   integer failed_count
   timestamp with time zone created_at
   bigint id
}
class disc_questions {
   bigint disc_test_id
   varchar(255) content
   integer order_index
   varchar(255) status
   boolean required
   timestamp with time zone created_at
   timestamp with time zone updated_at
   varchar(255) code
   bigint id
}
class disc_result_payments {
   bigint disc_test_attempt_id
   bigint payment_transaction_id
   numeric paid_amount
   varchar unlocked_level
   timestamp with time zone paid_at
   bigint id
}
class disc_results {
   bigint disc_test_attempt_id
   varchar(255) dominant_type
   varchar(255) secondary_type
   varchar(255) graph_1_pattern
   varchar(255) graph_2_pattern
   varchar(255) graph_3_pattern
   integer d_score
   integer i_score
   integer s_score
   integer c_score
   bigint matched_profile_id
   timestamp with time zone created_at
   bigint id
}
class disc_scoring_rules {
   bigint disc_test_id
   integer version
   jsonb rule_config
   boolean is_active
   bigint created_by
   timestamp with time zone created_at
   varchar(255) name
   varchar(255) description
   varchar(255) type
   bigint id
}
class disc_test_attempts {
   bigint disc_test_id
   varchar(255) status
   jsonb raw_score
   jsonb basic_result
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint user_id
   varchar(255) result_level
   jsonb draft_data
   varchar(255) report_pdf_path
   bigint id
}
class disc_tests {
   varchar(255) code
   varchar(255) title
   varchar(255) description
   varchar(255) target_type
   bigint parent_template_id
   integer version
   varchar(255) status
   varchar(255) access_level
   numeric(38,2) price
   boolean is_active
   timestamp with time zone created_at
   timestamp with time zone updated_at
   varchar(255) share_token
   bigint created_by
   bigint updated_by
   timestamp with time zone published_at
   boolean has_holland_test
   bigint linked_survey_id
   bigint id
}
class document_templates {
   varchar(100) code
   varchar(255) name
   varchar(500) blank_pdf_url
   text mapping_config
   varchar(50) status
   bigint created_by
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class feature_flags {
   varchar(255) feature_key
   boolean is_enabled
   varchar(255) environment
   varchar(255) description
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class feedback_answers {
   bigint feedback_response_id
   bigint question_id
   varchar(255) answer_value
   varchar(255) note
   double precision rating
   bigint id
}
class feedback_form_questions {
   bigint feedback_form_id
   varchar content
   varchar question_type
   integer order_index
   boolean obligatory
   text options
   bigint id
}
class feedback_forms {
   varchar code
   varchar name
   varchar applies_to
   integer version
   boolean is_active
   timestamp with time zone created_at
   bigint id
}
class feedback_responses {
   bigint student_id
   bigint class_id
   bigint instructor_id
   bigint form_id
   timestamp created_at
   bigint id
}
class holland_answers {
   bigint attempt_id
   bigint question_id
   integer score
   bigint id
}
class holland_questions {
   varchar content
   varchar riasec_category
   boolean is_active
   timestamp with time zone created_at
   bigint id
}
class holland_results {
   bigint attempt_id
   varchar(3) holland_code
   integer r_score
   integer i_score
   integer a_score
   integer s_score
   integer e_score
   integer c_score
   bigint id
}
class holland_test_attempts {
   bigint student_id
   varchar status
   timestamp with time zone started_at
   timestamp with time zone completed_at
   bigint disc_attempt_id
   bigint id
}
class instructor_applications {
   bigint user_id
   varchar(255) status
   jsonb cv_check_result
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class instructor_availabilities {
   bigint instructor_id
   timestamp with time zone start_time
   timestamp with time zone end_time
   boolean is_locked
   timestamp with time zone created_at
   varchar(500) reason
   bigint id
}
class instructor_evaluations {
   bigint application_id
   bigint reviewer_user_id
   numeric score
   varchar comment
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class instructor_internal_ratings {
   bigint instructor_id
   integer score_change
   varchar reason
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class instructor_profiles {
   bigint user_id
   varchar cv_url
   varchar(255) teaching_status
   numeric(10,2) internal_rating_score
   boolean can_be_assigned_class
   timestamp with time zone created_at
   timestamp with time zone updated_at
   varchar(255) full_name
   varchar(255) phone
   varchar(255) avatar
   varchar(255) disc_type
   text certificates
   text bio
   varchar(255) expertise
   varchar(255) address
   bigint id
}
class instructor_rating_alerts {
   bigint instructor_id
   numeric avg_rating
   integer window_size
   numeric threshold
   varchar status
   timestamp with time zone detected_at
   timestamp with time zone last_notified_at
   timestamp with time zone resolved_at
   bigint id
}
class internal_questions {
   bigint test_bank_id
   text content
   jsonb options
   varchar correct_option
   bigint id
}
class internal_test_attempts {
   bigint instructor_id
   bigint test_bank_id
   numeric score
   boolean is_passed
   timestamp with time zone attempt_at
   bigint id
}
class internal_test_banks {
   bigint topic_id
   varchar title
   integer pass_score
   integer total_questions
   bigint id
}
class invalidated_tokens {
   timestamp with time zone expiry_time
   varchar(255) id
}
class kpi_definitions {
   varchar(100) metric
   numeric(15,2) target_value
   varchar(50) period
   timestamp with time zone created_at
   bigint id
}
class lms_certificates {
   bigint user_id
   bigint course_id
   varchar(255) certificate_code
   timestamp issued_at
   varchar(1000) pdf_url
   bigint id
}
class marketing_budgets {
   varchar(255) channel_name
   numeric(15,2) amount_spent
   varchar(10) month_year
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class marketing_materials {
   varchar(255) title
   text description
   text content_text
   varchar(500) file_url
   varchar(50) type
   varchar(50) status
   bigint created_by
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class notification_configs {
   varchar(255) config_key
   varchar(255) config_value
   varchar(255) note
   timestamp updated_at
   bigint id
}
class notification_queue {
   bigint user_id
   varchar(255) channel
   text payload
   varchar(50) status
   integer retry_count
   timestamp created_at
   timestamp updated_at
   text error_message
   bigint id
}
class notifications {
   bigint user_id
   varchar(255) title
   text content
   varchar(50) type
   varchar(255) action_target
   boolean is_read
   timestamp deleted_at
   timestamp created_at
   timestamp updated_at
   bigint id
}
class password_reset_tokens {
   varchar(255) token
   bigint user_id
   timestamp with time zone expiry_time
   timestamp with time zone created_at
   bigint id
}
class pathway_sessions {
   bigint pathway_id
   bigint blueprint_id
   integer session_index
   bigint id
}
class payment_transactions {
   bigint user_id
   numeric(38,2) amount
   varchar(255) status
   varchar(255) transaction_type
   varchar(255) provider
   bigint disc_test_attempt_id
   bigint class_id
   bigint student_id
   bigint voucher_issuance_id
   bigint referral_code_id
   timestamp with time zone created_at
   timestamp with time zone updated_at
   varchar(255) bank_code
   varchar(255) currency
   numeric(38,2) original_amount
   timestamp(6) payment_time
   varchar(255) transaction_no
   varchar(255) txn_ref
   bigint voucher_id
   bigint coaching_session_id
   bigint package_id
   bigint lead_id
   bigint id
}
class permissions {
   varchar(255) code
   varchar(500) description
   timestamp with time zone created_at
   timestamp with time zone updated_at
   varchar(255) name
   varchar(255) group_name
   bigint id
}
class recruitment_criteria {
   varchar content
   varchar type
   boolean is_active
   timestamp with time zone created_at
   bigint id
}
class recruitment_sessions {
   bigint interviewer_user_id
   bigint candidate_application_id
   varchar type
   timestamp with time zone start_time
   timestamp with time zone end_time
   varchar status
   varchar meeting_link
   varchar result
   text note
   bigint id
}
class referral_campaigns {
   varchar(255) name
   varchar(255) description
   timestamp with time zone start_at
   timestamp with time zone end_at
   boolean is_active
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class referral_codes {
   varchar(255) code
   bigint owner_user_id
   varchar(255) owner_role
   boolean is_active
   timestamp with time zone created_at
   timestamp with time zone updated_at
   integer usage_count
   bigint id
}
class referral_events {
   bigint referral_code_id
   bigint referrer_user_id
   bigint referee_user_id
   bigint payment_transaction_id
   varchar(255) event_type
   timestamp with time zone created_at
   bigint id
}
class referral_reward_rules {
   bigint campaign_id
   varchar(255) beneficiary_type
   varchar(255) reward_type
   numeric(38,2) reward_value
   text condition_json
   timestamp with time zone created_at
   timestamp with time zone updated_at
   boolean is_active
   bigint id
}
class referral_rewards {
   bigint referral_event_id
   varchar(255) reward_type
   bigint voucher_issuance_id
   timestamp with time zone granted_at
   bigint beneficiary_user_id
   varchar(255) beneficiary_role
   numeric(38,2) reward_value
   boolean is_settled
   timestamp with time zone settled_at
   bigint id
}
class refund_decisions {
   bigint refund_request_id
   bigint staff_user_id
   varchar decision_type
   numeric approved_amount
   numeric approved_percent
   varchar decision_note
   timestamp with time zone decided_at
   bigint id
}
class refund_payout_batches {
   varchar period_month
   varchar status
   varchar exported_file_url
   varchar imported_result_file_url
   bigint created_by
   timestamp with time zone created_at
   timestamp with time zone closed_at
   bigint id
}
class refund_payouts {
   bigint refund_decision_id
   numeric amount
   varchar payout_method
   varchar payout_status
   bigint payout_batch_id
   bigint processed_by
   timestamp with time zone processed_at
   varchar proof_file_url
   bigint id
}
class refund_requests {
   bigint payment_transaction_id
   bigint requester_user_id
   varchar reason
   varchar request_type
   varchar(255) status
   timestamp with time zone created_at
   timestamp with time zone updated_at
   numeric(38,2) amount
   bigint transaction_id
   bigint id
}
class refund_transactions {
   bigint payment_transaction_id
   bigint refund_decision_id
   numeric amount
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class role_permissions {
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint role_id
   bigint permission_id
}
class roles {
   varchar(255) name
   varchar(255) description
   boolean is_system_role
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class services {
   varchar(255) code
   varchar(255) name
   text description
   bigint class_type_id
   numeric(38,2) default_price
   integer target_student_count
   integer min_student_count
   boolean is_public
   boolean is_active
   timestamp with time zone created_at
   timestamp with time zone updated_at
   jsonb images
   bigint id
}
class session_blueprints {
   varchar(255) name
   text description
   bigint prerequisite_blueprint_id
   bigint survey_id
   boolean is_active
   timestamp with time zone created_at
   timestamp with time zone updated_at
   integer duration_minutes
   bigint id
}
class signed_documents {
   bigint template_id
   bigint user_id
   bigint reference_id
   varchar(50) status
   varchar(500) signed_pdf_url
   varchar(255) file_hash
   varchar(50) signer_ip
   varchar(500) signer_user_agent
   timestamp with time zone signed_at
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint assigned_by
   bigint id
}
class slot_locks {
   bigint class_id
   bigint student_id
   varchar(255) lock_type
   timestamp with time zone expired_at
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class social_accounts {
   varchar(50) provider
   varchar(255) provider_id
   varchar(150) email
   bigint user_id
   bigint id
}
class student_class_notes {
   bigint class_id
   bigint coaching_session_id
   bigint student_id
   bigint author_id
   varchar(50) note_type
   text content
   boolean is_private
   timestamp with time zone created_at
   timestamp with time zone updated_at
   varchar(20) attitude_tag
   bigint id
}
class student_journeys {
   bigint student_id
   bigint pathway_id
   integer total_purchased_sessions
   integer current_session_index
   jsonb pathway_snapshot
   varchar(50) status
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class student_profiles {
   bigint user_id
   varchar(255) full_name
   varchar(255) phone
   timestamp with time zone created_at
   timestamp with time zone updated_at
   varchar(255) avatar
   varchar(255) latest_disc_type
   timestamp with time zone latest_disc_date
   date date_of_birth
   varchar(255) school_name
   varchar(255) status
   varchar(20) target_type
   bigint id
}
class student_schedule_attendances {
   bigint schedule_id
   bigint student_id
   boolean is_checked_in
   timestamp with time zone check_in_time
   varchar(255) check_in_method
   varchar(255) note
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class substitute_invitations {
   bigint request_id
   bigint instructor_id
   varchar(50) status
   timestamp with time zone sent_at
   timestamp with time zone responded_at
   bigint id
}
class substitute_requests {
   bigint class_id
   bigint schedule_id
   bigint original_instructor_id
   bigint substitute_instructor_id
   varchar(50) status
   text reason
   text admin_note
   timestamp with time zone created_at
   timestamp with time zone expires_at
   bigint id
}
class survey_questions {
   bigint survey_id
   text question_text
   varchar question_type
   jsonb options_json
   integer order_index
   bigint id
}
class survey_responses {
   bigint survey_id
   bigint student_id
   jsonb answers_json
   timestamp with time zone submitted_at
   bigint disc_attempt_id
   bigint id
}
class survey_tag_rules {
   bigint survey_id
   bigint question_id
   varchar(100) option_id
   bigint assign_tag_id
   bigint id
}
class surveys {
   varchar title
   boolean is_active
   boolean is_deleted
   timestamp with time zone created_at
   bigint id
}
class system_configs {
   varchar(255) description
   varchar(255) group_name
   varchar(255) key
   varchar(255) value
   bigint id
}
class system_rules {
   varchar(255) rule_key
   text rule_value
   varchar(255) description
   boolean is_active
   bigint updated_by
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class tags {
   varchar(100) tag_key
   varchar(255) tag_name
   boolean is_system
   varchar(500) description
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class training_attendances {
   bigint training_session_id
   bigint instructor_id
   boolean attended
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class training_programs {
   varchar title
   text description
   boolean is_active
   bigint id
}
class training_sessions {
   varchar title
   timestamp with time zone start_time
   timestamp with time zone end_time
   varchar meeting_link
   bigint topic_id
   integer capacity
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class training_test_attempts {
   bigint instructor_id
   integer attempt_no
   numeric score
   boolean is_passed
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class training_topics {
   bigint program_id
   varchar title
   integer order_index
   integer duration_minutes
   text description
   bigint id
}
class user_google_tokens {
   bigint user_id
   text access_token
   text refresh_token
   bigint expiration_time
   bigint id
}
class user_invitations {
   varchar(255) email
   bigint invited_role_id
   bigint invited_by
   varchar(255) invite_token
   timestamp with time zone expires_at
   timestamp with time zone accepted_at
   varchar(255) status
   timestamp with time zone created_at
   bigint id
}
class user_roles {
   timestamp with time zone assigned_at
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint user_id
   bigint role_id
}
class user_tags {
   timestamp with time zone assigned_at
   bigint user_id
   bigint tag_id
}
class user_wallets {
   bigint user_id
   numeric(15,2) available_credit
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class users {
   varchar(255) email
   varchar(255) password_hash
   varchar(255) status
   boolean must_change_password
   timestamp with time zone password_set_at
   timestamp with time zone last_login_at
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class verification_codes {
   varchar(255) identifier
   varchar(20) channel
   varchar(10) code
   integer attempt_count
   boolean is_used
   timestamp with time zone expiry_time
   timestamp with time zone created_at
   bigint id
}
class voucher_issuances {
   bigint voucher_id
   bigint student_id
   varchar(255) issued_reason
   timestamp with time zone used_at
   timestamp with time zone created_at
   timestamp with time zone updated_at
   bigint id
}
class vouchers {
   varchar(255) code
   varchar(255) discount_type
   numeric(38,2) discount_value
   timestamp with time zone valid_from
   timestamp with time zone valid_to
   varchar(255) status
   integer usage_limit
   integer used_count
   timestamp with time zone created_at
   timestamp with time zone updated_at
   numeric(38,2) max_discount_amount
   numeric(38,2) min_order_amount
   jsonb conditions
   boolean is_visible
   bigint version
   bigint id
}
class node72 {
   bigint user_id
   varchar(6) otp_code
   timestamp expiry_time
   boolean is_used
   timestamp created_at
   bigint id
}
class wallet_transactions {
   bigint wallet_id
   numeric(15,2) amount
   varchar(20) transaction_type
   bigint reference_id
   varchar(500) note
   timestamp with time zone created_at
   bigint id
}
class withdrawal_requests {
   bigint wallet_id
   numeric(15,2) amount
   varchar(50) bank_code
   varchar(100) account_number
   varchar(255) account_name
   varchar(20) status
   varchar(255) tx_ref
   varchar(500) admin_note
   timestamp with time zone created_at
   timestamp with time zone updated_at
   varchar(100) transaction_code
   bigint id
}
class workshop_proposals {
   bigint instructor_id
   varchar topic
   text description
   timestamp with time zone proposed_date
   integer duration_minutes
   text outline
   varchar status
   varchar rejection_reason
   bigint approved_class_id
   timestamp with time zone created_at
   timestamp with time zone updated_at
   varchar(255) thumbnail_url
   varchar(255) materials_url
   bigint feedback_form_id
   bigint id
}

admin_wallet_logs  -->  users : admin_id:id
admin_wallet_logs  -->  withdrawal_requests : withdrawal_request_id:id
affiliate_course_progress  -->  affiliate_lessons : lesson_id:id
affiliate_course_progress  -->  users : user_id:id
affiliate_courses  -->  affiliate_quiz_categories : category_id:id
affiliate_exp_logs  -->  users : user_id:id
affiliate_kpi_records  -->  kpi_definitions : kpi_id:id
affiliate_kpi_records  -->  users : user_id:id
affiliate_lessons  -->  affiliate_courses : course_id:id
affiliate_path_courses  -->  affiliate_courses : course_id:id
affiliate_path_courses  -->  affiliate_learning_paths : path_id:id
affiliate_profiles  -->  affiliate_learning_paths : learning_path_id:id
affiliate_profiles  -->  affiliate_ranks : rank_id:id
affiliate_profiles  -->  users : parent_id:id
affiliate_profiles  -->  users : user_id:id
affiliate_quiz_attempts  -->  affiliate_quizzes : quiz_id:id
affiliate_quiz_attempts  -->  users : user_id:id
affiliate_quiz_options  -->  affiliate_quiz_questions : question_id:id
affiliate_quiz_question_mapping  -->  affiliate_quiz_questions : question_id:id
affiliate_quiz_question_mapping  -->  affiliate_quizzes : quiz_id:id
affiliate_quiz_questions  -->  affiliate_quiz_categories : category_id:id
affiliate_quizzes  -->  affiliate_courses : course_id:id
affiliate_user_badges  -->  users : user_id:id
audit_logs  -->  users : actor_user_id:id
blueprint_matching_tags  -->  tags : tag_id:id
booking_time_slots  -->  class_bookings : booking_id:id
class_bookings  -->  classes : matched_class_id:id
class_bookings  -->  coaching_pathways : pathway_id:id
class_bookings  -->  session_blueprints : blueprint_id:id
class_bookings  -->  users : student_id:id
class_change_logs  -->  classes : class_id:id
class_change_logs  -->  users : editor_id:id
class_feedback_answers  -->  class_feedbacks : class_feedback_id:id
class_feedback_answers  -->  feedback_form_questions : question_id:id
class_feedbacks  -->  class_schedules : schedule_id:id
class_feedbacks  -->  classes : class_id:id
class_feedbacks  -->  feedback_forms : feedback_form_id:id
class_feedbacks  -->  student_profiles : student_id:id
class_participations  -->  classes : class_id:id
class_participations  -->  student_profiles : student_id:id
class_preparation_logs  -->  classes : class_id:id
class_preparation_logs  -->  coaching_sessions : coaching_session_id:id
class_schedule_incident  -->  class_schedules : schedule_id:id
class_schedule_incident  -->  users : reporter_id:id
class_schedules  -->  classes : class_id:id
class_schedules  -->  instructor_profiles : instructor_id:id
class_schedules  -->  users : operator_id:id
class_waitlists  -->  classes : invited_class_id:id
class_waitlists  -->  classes : class_id:id
class_waitlists  -->  student_profiles : student_id:id
classes  -->  class_types : class_type_id:id
classes  -->  feedback_forms : feedback_form_id:id
classes  -->  instructor_profiles : instructor_id:id
classes  -->  services : service_id:id
classes  -->  session_blueprints : blueprint_id:id
classes  -->  users : owner_id:id
classes  -->  users : create_by:id
classes  -->  users : confirmed_by:id
classes  -->  users : operator_id:id
classes  -->  workshop_proposals : workshop_proposal_id:id
coaching_assignments  -->  instructor_profiles : instructor_id:id
coaching_assignments  -->  student_profiles : student_id:id
coaching_assignments  -->  users : consultant_user_id:id
coaching_group_activity_logs  -->  classes : class_id:id
coaching_group_activity_logs  -->  users : user_id:id
coaching_schedule_incident  -->  coaching_slots : slot_id:id
coaching_schedule_incident  -->  users : reporter_id:id
coaching_sessions  -->  disc_test_attempts : reference_disc_attempt_id:id
coaching_sessions  -->  holland_test_attempts : reference_holland_attempt_id:id
coaching_sessions  -->  users : student_id:id
coaching_sessions  -->  users : created_by:id
coaching_sessions  -->  users : operator_id:id
coaching_sessions  -->  users : instructor_id:id
coaching_slots  -->  coaching_sessions : session_id:id
coaching_slots  -->  users : operator_id:id
coaching_survey_questions  -->  coaching_surveys : survey_id:id
coaching_survey_questions  -->  surveys : survey_id:id
coaching_survey_responses  -->  coaching_surveys : survey_id:id
coaching_survey_responses  -->  surveys : survey_id:id
coaching_survey_tag_mappings  -->  surveys : survey_id:id
commission_policy_tiers  -->  commission_policies : policy_id:id
commission_transactions  -->  payment_transactions : order_id:id
commission_transactions  -->  users : beneficiary_user_id:id
complaint_resolutions  -->  complaints : complaint_id:id
complaint_resolutions  -->  users : created_by:id
complaints  -->  classes : class_id:id
complaints  -->  student_profiles : student_id:id
complaints  -->  users : assigned_staff_id:id
consultation_requests  -->  services : service_id:id
consultation_requests  -->  student_profiles : student_id:id
crm_activities  -->  crm_leads : lead_id:id
crm_lead_histories  -->  crm_leads : lead_id:id
crm_lead_histories  -->  crm_stages : old_stage_id:id
crm_lead_histories  -->  crm_stages : new_stage_id:id
crm_lead_histories  -->  users : changed_by:id
crm_lead_tags  -->  crm_leads : lead_id:id
crm_lead_tags  -->  crm_tags : tag_id:id
crm_lead_tags  -->  tags : tag_id:id
crm_leads  -->  affiliate_profiles : referrer_affiliate_id:user_id
crm_leads  -->  classes : class_id:id
crm_leads  -->  crm_lost_reasons : lost_reason_id:id
crm_leads  -->  crm_pipelines : pipeline_id:id
crm_leads  -->  crm_stages : stage_id:id
crm_leads  -->  services : service_id:id
crm_sale_allowed_pipelines  -->  crm_sale_profiles : user_id
crm_sale_allowed_pipelines  -->  users : user_id:id
crm_sale_profiles  -->  users : user_id:id
crm_sales_kpis  -->  users : created_by:id
crm_sales_kpis  -->  users : sales_id:id
crm_stages  -->  crm_pipelines : pipeline_id:id
crm_tasks  -->  crm_leads : lead_id:id
crm_tasks  -->  users : assignee_id:id
disc_answers  -->  disc_options : least_option_id:id
disc_answers  -->  disc_options : most_option_id:id
disc_answers  -->  disc_questions : question_id:id
disc_answers  -->  disc_test_attempts : disc_test_attempt_id:id
disc_detailed_reports  -->  disc_test_attempts : disc_test_attempt_id:id
disc_detailed_reports  -->  holland_results : holland_result_id:id
disc_detailed_reports  -->  survey_responses : survey_response_id:id
disc_detailed_reports  -->  users : locked_by:id
disc_detailed_reports  -->  users : reviewed_by:id
disc_groups  -->  users : owner_user_id:id
disc_options  -->  disc_questions : question_id:id
disc_question_import_logs  -->  disc_tests : disc_test_id:id
disc_question_import_logs  -->  users : imported_by:id
disc_questions  -->  disc_tests : disc_test_id:id
disc_result_payments  -->  disc_test_attempts : disc_test_attempt_id:id
disc_result_payments  -->  payment_transactions : payment_transaction_id:id
disc_results  -->  disc_profile_definitions : matched_profile_id:id
disc_results  -->  disc_test_attempts : disc_test_attempt_id:id
disc_scoring_rules  -->  disc_tests : disc_test_id:id
disc_scoring_rules  -->  users : created_by:id
disc_test_attempts  -->  disc_tests : disc_test_id:id
disc_test_attempts  -->  users : user_id:id
disc_tests  -->  disc_tests : parent_template_id:id
disc_tests  -->  surveys : linked_survey_id:id
document_templates  -->  users : created_by:id
feedback_answers  -->  feedback_form_questions : question_id:id
feedback_answers  -->  feedback_responses : feedback_response_id:id
feedback_form_questions  -->  feedback_forms : feedback_form_id:id
feedback_responses  -->  classes : class_id:id
feedback_responses  -->  feedback_forms : form_id:id
feedback_responses  -->  users : instructor_id:id
feedback_responses  -->  users : student_id:id
holland_answers  -->  holland_questions : question_id:id
holland_answers  -->  holland_test_attempts : attempt_id:id
holland_results  -->  holland_test_attempts : attempt_id:id
holland_test_attempts  -->  disc_test_attempts : disc_attempt_id:id
instructor_applications  -->  users : user_id:id
instructor_availabilities  -->  instructor_profiles : instructor_id:id
instructor_evaluations  -->  instructor_applications : application_id:id
instructor_evaluations  -->  users : reviewer_user_id:id
instructor_internal_ratings  -->  instructor_profiles : instructor_id:id
instructor_profiles  -->  users : user_id:id
instructor_rating_alerts  -->  instructor_profiles : instructor_id:id
internal_questions  -->  internal_test_banks : test_bank_id:id
internal_test_attempts  -->  instructor_profiles : instructor_id:id
internal_test_attempts  -->  internal_test_banks : test_bank_id:id
internal_test_banks  -->  training_topics : topic_id:id
lms_certificates  -->  users : user_id:id
marketing_materials  -->  users : created_by:id
notification_queue  -->  users : user_id:id
notifications  -->  users : user_id:id
password_reset_tokens  -->  users : user_id:id
pathway_sessions  -->  coaching_pathways : pathway_id:id
pathway_sessions  -->  session_blueprints : blueprint_id:id
payment_transactions  -->  classes : class_id:id
payment_transactions  -->  coaching_sessions : coaching_session_id:id
payment_transactions  -->  crm_leads : lead_id:id
payment_transactions  -->  disc_test_attempts : disc_test_attempt_id:id
payment_transactions  -->  referral_codes : referral_code_id:id
payment_transactions  -->  student_profiles : student_id:id
payment_transactions  -->  users : user_id:id
payment_transactions  -->  voucher_issuances : voucher_issuance_id:id
payment_transactions  -->  vouchers : voucher_id:id
recruitment_sessions  -->  instructor_applications : candidate_application_id:id
recruitment_sessions  -->  users : interviewer_user_id:id
referral_codes  -->  users : owner_user_id:id
referral_events  -->  payment_transactions : payment_transaction_id:id
referral_events  -->  referral_codes : referral_code_id:id
referral_events  -->  users : referrer_user_id:id
referral_events  -->  users : referee_user_id:id
referral_reward_rules  -->  referral_campaigns : campaign_id:id
referral_rewards  -->  referral_events : referral_event_id:id
referral_rewards  -->  users : beneficiary_user_id:id
referral_rewards  -->  voucher_issuances : voucher_issuance_id:id
refund_decisions  -->  refund_requests : refund_request_id:id
refund_decisions  -->  users : staff_user_id:id
refund_payout_batches  -->  users : created_by:id
refund_payouts  -->  refund_decisions : refund_decision_id:id
refund_payouts  -->  users : processed_by:id
refund_requests  -->  payment_transactions : transaction_id:id
refund_requests  -->  payment_transactions : payment_transaction_id:id
refund_requests  -->  users : requester_user_id:id
refund_transactions  -->  payment_transactions : payment_transaction_id:id
refund_transactions  -->  refund_decisions : refund_decision_id:id
role_permissions  -->  permissions : permission_id:id
role_permissions  -->  roles : role_id:id
services  -->  class_types : class_type_id:id
session_blueprints  -->  coaching_surveys : survey_id:id
session_blueprints  -->  session_blueprints : prerequisite_blueprint_id:id
session_blueprints  -->  surveys : survey_id:id
signed_documents  -->  document_templates : template_id:id
signed_documents  -->  users : user_id:id
slot_locks  -->  classes : class_id:id
slot_locks  -->  student_profiles : student_id:id
social_accounts  -->  users : user_id:id
student_class_notes  -->  classes : class_id:id
student_class_notes  -->  coaching_sessions : coaching_session_id:id
student_class_notes  -->  student_profiles : student_id:id
student_class_notes  -->  users : author_id:id
student_journeys  -->  coaching_pathways : pathway_id:id
student_journeys  -->  student_profiles : student_id:id
student_profiles  -->  users : user_id:id
student_schedule_attendances  -->  class_schedules : schedule_id:id
student_schedule_attendances  -->  student_profiles : student_id:id
substitute_invitations  -->  instructor_profiles : instructor_id:id
substitute_invitations  -->  substitute_requests : request_id:id
substitute_requests  -->  class_schedules : schedule_id:id
substitute_requests  -->  classes : class_id:id
substitute_requests  -->  instructor_profiles : original_instructor_id:id
substitute_requests  -->  instructor_profiles : substitute_instructor_id:id
survey_questions  -->  surveys : survey_id:id
survey_responses  -->  disc_test_attempts : disc_attempt_id:id
survey_responses  -->  surveys : survey_id:id
survey_tag_rules  -->  survey_questions : question_id:id
survey_tag_rules  -->  surveys : survey_id:id
survey_tag_rules  -->  tags : assign_tag_id:id
system_rules  -->  users : updated_by:id
training_attendances  -->  instructor_profiles : instructor_id:id
training_attendances  -->  training_sessions : training_session_id:id
training_sessions  -->  training_topics : topic_id:id
training_test_attempts  -->  instructor_profiles : instructor_id:id
training_topics  -->  training_programs : program_id:id
user_google_tokens  -->  users : user_id:id
user_invitations  -->  roles : invited_role_id:id
user_invitations  -->  users : invited_by:id
user_roles  -->  roles : role_id:id
user_roles  -->  users : user_id:id
user_tags  -->  tags : tag_id:id
user_tags  -->  users : user_id:id
user_wallets  -->  users : user_id:id
voucher_issuances  -->  student_profiles : student_id:id
voucher_issuances  -->  vouchers : voucher_id:id
node72  -->  users : user_id:id
wallet_transactions  -->  user_wallets : wallet_id:id
withdrawal_requests  -->  user_wallets : wallet_id:id
workshop_proposals  -->  classes : approved_class_id:id
workshop_proposals  -->  feedback_forms : feedback_form_id:id
workshop_proposals  -->  instructor_profiles : instructor_id:id
