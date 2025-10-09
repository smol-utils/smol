

# smol (*Scala, make `out/` load!*)

> A minimal static file server written in Scala 3.

smol is available as an sbt/scala-cli plugin and as a lightweight library that can be embedded into other Scala projects.

---

### Roadmap

**Basic Server - Implemented**

- Serve files from a configurable directory (default: `out/`) using Java’s built-in `SimpleFileServer`.

- Provide default directory listing when no `index.html` is present.

- Handle missing files gracefully and infer MIME types automatically via the JDK.

**Extensionless Routing - Implemented**

- Support extensionless routing (e.g., `/about` → `about.html`) for cleaner URLs.

- Show routing resolution in debug logs for transparency.

**Logging - Implemented**

- Configurable logging levels: `off`, `basic`, `debug`, and `trace`.

- **basic** (default): method, path, status, and bytes sent.  

  Example:  

  `GET /about 200 2.1KB`

- **debug**: includes resolved target (`/about → about.html`) and 404s.  

- **trace**: adds request timing and selected headers for detailed inspection.

- Library users can inject their own logger.

**Configuration - Implemented**

- Support configuration options for `dir`, `port`, and log level.

---

## Future Enhancements

**File Watch and Auto Reload**

- Detect changes in the served directory and trigger browser reload
- Use a lightweight Scala file watcher with no external dependencies

**Additional Features**

- scala-cli plugin support
- Configurable logging levels (basic, debug, trace)

---

## Quick Start

Add smol to your Scala project:

```scala
// build.sbt
libraryDependencies += "io.github.ravjot" %% "smol" % "0.1.0"
```

Then run the server:

```bash
sbt run
```

That's it! Your `out/` directory is now being served at `http://127.0.0.1:3030`.

### Custom sbt Task

For a custom command like `sbt serve`:

```scala
// build.sbt
lazy val serve = taskKey[Unit]("Start dev server")
serve := (Compile / runMain).toTask(" smol.Main").value
```

Or with custom settings:

```scala
// project/DevServer.scala
import smol.{Smol, Config}

@main def devServer(): Unit =
  Smol.start(Config(dir = "dist", port = 8080))
  Thread.currentThread().join()
```

```scala
// build.sbt
addCommandAlias("serve", "runMain devServer")
```

---

## How to Use

### Basic Usage

```scala
import smol.{Smol, Config}

// Start with defaults (serves ./out on 127.0.0.1:3030 with logging)
val server = Smol.start(Config())

// Custom configuration
val server = Smol.start(Config(
  dir = "build",
  host = "0.0.0.0",
  port = 8080,
  logEnabled = false
))
```

### Configuration Options

| Option | Type | Default | Description |
|--------|------|---------|-------------|
| `dir` | `String` | `"out"` | Directory to serve files from |
| `host` | `String` | `"127.0.0.1"` | Host to bind to (`0.0.0.0` for all interfaces) |
| `port` | `Int` | `3030` | Port to listen on |
| `logEnabled` | `Boolean` | `true` | Enable request/response logging |

### CLI Argument Parsing

```scala
// Parse command-line arguments
val config = Smol.parseArgs(args)
val server = Smol.start(config)

// Supports: --port, --dir, --host, --no-log
// Example: --port 8080 --dir build --no-log
```

### Custom Logger

Inject your own logger for custom log handling (files, Slack, metrics, etc):

```scala
import smol.{Smol, Config, Logger}

// Custom logger implementation
val fileLogger = new Logger {
  def log(msg: => String): Unit = {
    // Write to file, send to Slack, emit metrics, etc.
    java.nio.file.Files.writeString(
      java.nio.file.Paths.get("server.log"),
      msg + "\n",
      java.nio.file.StandardOpenOption.APPEND
    )
  }
}

val server = Smol.start(Config(), fileLogger)
```

Built-in loggers:
- `Logger.Console` - Logs to stdout (default)
- `Logger.Noop` - Silent operation

---

### FAQ

**Why would I use this instead of `npx serve` or `python -m http.server`?**

If you're working on a Scala project, smol means **zero external dependencies**:
- No Node.js/npm installation required
- No Python required
- Runs entirely on the JVM you already have
- Integrates seamlessly into your sbt workflow

For Scala developers building static sites, Scala.js apps, or documentation, smol keeps your toolchain pure Scala.

---

**Why not just use `jwebserver`?**

`jwebserver` is excellent for one-off static hosting. **smol** wraps the same `SimpleFileServer` foundation but adds:
- Extensionless routing for cleaner URLs (`/about` → `about.html`)
- Injectable custom loggers for testing and monitoring
- Embeddable library API for programmatic use
- Integration as a Scala project dependency

If you only need a quick throwaway server with no special features, `jwebserver` is perfect.

---

**How should I use smol?**

Each distribution targets a different workflow boundary - from build integration to programmatic use.

| Form | Who it's for | Example Command / Entry Point | Integration Style | Example Use Cases |
|------|---------------|-------------------------------|-------------------|-------------------|
| **Library** | Tooling authors or test harnesses | `Smol.start(Config(...))` | Programmatic API | Use in integration tests, embed in dev tools or DSL-to-HTML generators, or spin up local servers inside apps |
| **sbt Plugin** | Scala developers previewing local output | `sbt run` or custom `sbt serve` alias | Integrated into your build | Preview Scala.js output, static site builds, or docs generated by mdoc or custom build tasks |

Both use the same codepath - a minimal wrapper around Java's `SimpleFileServer` - keeping the behavior consistent across plugin and API usage.

---

**Is smol production-ready?**  
No - and it doesn’t need to be.  

smol is for *development and testing* environments where you want a tiny, predictable, dependency-free server that “just serves `out/`.”

---

**Why Scala 3?**  

smol exists to show how idiomatic, modern Scala can express small, composable tools with almost zero boilerplate - a clean example of using Scala where it’s rarely applied.

---

**Will smol support HTTPS or advanced features?**

Probably not. The goal is clarity, not feature creep.
If you need full HTTPS, caching, or compression, put a real proxy (like Caddy or nginx) in front of it. smol's job is to serve files - simply and correctly.

---

**Will smol have a standalone CLI?**

Possibly in the future. For now, smol focuses on being a library and sbt/scala-cli plugin for Scala developers.
A standalone CLI would require packaging (GraalVM native-image or similar) and distribution infrastructure. If there's demand, this could be explored as a future enhancement.
