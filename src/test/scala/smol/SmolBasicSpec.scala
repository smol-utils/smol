package smol

import org.scalatest.funsuite.AnyFunSuite
import java.nio.file.Files

class SmolBasicSpec extends AnyFunSuite with TestSupport:

  test("GET / serves index.html (200)") {
    withTempSite { root =>
      Files.writeString(root.resolve("index.html"), "<h1>home</h1>")
      val s = Smol.startBasic(dir = root.toString, host = "127.0.0.1", port = 0, log = false)
      try
        val base = s"http://127.0.0.1:${s.getAddress.getPort}"
        val (status, _, body) = httpGet(s"$base/")
        assert(status == 200)
        assert(body.contains("home"))
      finally s.stop(0)
    }
  }

  test("GET /page.html returns file (200)") {
    withTempSite { root =>
      Files.writeString(root.resolve("page.html"), "OK")
      val s = Smol.startBasic(dir = root.toString, host = "127.0.0.1", port = 0, log = false)
      try
        val base = s"http://127.0.0.1:${s.getAddress.getPort}"
        val (status, _, body) = httpGet(s"$base/page.html")
        assert(status == 200)
        assert(body == "OK")
      finally s.stop(0)
    }
  }

  test("HEAD /page.html returns headers and no body (200)") {
    withTempSite { root =>
      Files.writeString(root.resolve("page.html"), "HEAD")
      val s = Smol.startBasic(dir = root.toString, host = "127.0.0.1", port = 0, log = false)
      try
        val base = s"http://127.0.0.1:${s.getAddress.getPort}"
        val (status, headers, body) = httpHead(s"$base/page.html")
        assert(status == 200)
        assert(body.isEmpty)
        assert(headers.get("content-type").exists(_.startsWith("text/html")))
      finally s.stop(0)
    }
  }

  test("GET /missing.html → 404 (delegated)") {
    withTempSite { root =>
      val s = Smol.startBasic(dir = root.toString, host = "127.0.0.1", port = 0, log = false)
      try
        val base = s"http://127.0.0.1:${s.getAddress.getPort}"
        val (status, _, _) = httpGet(s"$base/missing.html")
        assert(status == 404)
      finally s.stop(0)
    }
  }

  test("GET /about (no extension) is 404 on basic server") {
    withTempSite { root =>
      Files.writeString(root.resolve("about.html"), "<p>about</p>")
      val s = Smol.startBasic(dir = root.toString, host = "127.0.0.1", port = 0, log = false)
      try
        val base = s"http://127.0.0.1:${s.getAddress.getPort}"
        val (status, _, _) = httpGet(s"$base/about")
        assert(status == 404)
      finally s.stop(0)
    }
  }
