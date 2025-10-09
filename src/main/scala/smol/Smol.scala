package smol

import com.sun.net.httpserver.{HttpServer, HttpHandler, HttpExchange}
import com.sun.net.httpserver.SimpleFileServer
import java.net.InetSocketAddress
import java.nio.file.{Path, Files}

/** Configuration for the static file server. */
final case class Config(
  dir: String = "out",
  host: String = "127.0.0.1",
  port: Int = 3030,
  logEnabled: Boolean = true
)

/** Logging abstraction for testable output. */
trait Logger:
  def log(msg: => String): Unit

object Logger:
  /** Logs to stdout. */
  object Console extends Logger:
    def log(msg: => String): Unit = println(msg)

  /** No-op logger for silent operation. */
  object Noop extends Logger:
    def log(msg: => String): Unit = ()

object Smol:

  /** Parse CLI arguments into Config. */
  def parseArgs(args: Array[String], base: Config = Config()): Config =
    def opt(flag: String): Option[String] =
      val i = args.indexOf(flag)
      val sp = if i >= 0 && i + 1 < args.length then Some(args(i + 1)) else None
      val eq = args.find(_.startsWith(s"$flag=")).flatMap(_.split("=", 2).lift(1))
      eq.orElse(sp)

    val port = opt("--port").flatMap(_.toIntOption).getOrElse(base.port)
    val dir = opt("--dir").getOrElse(base.dir)
    val host = opt("--host").getOrElse(base.host)
    val log = !args.contains("--no-log")
    base.copy(port = port, dir = dir, host = host, logEnabled = log)

  /** Start the static file server with extensionless routing. */
  def start(
    config: Config,
    logger: Logger = Logger.Console
  ): HttpServer =
    val root = Path.of(config.dir).toAbsolutePath.normalize()
    val server = HttpServer.create(new InetSocketAddress(config.host, config.port), 0)

    server.createContext("/", buildHandler(root, config, logger))
    server.setExecutor(null)
    server.start()
    if config.logEnabled then
      logger.log(s"[smol] Serving $root at http://${config.host}:${server.getAddress.getPort}")
    Runtime.getRuntime.addShutdownHook(new Thread(() => server.stop(0)))
    server

  private def buildHandler(root: Path, config: Config, logger: Logger): HttpHandler =
    val fileHandler = SimpleFileServer.createFileHandler(root)
    (ex: HttpExchange) =>
      val t0 = System.nanoTime()
      val method = ex.getRequestMethod
      val path = Option(ex.getRequestURI.getPath).getOrElse("/")

      if config.logEnabled then
        logger.log(s"[REQ] $method $path")

      // Try extensionless .html aliasing first
      val handled =
        if !path.endsWith("/") && !path.contains(".") then
          val candidate = root.resolve(path.stripPrefix("/") + ".html").normalize()
          if candidate.startsWith(root) && Files.isRegularFile(candidate) then
            serveAlias(ex, candidate, method)
            true
          else
            false
        else
          false

      // fallback: delegate to standard file handler
      if !handled then
        fileHandler.handle(ex)

      // Log completion
      if config.logEnabled then
        val elapsed = System.nanoTime() - t0
        logger.log(s"[END] $method $path (${elapsed}ns)")

  private def serveAlias(ex: HttpExchange, file: Path, method: String): Unit =
    val bytes = if method == "HEAD" then Array.emptyByteArray else Files.readAllBytes(file)
    val h = ex.getResponseHeaders
    h.set("Content-Type", "text/html; charset=utf-8")
    h.set("Cache-Control", "no-store")
    h.set("X-Content-Type-Options", "nosniff")
    ex.sendResponseHeaders(200, bytes.length)
    val os = ex.getResponseBody
    try os.write(bytes)
    finally os.close()
    
