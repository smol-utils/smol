

# smol (*Scala, make `out/` load!*)

> A minimal static file server written in Scala 3.

smol is a lightweight library that can be embedded into Scala projects, eliminating the need for npm or Python-based static file servers during development.

For a detailed history of changes, see [CHANGELOG.md](CHANGELOG.md).

---

## Quick Start

Add smol to your Scala project:

```scala
// build.sbt
libraryDependencies += "org.smol-utils" %% "smol" % "0.1.1"
```

### Quick Start: Command Line

Run directly from the terminal with no setup required:

```bash
# With defaults (serves ./out on 127.0.0.1:3030)
sbt "runMain smol.runServer"

# With custom options
sbt "runMain smol.runServer --port 8080 --dir dist"

# All available options
sbt "runMain smol.runServer --port 8080 --dir dist --host 0.0.0.0 --no-log"
```

### Optional: Create a Convenience Alias

For repeated use, add a task to your `build.sbt`:

```scala
// build.sbt
lazy val serve = taskKey[Unit]("Start dev server")
serve := {
  (Compile / runMain).toTask(" smol.runServer --port 3030 --dir out").value
}
```

Then simply run:

```bash
sbt serve
```

**Note:** The `runMain` approach works whether or not you have your own main class, since you're explicitly specifying `smol.runServer`.

### Embedding in Your Application

Use smol as a library within your own code (not via sbt tasks):

```scala
// In your application code, tests, or dev tools
import smol.{Smol, Config}

val server = Smol.start(Config(
  dir = "dist",
  port = 8080,
  logEnabled = true
))

// Server runs in background, continues executing your code
// Use server.stop(0) to shut down when done
```

### Embedding in a Watch-Mode Workflow (`sbt ~run`)

For apps that generate static output (a site generator, Scala.js build, or docs tool), embed smol behind a CLI flag and run the whole loop with `sbt ~run`: every save regenerates the output, and the same server keeps serving it.

```scala
import smol.{Smol, Config}

@main def run(args: String*): Unit =
  generateSite() // write your output to ./out

  if !args.contains("--serve") then return

  val port = sys.props.get("smol.port").flatMap(_.toIntOption).getOrElse(3030)

  // Each ~run cycle re-enters main while the server from the previous cycle
  // is still bound to the port. Treat BindException as "already serving".
  try
    val server = Smol.start(Config(dir = "out", port = port))
    sys.addShutdownHook(server.stop(0))
  catch case _: java.net.BindException => ()
```

Run it with:

```bash
sbt -Dsmol.port=3030 '~run --serve'
```

The pieces that make this work:

- **`--serve` flag**: production runs of your app skip the server entirely; only the dev loop starts it.
- **`-Dsmol.port` system property**: lets a Makefile or CI override the port without touching code.
- **`BindException` is expected, not an error**: the first `~run` cycle binds the port; later cycles find it taken because the original server is still up and serving the freshly regenerated files.
- **Shutdown hook**: the server stops when sbt itself exits (Ctrl-C twice or `exit`).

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
| `logEnabled` | `Boolean` | `true` | Enable/disable request logging to console |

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

smol is a single library that can be used in two ways:

| Usage Pattern | Who it's for | Example | Use Cases |
|---------------|--------------|---------|-----------|
| **Build Integration** | Scala developers previewing local output | `sbt serve` (custom alias) | Preview Scala.js output, static site builds, or docs generated by mdoc |
| **Programmatic API** | Tooling authors or test harnesses | `Smol.start(Config(...))` | Embed in dev tools, DSL-to-HTML generators, or integration tests |

Both patterns use the same lightweight wrapper around Java's `SimpleFileServer`.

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

Possibly in the future. For now, smol focuses on being a library for Scala developers. A standalone CLI would require packaging (GraalVM native-image or similar) and distribution infrastructure. If there's demand, this could be explored as a future enhancement.

---

**What MIME types does smol support?**

MIME types are provided by the JDK's `SimpleFileServer`. Common web types (HTML, CSS, JS, PNG, JPG, etc.) are covered automatically. On Java 18, unknown extensions (including `.wasm`) are served as `application/octet-stream`. Java 21+ includes proper MIME type support for WebAssembly files.
