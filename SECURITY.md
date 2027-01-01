# Security Policy

## Scope
Universal Glass UI is designed to run without root and use public Android APIs.

## Reporting
Please do not publish private device logs, notification content, personal photos, access tokens, signing keys or account data in issues. Report security concerns privately to the repository owner until a dedicated security contact is published.

## Development rules
- Never commit signing keys, keystores, passwords, API tokens or local.properties.
- Keep notification content and imported images on-device unless a future feature explicitly documents and obtains consent for network transfer.
- Request sensitive permissions only when the related feature is enabled.
- Sanitize logs and bug reports.
