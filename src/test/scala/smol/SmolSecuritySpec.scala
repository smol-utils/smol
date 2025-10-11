package smol

import org.scalatest.funsuite.AnyFunSuite
import java.nio.file.Files

class SmolSecuritySpec extends AnyFunSuite with TestSupport:

  test("HEAD on alias returns no body") {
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

  test("path traversal is blocked (stays within root)") {
    withTempSite { root =>
      val s = Smol.start(Config(dir = root.toString, host = "127.0.0.1", port = 0, logEnabled = false))
      try
        val base           = s"http://127.0.0.1:${s.getAddress.getPort}"
        val (status, _, _) = httpGet(s"$base/../../etc/passwd")
        assert(status == 404)
      finally s.stop(0)
    }
  }
