# Publishing to Maven Central

This document explains how to publish new versions of smol to Maven Central.

## Prerequisites

1. **Sonatype Account**: Sign in at https://central.sonatype.com/ with GitHub SSO
2. **Namespace Verified**: `org.smol-utils` namespace must be verified (already done)
3. **GPG Key**: For signing artifacts
4. **API Token**: Sonatype credentials for publishing

## One-Time Setup

### 1. Generate GPG Key

```bash
gpg --gen-key
# Follow prompts:
# - Name: (your name)
# - Email: (your email)
# - Passphrase: (create a strong one, save it!)
```

List your keys to get the key ID:
```bash
gpg --list-keys
# Look for the key ID (8-character hex after "rsa")
```

Publish your public key to a keyserver:
```bash
gpg --keyserver keyserver.ubuntu.com --send-keys <YOUR_KEY_ID>
```

### 2. Configure sbt Credentials

Create `~/.sbt/1.0/sonatype.sbt`:
```scala
credentials += Credentials(
  "Sonatype Nexus Repository Manager",
  "central.sonatype.com",
  "<your-sonatype-username>",  // From API token
  "<your-sonatype-password>"   // From API token
)
```

Create `~/.sbt/1.0/pgp.sbt`:
```scala
usePgpKeyHex("<YOUR_KEY_ID>")
```

## Publishing a Release

### 1. Update Version

Edit `build.sbt` and remove `-SNAPSHOT`:
```scala
version := "0.1.0"  // Remove -SNAPSHOT
```

### 2. Run Tests

```bash
sbt test
```

### 3. Publish

```bash
# Create signed artifacts and publish to Sonatype
sbt publishSigned

# Release to Maven Central (makes it publicly available)
sbt sonatypeBundleRelease
```

### 4. Tag Release

```bash
git tag -a v0.1.0 -m "Release v0.1.0"
git push origin v0.1.0
```

### 5. Bump Version

Edit `build.sbt` for next development cycle:
```scala
version := "0.2.0-SNAPSHOT"
```

Commit and push:
```bash
git add build.sbt
git commit -m "Bump version to 0.2.0-SNAPSHOT"
git push
```

## Troubleshooting

**"gpg: signing failed: No secret key"**
- Run `gpg --list-secret-keys` to verify your key exists
- Make sure the key ID in `~/.sbt/1.0/pgp.sbt` matches

**"Unauthorized"**
- Verify credentials in `~/.sbt/1.0/sonatype.sbt` match your API token
- Regenerate API token in Sonatype if needed

**"Namespace not verified"**
- Check https://central.sonatype.com/ that `org.smol-utils` shows as verified
- Verify DNS TXT record is still present: `dig TXT smol-utils.org`

## Resources

- [Sonatype Central Portal](https://central.sonatype.com/)
- [sbt-sonatype documentation](https://github.com/xerial/sbt-sonatype)
- [PGP signing guide](https://www.scala-sbt.org/1.x/docs/Using-Sonatype.html)
