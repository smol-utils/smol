package smol

import com.sun.net.httpserver.{ HttpExchange, HttpHandler, HttpServer }
import com.sun.net.httpserver.SimpleFileServer
import java.net.InetSocketAddress
import java.nio.file.{ Files, Path }

final case class Config(
    dir: String = "out",
    host: String = "127.0.0.1",
    port: Int = 3030,
    logEnabled: Boolean = true,
    spa: Boolean = false,
)

trait Logger:
  def log(msg: => String): Unit

object Logger:
  object Console extends Logger:
    def log(msg: => String): Unit = println(msg)

  object Noop extends Logger:
    def log(msg: => String): Unit = ()

object Smol:

  def parseArgs(args: Array[String], base: Config = Config()): Config =
    def opt(flag: String): Option[String] =
      val i  = args.indexOf(flag)
      val sp = if i >= 0 && i + 1 < args.length then Some(args(i + 1)) else None
      val eq = args.find(_.startsWith(s"$flag=")).flatMap(_.split("=", 2).lift(1))
      eq.orElse(sp)

    val port = opt("--port").flatMap(_.toIntOption).getOrElse(base.port)
    val dir  = opt("--dir").getOrElse(base.dir)
    val host = opt("--host").getOrElse(base.host)
    val log  = !args.contains("--no-log")
    val spa  = args.contains("--spa")
    base.copy(port = port, dir = dir, host = host, logEnabled = log, spa = spa)

  def start(
      config: Config,
      logger: Logger = Logger.Console,
  ): HttpServer =
    // 1. Set up paths and server
    val root   = Path.of(config.dir).toAbsolutePath.normalize()
    val server = HttpServer.create(new InetSocketAddress(config.host, config.port), 0)

    // 2. Create file handler
    val fileHandler = SimpleFileServer.createFileHandler(root)

    // 3. Register request handler
    server.createContext(
      "/",
      (ex: HttpExchange) =>
        val t0     = System.nanoTime()
        val method = ex.getRequestMethod
        val path   = Option(ex.getRequestURI.getPath).getOrElse("/")

        if config.logEnabled then logger.log(s"[REQ] $method $path")

        def serveHtml(file: Path): Boolean =
          val isHead = method == "HEAD"
          val bytes  = if isHead then Array.emptyByteArray else Files.readAllBytes(file)
          val h      = ex.getResponseHeaders
          h.set("Content-Type", "text/html; charset=utf-8")
          h.set("Cache-Control", "no-store")
          h.set("X-Content-Type-Options", "nosniff")
          // sendResponseHeaders: -1 means "no body" (required for HEAD); 0 would mean chunked
          val responseLength: Long = if isHead then -1L else bytes.length.toLong
          ex.sendResponseHeaders(200, responseLength)
          val os = ex.getResponseBody
          try os.write(bytes)
          finally os.close()
          true

        // Extensionless paths: try the .html alias, then (in SPA mode) fall back to index.html.
        // Paths with an extension are never SPA-rewritten, so missing assets still 404.
        val handled =
          if !path.endsWith("/") && !path.contains(".") then
            val candidate = root.resolve(path.stripPrefix("/") + ".html").normalize()
            if candidate.startsWith(root) && Files.isRegularFile(candidate) then serveHtml(candidate)
            else if config.spa then
              val index = root.resolve("index.html")
              if Files.isRegularFile(index) then serveHtml(index) else false
            else false
          else false

        // Fallback: delegate to standard file handler
        if !handled then fileHandler.handle(ex)

        // Log completion
        if config.logEnabled then
          val elapsed = System.nanoTime() - t0
          logger.log(s"[END] $method $path (${elapsed}ns)")
    )

    // 4. Configure and start server
    server.setExecutor(null)
    server.start()
    if config.logEnabled then logger.log(s"[smol] Serving $root at http://${config.host}:${server.getAddress.getPort}")

    // 5. Add shutdown hook
    Runtime.getRuntime.addShutdownHook(
      new Thread(() =>
        try server.stop(0)
        catch case _: InterruptedException => () // suppress Ctrl-C stack trace
      )
    )
    server
