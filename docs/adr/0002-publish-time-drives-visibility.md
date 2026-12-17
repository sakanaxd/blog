# Scheduled Posts go live by time comparison, not a background job

A Post stores the time it becomes visible. It counts as Published whenever that time is at or before now, and as Scheduled while that time is in the future. There is no job that flips a status column. We chose this so that a Post can never miss its publish time because the server was down or a job failed. All times are stored in UTC.

## Considered Options

- **A scheduled job that sets Scheduled Posts to Published every minute**: rejected because it can miss runs, needs retry and catch-up logic, and lets the stored status drift from the truth.
