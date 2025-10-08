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

    // TODO(human): Implement the aliasing handler that wraps fileHandler.
    // This handler should:
    // 1. Get the request path from ex.getRequestURI.getPath
    // 2. Check if path has no trailing slash AND no dot (extension)
    // 3. If true, try to find path + ".html" in the root directory
    // 4. If the .html file exists (and is within root for security), serve it
    // 5. Otherwise, delegate to fileHandler for normal file serving
    //
    // Security note: Use .normalize() and check .startsWith(root) to prevent
    // path traversal attacks (e.g., requests like "/../etc/passwd")
    //
    // The handler type is: HttpHandler, which is (HttpExchange) => Unit in Scala
    // Use Files.isRegularFile(path) to check if a file exists
    // Use Files.readAllBytes(path) to read file contents
    // Set Content-Type header: ex.getResponseHeaders.set("Content-Type", "text/html; charset=utf-8")
    // Send response: ex.sendResponseHeaders(200, bytes.length)
    // Write body: ex.getResponseBody.write(bytes) then close()
 
    val aliasingHandler: HttpHandler = ???

    server.createContext("/", aliasingHandler)
    server.setExecutor(null)
    server.start()
    println(s"[smol] Serving $root at http://$host:${server.getAddress.getPort}")
    Runtime.getRuntime.addShutdownHook(new Thread(() => server.stop(0)))
    server
    
