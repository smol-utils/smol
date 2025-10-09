package smol

import com.sun.net.httpserver.{HttpServer, HttpHandler, HttpExchange}
import com.sun.net.httpserver.SimpleFileServer
import java.net.InetSocketAddress
import java.nio.file.{Path, Files}

object Smol:

  /** Minimal "just serve the folder" dev server. */
  def startBasic(dir: String = "out",
                 host: String = "0.0.0.0",
                 port: Int = 3030,
                 log: Boolean = true): HttpServer =
    val root = Path.of(dir).toAbsolutePath.normalize()
    val server = HttpServer.create(new InetSocketAddress(host, port), 0)

    val handler = SimpleFileServer.createFileHandler(root)
    server.createContext("/", handler)
    server.setExecutor(null) // default executor
    server.start()
    println(s"[smol] Serving $root at http://$host:${server.getAddress.getPort}")

    // Cleanup hook for Ctrl-C
    Runtime.getRuntime.addShutdownHook(new Thread(() => server.stop(0)))
    server

  /** Server with extensionless routing: /page -> /page.html */
  def startWithAliases(dir: String = "out",
                       host: String = "0.0.0.0",
                       port: Int = 3030,
                       log: Boolean = true): HttpServer =
    val root = Path.of(dir).toAbsolutePath.normalize()
    val server = HttpServer.create(new InetSocketAddress(host, port), 0)

    val fileHandler = SimpleFileServer.createFileHandler(root)

    val aliasingHandler: HttpHandler = (ex: HttpExchange) =>
      val path   = Option(ex.getRequestURI.getPath).getOrElse("/")
      val method = ex.getRequestMethod

      // Only alias if not a directory and no explicit extension
      if !path.endsWith("/") && !path.contains(".") then
        val candidate = root.resolve(path.stripPrefix("/") + ".html").normalize()
        val withinRoot = candidate.startsWith(root)
        if withinRoot && Files.isRegularFile(candidate) then
          val bytes =
            if method == "HEAD" then Array.emptyByteArray
            else Files.readAllBytes(candidate)

          val h = ex.getResponseHeaders
          h.set("Content-Type", "text/html; charset=utf-8")
          h.set("Cache-Control", "no-store")
          h.set("X-Content-Type-Options", "nosniff")
          ex.sendResponseHeaders(200, bytes.length)
          val os = ex.getResponseBody
          try os.write(bytes)
          finally os.close()

      // fallback: use standard JDK static handler
      fileHandler.handle(ex)

    server.createContext("/", aliasingHandler)
    server.setExecutor(null)
    server.start()
    println(s"[smol] Serving $root at http://$host:${server.getAddress.getPort}")
    Runtime.getRuntime.addShutdownHook(new Thread(() => server.stop(0)))
    server
    
