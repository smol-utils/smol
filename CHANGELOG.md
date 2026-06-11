# Changelog

All notable changes to smol are documented here.

## [Unreleased]

### Added
- `--spa` flag / `Config(spa = true)`: SPA fallback mode. Unmatched extensionless routes serve `index.html` (200) so client-side routes like `/users/123` work; paths with extensions still 404 normally
- Publishing metadata for Maven Central distribution
- Quick Start guide with recommended custom alias pattern
- FAQ comparing smol to npm serve and python http.server
- Makefile serve target with Make-idiomatic variable support (PORT, DIR, HOST, NOLOG)
- Clickable URL output in Main.scala with clearer startup messages

### Changed
- Restructured documentation to prioritize custom command aliases over `sbt run`
- Updated "How should I use smol?" table to reflect library-only approach
- Reorganized README to show command-line usage first (sbt runMain), then optional convenience alias
- Fixed README build.sbt examples to use runMain pattern (cannot import deps during build.sbt evaluation)
- Removed project/DevServer.scala example (incompatible: sbt project/ uses Scala 2.12, smol is Scala 3 only)
- Updated README version reference from 0.1.0 to 0.1.1
- Improved error message to mention default directory

### Fixed
- Ctrl-C now exits cleanly without stack traces (catch InterruptedException in both shutdown hook and main thread)
- HEAD responses on aliased paths now send -1 content length per the HttpExchange contract, eliminating a JDK warning on every HEAD request

## [0.1.0-SNAPSHOT]

### Added
- Config/Logger abstraction for configurable server with injectable logging ([#3](https://github.com/smol-utils/smol/pull/3))
  - `Config` case class for server configuration (dir, host, port, logEnabled)
  - `Logger` trait with Console and Noop implementations
  - Custom logger injection support for testing and monitoring

- Comprehensive test suite ([#2](https://github.com/smol-utils/smol/pull/2))
  - 13 tests covering smoke tests, basic file serving, extensionless routing, logging, argument parsing, security, and headers
  - All tests use ephemeral ports to avoid conflicts

- Build infrastructure and tooling ([#1](https://github.com/smol-utils/smol/pull/1))
  - Makefile with common development tasks
  - Updated .gitignore for Scala/sbt projects
  - Documentation improvements

### Core Features (Initial Release)
- Static file server using Java's built-in `SimpleFileServer`
- Extensionless routing (e.g., `/about` → `about.html`)
- Proper MIME type handling via JDK
- HEAD request support
- Dev-friendly HTTP headers (`Cache-Control: no-store`, `X-Content-Type-Options: nosniff`)
- Path traversal protection
- Request/response logging with pluggable logger interface
- CLI argument parsing for `--port`, `--dir`, `--host`, `--no-log`
- Zero external dependencies (pure Scala 3 + JDK 18+)
