package smol

import java.net.http.{ HttpClient, HttpRequest, HttpResponse }
import java.net.URI
import java.nio.file.{ Files, Path }
import java.time.Duration

/** Shared helpers for integration-style HTTP tests. */
trait TestSupport:

  /** Create a temp directory, run body(dir), and always delete it. */
  def withTempSite(body: Path => Unit): Unit =
    val dir = Files.createTempDirectory("smol-")
    try body(dir)
    finally deleteRecursively(dir)

  /** Recursive delete */
  private def deleteRecursively(p: Path): Unit =
    if Files.exists(p) then
      if Files.isDirectory(p) then
        val it = Files.list(p)
        try it.forEach(deleteRecursively)
        finally it.close()
      Files.deleteIfExists(p)

  /** Shared Java 11+ HTTP client for requests. */
  lazy val client: HttpClient =
    HttpClient
      .newBuilder()
      .connectTimeout(Duration.ofSeconds(3))
      .followRedirects(HttpClient.Redirect.NORMAL)
      .build()

  /** Simple GET returning (status, headers, body). */
  def httpGet(url: String): (Int, Map[String, String], String) =
    val req = HttpRequest.newBuilder(URI.create(url)).GET().build()
    val res = client.send(req, HttpResponse.BodyHandlers.ofString())
    (res.statusCode(), headerMap(res), res.body())

  /** Simple HEAD returning (status, headers, body). */
  def httpHead(url: String): (Int, Map[String, String], String) =
    val req = HttpRequest
      .newBuilder(URI.create(url))
      .method("HEAD", HttpRequest.BodyPublishers.noBody())
      .build()
    val res = client.send(req, HttpResponse.BodyHandlers.ofString())
    (res.statusCode(), headerMap(res), res.body())

  /** Convert Java header map to Scala Map[String,String] (first value only). */
  private def headerMap(res: HttpResponse[?]): Map[String, String] =
    import scala.jdk.CollectionConverters.*
    res.headers().map().asScala.view.mapValues(_.get(0)).toMap
