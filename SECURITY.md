# Security Policy

## Supported Versions
| Version | Supported |
| --- | --- |
| 1.0.x | yes |
| < 1.0 | no |

## Reporting a Vulnerability
Report vulnerabilities privately to **security@example.invalid** (TODO: replace
with a real address before publishing). Critical reports are acknowledged within 24 hours.

## Security Posture

**Implemented in this skeleton**
* Cleartext traffic disabled (`network_security_config.xml`)
* Backups disabled (`allowBackup=false`)
* Release builds minified and resource-shrunk
* Architecture test enforcing that `core:domain` has no Android/data-layer dependencies

**Target posture — NOT yet implemented (module stubs only)**
* Hardware-backed (TEE/StrongBox) key storage
* SQLCipher-encrypted local database
* TLS with SPKI SHA-256 certificate pinning
* Immutable audit logging
