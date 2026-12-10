# Activity Specification

## Requirements

### Requirement: Daily activity upload

The system SHALL accept an authenticated daily activity summary containing an activity date, time zone, steps, and exercise minutes.

#### Scenario: Valid upload

- GIVEN a valid upload credential
- WHEN the client submits a valid daily summary
- THEN the system stores the summary for the credential owner

### Requirement: Idempotent daily activity

The system SHALL keep at most one daily activity summary for each user and activity date.

#### Scenario: Retry the same upload

- GIVEN a daily summary already exists
- WHEN the client submits the same date again
- THEN the system updates the daily summary without adding a duplicate record

### Requirement: Recoverable synchronization

The system SHALL allow a client to upload a previous date after a delayed or failed synchronization.

#### Scenario: Backfill a previous date

- GIVEN the previous date has no stored summary
- WHEN the client submits that date after a later date has been stored
- THEN the system stores the previous date and makes it available for report calculation
