package smol

import org.scalatest.funsuite.AnyFunSuite
import java.nio.file.Files

class SmolAliasSpec extends AnyFunSuite with TestSupport:

  test("extensionless /about serves about.html with text/html") {
    withTempSite { root =>
      Files.writeString(root.resolve("about.html"), "<p>about</p>")
      val s = Smol.start(Config(dir = root.toString, host = "127.0.0.1", port = 0, logEnabled = false))
      try
        val base                    = s"http://127.0.0.1:${s.getAddress.getPort}"
        val (status, headers, body) = httpGet(s"$base/about")
        assert(status == 200)
        assert(headers.get("content-type").exists(_.startsWith("text/html")))
        assert(body.contains("about"))
      finally s.stop(0)
    }
  }

  test("HEAD /about returns headers without a body") {
    withTempSite { root =>
      Files.writeString(root.resolve("about.html"), "HEAD OK")
      val s = Smol.start(Config(dir = root.toString, host = "127.0.0.1", port = 0, logEnabled = false))
      try
        val base              = s"http://127.0.0.1:${s.getAddress.getPort}"
        val (status, _, body) = httpHead(s"$base/about")
        assert(status == 200)
        assert(body.isEmpty)
      finally s.stop(0)
    }
  }
