# Tasks

## Foundation

- [ ] Add persistence dependencies and local PostgreSQL configuration
- [ ] Add Flyway migration for users, upload credentials, and daily activity
- [ ] Add a test fixture for an authenticated upload credential

## Daily activity

- [ ] Define upload request and response DTOs
- [ ] Implement credential authentication
- [ ] Implement idempotent daily activity upsert
- [ ] Add validation and error responses

## Report

- [ ] Implement daily report calculation
- [ ] Add a report query endpoint or email-ready report service
- [ ] Add MockMvc and repository tests for valid, duplicate, and backfill uploads

## Learning handoff

- [ ] Run the project tests
- [ ] Explain the request flow and each changed module with the project learning Skill
- [ ] Review the change against the activity specification before archive
