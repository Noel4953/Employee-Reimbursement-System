# Account migration

Before deployment, rotate any previously used database credentials and revoke the old account. Use a dedicated least-privilege MySQL account. Inject ERS_DB_URL (JDBC URL without credentials), ERS_DB_USER and ERS_DB_PASSWORD from the deployment secret store. Use HTTPS and verified database TLS.

Back up the database securely. Check that user_table.password accepts at least 255 characters and that username is unique. Suspend legacy logins and replace existing plaintext credentials through an administrator-controlled identity-verified reset before reopening access. Generate each replacement with Passwords.hash in trusted administration tooling. Never put a password in a command line or log. No automatic plaintext fallback exists. Revoke existing sessions. New registrations are employees. Grant finance roles separately after approval.

Run mvn clean package with JDK 17. Deploy the WAR to a javax.servlet 4 compatible container. Test sign-in, a profile edit with empty password fields, and a password change with correct and incorrect current credentials using disposable accounts. Verify the previous password fails after a change. If migration fails, keep access closed until the issue is corrected. Do not restore plaintext logins.
