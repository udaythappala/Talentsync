# Recruitment Service
Java 17, port 8084, PostgreSQL recruitment_db. Import as Maven project in STS. Set DB_USERNAME, DB_PASSWORD, JWT_SECRET and INTERNAL_SERVICE_TOKEN to the same values used by the other services. Start Eureka and Application Service before testing. Hibernate creates tables in the manually created database.

Status delivery is asynchronous. Failed events remain in recruitment_outbox after ten attempts; after correcting the cause, reset status to PENDING, retry_count to 0 and next_attempt_at to current_timestamp for the failed event. Later events for that application wait for the earlier event.

Maven compilation and runtime integration have not been verified. Only basic transition unit tests are included. No frontend or Postman files.
