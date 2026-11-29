# Storage Encryption: SQLCipher + TEE Key Derivation

## Threat model

At-rest confidentiality of the local Room database against physical
extraction, backup abuse, and casual local attack. Keys are bound to the
device's hardware security environment (TEE, StrongBox where present).

## Envelope architecture

1. **Master key (KEK):** RSA-4096, OAEP-SHA-256, generated inside the
   Android KeyStore. `setIsStrongBoxBacked(true)` is attempted first;
   on `StrongBoxUnavailableException` the key is regenerated TEE-backed.
   This fallback is explicit code, not automatic.
2. **DEK / passphrase:** 32 random bytes from `SecureRandom`, used solely
   as the SQLCipher passphrase. Never persisted in plaintext.
3. **Envelope:** DEK wrapped with the KEK public key; ciphertext plus a
   SHA-256 checksum written to `filesDir/secure_db.envelope` via
   temp-file + atomic rename (0600, app-UID private).
4. **Unwrap:** private-key decryption occurs inside TEE at each startup.

## Dependencies (pin exact versions at build time)

- `net.zetetic:sqlcipher-android:<latest 4.x>` (community edition;
  classes under `net.zetetic.database.sqlcipher`)
- `androidx.room:room-runtime` / `room-ktx`

Legacy `net.sqlcipher` artifacts are deprecated; do not mix editions.

## Known limits (stated, not glossed over)

- `SupportOpenHelperFactory` retains the passphrase reference for the
  life of the DB connection. Zeroing our copy narrows exposure only.
- If the envelope is lost or corrupted, the database is unrecoverable.
  Back up the envelope only via user-visible, authenticated flows.
- Migrations are mandatory and explicit: no destructive fallback.

## Fail-closed behavior

Any `GeneralSecurityException`, checksum mismatch, or missing envelope
without a provisioning path escalates to `DatabaseUnlockException`;
`:app` terminates the process (`Runtime.getRuntime().halt(1)`) after
flushing signed audit logs. No degraded-mode operation.
