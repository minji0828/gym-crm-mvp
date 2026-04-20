# 데이터베이스 스키마 초안

## members
- id
- name
- phone
- emergency_contact
- memo
- created_at
- updated_at

## memberships
- id
- member_id
- plan_name
- status
- start_date
- end_date
- freeze_start_date
- freeze_end_date
- created_at
- updated_at

## checkins
- id
- member_id
- checked_in_at
- handled_by
- memo

## pt_packages
- id
- member_id
- trainer_name
- total_sessions
- remaining_sessions
- expires_at
- created_at
- updated_at

## pt_sessions
- id
- pt_package_id
- session_date
- note
- handled_by

## billing_records
- id
- member_id
- amount
- status
- due_date
- updated_by
- updated_at

## refund_cancellations
- id
- member_id
- type
- reason
- requested_at
- processed_at
- processed_by
