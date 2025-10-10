package smol

import org.scalatest.funsuite.AnyFunSuite
import java.nio.file.Files

class SmolHeadersSpec extends AnyFunSuite with TestSupport:

  test("alias responses set Cache-Control:no-store and X-Content-Type-Options:nosniff") {
    withTempSite { root =>
      Files.writeString(root.resolve("page.html"), "ok")
      val s = Smol.start(Config(dir = root.toString, host = "127.0.0.1", port = 0, logEnabled = false))
      try
        val base                 = s"http://127.0.0.1:${s.getAddress.getPort}"
        val (status, headers, _) = httpGet(s"$base/page")
        assert(status == 200)
        assert(headers.get("cache-control").contains("no-store"))
        assert(headers.get("x-content-type-options").contains("nosniff"))
      finally s.stop(0)
    }
  }
